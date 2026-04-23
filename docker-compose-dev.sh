#!/bin/bash
set -euo pipefail

source ./docker.properties

export COMPOSE_PROFILES=dev
export PROFILE=docker
export PREFIX="${IMAGE_PREFIX}"
export ARCH="$(uname -m)"

fast=false
push=false

usage() {
  cat <<EOF
Скрипт поднятия Rangiffler в docker compose.

Examples:
${0##*/} [-f]
${0##*/} [-f] push

Параметры:
  -f         fast - режим переиспользования images
  -h         help
EOF
}

while getopts ":fh" opt; do
  case $opt in
    f) fast=true ;;
    h) usage; exit 0 ;;
    \?) echo "Неизвестная опция -$OPTARG" >&2; usage; exit 1 ;;
  esac
done

shift $((OPTIND - 1))

if [ "${1:-}" = "push" ]; then
  push=true
fi

echo "### Docker compose down ###"
docker compose down --remove-orphans || true
docker network rm rangiffler-network >/dev/null 2>&1 || true

docker_containers=$(docker ps -a -q)
docker_images=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep 'rangiffler' || true)

if [ -n "${docker_containers}" ]; then
  echo "### Stop containers: ${docker_containers} ###"
  docker stop ${docker_containers} || true

  echo "### Remove containers: ${docker_containers} ###"
  docker rm ${docker_containers} || true
fi

if [ "${fast}" = false ]; then
  if [ -n "${docker_images}" ]; then
    echo "### Remove images: ${docker_images} ###"
    docker rmi ${docker_images} || true
  fi
fi

echo "### Java version ###"
java --version

echo "### Clean project ###"
bash ./gradlew clean

if [ "${push}" = true ]; then
  echo "### Build & push images ###"
  bash ./gradlew jib -Duser.timezone=UTC
  docker compose push
else
  echo "### Build images ###"
  bash ./gradlew jibDockerBuild -Duser.timezone=UTC
fi

echo "### Start docker compose ###"
docker compose up -d

echo "### Docker ps ###"
docker ps -a