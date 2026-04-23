package guru.qa.rangiffler.jupiter.extension;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.model.allure.AllureResults;
import guru.qa.rangiffler.model.allure.DecodedAllureFile;
import guru.qa.rangiffler.service.AllureDockerApiClient;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.ParametersAreNonnullByDefault;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.ExtensionContext;

@Slf4j
@ParametersAreNonnullByDefault
public final class AllureDockerExtension implements SuiteExtension {

    private static final boolean inDocker = "docker".equals(System.getProperty("test.env"));
    private static final Base64.Encoder encoder = Base64.getEncoder();
    private static final Path allureResultsDirectory = Path.of("./rangiffler-e-2-e-tests/build/allure-results");
    private static final String projectId = Config.projectId;
    private static final AllureDockerApiClient allureDockerApiClient = new AllureDockerApiClient();

    @Override
    public void beforeSuite(ExtensionContext context) {
        if (!inDocker) {
            return;
        }

        context.getRoot()
                .getStore(ExtensionContext.Namespace.GLOBAL)
                .getOrComputeIfAbsent(AllureSession.class, key -> new AllureSession(), AllureSession.class);
    }

    @Override
    public void afterSuite() {
        // no-op
        // Results upload and report generation are executed once in AllureSession.close()
    }

    private static final class AllureSession implements ExtensionContext.Store.CloseableResource {

        private boolean allureBroken = false;

        private AllureSession() {
            try {
                log.info("### Allure session init for project: {}", projectId);
                allureDockerApiClient.createProjectIfNotExist(projectId);
                allureDockerApiClient.clean(projectId);
            } catch (Throwable e) {
                log.error("### Error when create or clean Allure project", e);
                allureBroken = true;
            }
        }

        @Override
        public void close() {
            if (!inDocker || allureBroken) {
                return;
            }

            if (!Files.exists(allureResultsDirectory)) {
                log.warn("### Allure results directory does not exist: {}", allureResultsDirectory.toAbsolutePath());
                return;
            }

            try (Stream<Path> paths = Files.walk(allureResultsDirectory).filter(Files::isRegularFile)) {
                List<Path> allureResultFiles = paths.toList();

                log.info("### Allure files found: {}, path={}",
                        allureResultFiles.size(),
                        allureResultsDirectory.toAbsolutePath());

                if (allureResultFiles.isEmpty()) {
                    log.warn("### No Allure result files found, skipping upload");
                    return;
                }

                List<DecodedAllureFile> filesToSend = new ArrayList<>();

                for (Path allureResult : allureResultFiles) {
                    try (InputStream is = Files.newInputStream(allureResult)) {
                        filesToSend.add(
                                new DecodedAllureFile(
                                        allureResult.getFileName().toString(),
                                        encoder.encodeToString(is.readAllBytes())
                                )
                        );
                    }
                }

                allureDockerApiClient.sendResultsToAllure(
                        projectId,
                        new AllureResults(filesToSend)
                );

                allureDockerApiClient.generateReport(
                        projectId,
                        envOrDefault("HEAD_COMMIT_MESSAGE", "local build"),
                        System.getenv("BUILD_URL"),
                        System.getenv("EXECUTION_TYPE")
                );

                log.info("### Allure report upload flow finished for project: {}", projectId);
            } catch (Throwable e) {
                log.error("### Error when create Allure report", e);
            }
        }

        private String envOrDefault(String name, String defaultValue) {
            String value = System.getenv(name);
            return value == null || value.isBlank() ? defaultValue : value;
        }
    }
}