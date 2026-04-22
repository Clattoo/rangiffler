package guru.qa.rangiffler.service;

import guru.qa.rangiffler.api.AllureDockerApi;
import guru.qa.rangiffler.model.allure.AllureProject;
import guru.qa.rangiffler.model.allure.AllureResults;
import java.io.IOException;
import javax.annotation.ParametersAreNonnullByDefault;
import lombok.extern.slf4j.Slf4j;
import okhttp3.logging.HttpLoggingInterceptor;
import org.junit.jupiter.api.Assertions;
import retrofit2.Response;

@Slf4j
@ParametersAreNonnullByDefault
public class AllureDockerApiClient extends RestClient {

    private final AllureDockerApi allureDockerApi;

    public AllureDockerApiClient() {
        super(CFG.allureDockerUrl(), HttpLoggingInterceptor.Level.NONE);
        this.allureDockerApi = create(AllureDockerApi.class);
    }

    public void clean(String projectId) throws IOException {
        Response<Void> response = allureDockerApi.cleanResults(projectId).execute();
        Assertions.assertEquals(
                200,
                response.code(),
                "Unexpected response code while cleaning Allure project: " + projectId
        );
        log.info("### Allure project cleaned: {}, code={}", projectId, response.code());
    }

    public void generateReport(String projectId,
                               String executionName,
                               String executionFrom,
                               String executionType) throws IOException {
        Response<Void> response = allureDockerApi.generateReport(
                projectId,
                executionName,
                executionFrom,
                executionType
        ).execute();

        Assertions.assertEquals(
                200,
                response.code(),
                "Unexpected response code while generating Allure report for project: " + projectId
        );
        log.info("### Allure report generated: {}, code={}", projectId, response.code());
    }

    public void sendResultsToAllure(String projectId, AllureResults allureResults) throws IOException {
        Response<Void> response = allureDockerApi.uploadResults(projectId, allureResults).execute();
        Assertions.assertEquals(
                200,
                response.code(),
                "Unexpected response code while uploading results to Allure project: " + projectId
        );
        log.info("### Allure results uploaded: {}, files={}, code={}",
                projectId,
                allureResults.results().size(),
                response.code());
    }

    public void createProjectIfNotExist(String projectId) throws IOException {
        int code = allureDockerApi.project(projectId).execute().code();
        if (code == 404) {
            code = allureDockerApi.createProject(new AllureProject(projectId)).execute().code();
            Assertions.assertEquals(201, code);
            log.info("### Allure project created: {}, code={}", projectId, code);
        } else {
            Assertions.assertEquals(200, code);
            log.info("### Allure project already exists: {}, code={}", projectId, code);
        }
    }
}