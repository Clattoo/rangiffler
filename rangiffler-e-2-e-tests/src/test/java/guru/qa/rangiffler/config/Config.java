package guru.qa.rangiffler.config;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public interface Config {

    @Nonnull
    static Config getInstance() {
        return "docker".equals(System.getProperty("test.env"))
                ? DockerConfig.INSTANCE
                : LocalConfig.INSTANCE;
    }

    String projectId = "rangiffler-clatto";

    @Nonnull
    String frontUrl();

    @Nonnull
    String authUrl();

    @Nonnull
    String authJdbcUrl();

    @Nonnull
    String gatewayUrl();

    @Nonnull
    String userdataUrl();

    @Nonnull
    String userdataJdbcUrl();

    @Nonnull
    String userdataGrpcAddress();

    default int userdataGrpcPort() {
        return 8096;
    }

    @Nonnull
    String photoUrl();

    @Nonnull
    String photoJdbcUrl();

    @Nonnull
    String photoGrpcAddress();

    default int photoGrpcPort() {
        return 8094;
    }

    @Nonnull
    String geoUrl();

    @Nonnull
    String geoJdbcUrl();

    @Nonnull
    String geoGrpcAddress();

    default int geoGrpcPort() {
        return 8092;
    }

    @Nonnull
    default String githubUrl() {
        return "https://api.github.com/";
    }

    @Nonnull
    String allureDockerUrl();
}
