package guru.qa.rangiffler.config;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

enum DockerConfig implements Config {
    INSTANCE;

    @Nonnull
    @Override
    public String frontUrl() {
        return "http://frontend.rangiffler.dc/";
    }

    @Nonnull
    @Override
    public String authUrl() {
        return "http://auth.rangiffler.dc:9000/";
    }

    @Nonnull
    @Override
    public String authJdbcUrl() {
        return "jdbc:mysql://rangiffler-all-db:3306/rangiffler-auth";
    }

    @Nonnull
    @Override
    public String gatewayUrl() {
        return "http://gateway.rangiffler.dc:8090/";
    }

    @Nonnull
    @Override
    public String userdataUrl() {
        return "http://userdata.rangiffler.dc:8095/";
    }

    @Nonnull
    @Override
    public String userdataJdbcUrl() {
        return "jdbc:mysql://rangiffler-all-db:3306/rangiffler-userdata";
    }

    @Nonnull
    @Override
    public String userdataGrpcAddress() {
        return "userdata.rangiffler.dc";
    }

    @Nonnull
    @Override
    public String geoUrl() {
        return "http://geo.rangiffler.dc:8091/";
    }

    @Nonnull
    @Override
    public String geoJdbcUrl() {
        return "jdbc:mysql://rangiffler-all-db:3306/rangiffler-geo";
    }

    @NotNull
    @Override
    public String geoGrpcAddress() {
        return "geo.rangiffler.dc";
    }

    @NotNull
    @Override
    public String photoUrl() {
        return "http://photo.rangiffler.dc:8093/";
    }

    @Nonnull
    @Override
    public String photoJdbcUrl() {
        return "jdbc:mysql://rangiffler-all-db:3306/rangiffler-photo";
    }

    @Nonnull
    @Override
    public String photoGrpcAddress() {
        return "photo.rangiffler.dc";
    }

    @Nonnull
    @Override
    public String allureDockerUrl() {
        final String allureDockerApiFromEnv = System.getenv("ALLURE_DOCKER_API");
        return allureDockerApiFromEnv != null
                ? allureDockerApiFromEnv
                : "http://allure:5050/";
    }
}