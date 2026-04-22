FROM eclipse-temurin:21-jdk

WORKDIR /rangiffler

COPY ./gradle ./gradle
COPY ./gradlew ./
COPY ./build.gradle ./
COPY ./settings.gradle ./

COPY ./rangiffler-e-2-e-tests ./rangiffler-e-2-e-tests
COPY ./rangiffler-grpc-common ./rangiffler-grpc-common
COPY ./rangiffler-auth ./rangiffler-auth
COPY ./rangiffler-gateway ./rangiffler-gateway
COPY ./rangiffler-geo ./rangiffler-geo
COPY ./rangiffler-photo ./rangiffler-photo
COPY ./rangiffler-userdata ./rangiffler-userdata

CMD ["./gradlew", ":rangiffler-e-2-e-tests:test"]