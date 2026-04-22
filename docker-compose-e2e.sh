#!/bin/bash
source ./docker.properties
export PROFILE=docker
export PREFIX="${IMAGE_PREFIX}"
export ARCH=$(uname -m)
export ALLURE_DOCKER_API=http://allure:5050/
export ALLURE_PROJECT_ID="${ALLURE_PROJECT_ID:-default}"
export BROWSER_VERSION="${BROWSER_VERSION}"
export HEAD_COMMIT_MESSAGE="${HEAD_COMMIT_MESSAGE:-local build}"

fast=false
clean_containers=false
browser=chrome

docker_containers=$(docker ps -a -q)
docker_images=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep 'rangiffler' || true)

usage() {
  cat <<EOF2
Скрипт поднятия окружения и прогона тестов в docker compose.

Параметры:
  -f         fast - режим переиспользования images
             default: false
  -b ARG     browser - браузер на котором будут запущены тесты 'chrome/firefox'
             default: chrome
  -c         clean containers - для удаления контейнеров
             default: false
  -h         help

Примеры:
${0##*/} [-f] [-b] [ARG]
${0##*/} [-fb] [ARG]
${0##*/} [-b] [ARG]
${0##*/} [-f]
${0##*/}
EOF2
}

while getopts ":fcb:h" opt; do
  case $opt in
    b) browser=$OPTARG ;;
    f) fast=true ;;
    c) clean_containers=true ;;
    h) usage; exit 0 ;;
    \?) echo "Неизвестная опция -$OPTARG" >&2; usage; exit 1 ;;
  esac
done

if [ -n "$docker_containers" ]; then
  echo "### Stop containers: $docker_containers ###"
  docker stop $docker_containers
  if [ "$clean_containers" = true ]; then
    echo "### Remove containers: $docker_containers ###"
    docker rm $docker_containers
  fi
fi

docker network inspect rangiffler-network >/dev/null 2>&1 || docker network create rangiffler-network
docker volume inspect allure-results >/dev/null 2>&1 || docker volume create allure-results

if [ "$browser" = "firefox" ]; then
  echo '### Download firefox image ###'
  docker pull twilio/selenoid:firefox_stable_148
elif [ "$browser" = "chrome" ]; then
  echo '### Download chrome image ###'
  docker pull twilio/selenoid:chrome_stable_145
else
  echo "### Not supported browser: -b $browser ###"
  usage
  exit 1
fi
export BROWSER=$browser

if [ "$fast" = false ] && [ -n "$docker_images" ]; then
  echo "### Remove images: $docker_images ###"
  docker rmi $docker_images || true
fi

echo '### Run mode ###'
echo "fast: $fast, exist images: $docker_images"

echo '### Java version ###'
java --version
bash ./gradlew clean

bash ./gradlew jibDockerBuild -x :rangiffler-e-2-e-tests:test -Duser.timezone=UTC

docker compose -f docker-compose.yml -f docker-compose-tests-local-env.yml up -d --build

echo '### Wait for Selenoid ###'
until curl -sf http://127.0.0.1:4444/status >/dev/null; do
  sleep 2
done

echo '### Wait for Gateway ###'
until curl -sf http://127.0.0.1:8080/actuator/health | grep -q UP; do
  sleep 2
done

echo '### Wait for Auth ###'
until curl -sf http://127.0.0.1:9000/login >/dev/null; do
  sleep 2
done

echo '### Wait for Userdata ###'
until (echo > /dev/tcp/127.0.0.1/8095) >/dev/null 2>&1; do
  sleep 2
done

echo '### Wait for Photo ###'
until (echo > /dev/tcp/127.0.0.1/8093) >/dev/null 2>&1; do
  sleep 2
done

echo '### Wait for Geo ###'
until (echo > /dev/tcp/127.0.0.1/8091) >/dev/null 2>&1; do
  sleep 2
done

docker ps -a

docker compose -f docker-compose.yml -f docker-compose-tests-local-env.yml run --rm \
  -e TEST_ENV=docker \
  rangiffler-e-2-e-tests \
  ./gradlew --no-daemon --max-workers=1 \
  -Dorg.gradle.parallel=false \
  -Dorg.gradle.jvmargs="-Xmx512m -XX:MaxMetaspaceSize=256m -Dfile.encoding=UTF-8" \
  -Djunit.jupiter.execution.parallel.enabled=false \
  -Dtest.env=docker \
  :rangiffler-e-2-e-tests:test \
  --tests 'LoginTest'