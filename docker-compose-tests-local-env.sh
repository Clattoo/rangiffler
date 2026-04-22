#!/bin/bash
source ./docker.properties
export PROFILE=docker
export PREFIX="${IMAGE_PREFIX}"
export ARCH=$(uname -m)

docker_containers=$(docker ps -a --format '{{.Names}}' | grep -E '^(allure|allure-ui|selenoid|selenoid-ui)$' || true)

if [ -n "$docker_containers" ]; then
  echo "### Stop and remove containers ###"
  echo "$docker_containers"
  docker stop $docker_containers && docker rm $docker_containers
fi

docker network inspect rangiffler-network >/dev/null 2>&1 || docker network create rangiffler-network
docker volume inspect allure-results >/dev/null 2>&1 || docker volume create allure-results

echo '### Download chrome image ###'
docker pull twilio/selenoid:chrome_stable_145

echo '### Download firefox image ###'
docker pull twilio/selenoid:firefox_stable_148

echo '### Run mode ###'
docker compose -f docker-compose-tests-local-env.yml up -d

echo '### Wait for Selenoid ###'
until curl -sf http://127.0.0.1:4444/status >/dev/null; do
  sleep 2
done

docker ps -a