package guru.qa.rangiffler.config;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

enum LocalConfig implements Config {
    INSTANCE;

    @Nonnull
    @Override
    public String frontUrl() {
        return "http://localhost:3001/";
    }

    @Nonnull
    @Override
    public String authUrl() {
        return "http://localhost:9000/";
    }

    @Nonnull
    @Override
    public String authJdbcUrl() {
        return "jdbc:mysql://localhost:3306/rangiffler-auth";
    }

    @Nonnull
    @Override
    public String gatewayUrl() {
        return "http://localhost:8080/";
    }

    @Nonnull
    @Override
    public String userdataUrl() {
        return "http://localhost:8095/";
    }

    @Nonnull
    @Override
    public String userdataJdbcUrl() {
        return "jdbc:mysql://localhost:3306/rangiffler-userdata";
    }

    @Nonnull
    @Override
    public String userdataGrpcAddress() {
        return "127.0.0.1";
    }

    @Nonnull
    @Override
    public String geoUrl() {
        return "http://localhost:8091/";
    }

    @Nonnull
    @Override
    public String geoJdbcUrl() {
        return "jdbc:mysql://localhost:3306/rangiffler-geo";
    }

    @NotNull
    @Override
    public String geoGrpcAddress() {
        return "127.0.0.1";
    }

    @Nonnull
    @Override
    public String photoUrl() {
        return "http://localhost:8093/";
    }

    @Nonnull
    @Override
    public String photoJdbcUrl() {
        return "jdbc:mysql://localhost:3306/rangiffler-photo";
    }

    @Nonnull
    @Override
    public String photoGrpcAddress() {
        return "127.0.0.1";
    }

    @Nonnull
    @Override
    public String allureDockerUrl() {
        return "http://allure:5050/";
    }
}