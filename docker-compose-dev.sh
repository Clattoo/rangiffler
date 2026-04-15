#!/bin/bash
set -euo pipefail

source ./docker.properties

export PROFILE=docker
export PREFIX="${IMAGE_PREFIX}"

docker compose down --remove-orphans

mkdir -p \
  ./logs/rangiffler-auth \
  ./logs/rangiffler-gateway \
  ./logs/rangiffler-userdata \
  ./logs/rangiffler-geo \
  ./logs/rangiffler-photo \
  ./mysql/script

echo '### Java version ###'
java --version

bash ./gradlew clean \
  :rangiffler-auth:jibDockerBuild \
  :rangiffler-gateway:jibDockerBuild \
  :rangiffler-userdata:jibDockerBuild \
  :rangiffler-geo:jibDockerBuild \
  :rangiffler-photo:jibDockerBuild \
  -Duser.timezone=UTC

docker compose build rangiffler-front
docker compose up -d
docker compose ps