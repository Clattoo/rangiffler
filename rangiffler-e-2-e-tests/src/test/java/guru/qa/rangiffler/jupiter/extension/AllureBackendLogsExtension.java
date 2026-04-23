package guru.qa.rangiffler.jupiter.extension;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.TestResult;
import lombok.SneakyThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class AllureBackendLogsExtension implements SuiteExtension {
    public static final String caseName = "Rangiffler backend logs";

    @SneakyThrows
    @Override
    public void afterSuite() {
        final AllureLifecycle allureLifecycle = Allure.getLifecycle();
        final String caseId = UUID.randomUUID().toString();
        allureLifecycle.scheduleTestCase(new TestResult().setUuid(caseId).setName(caseName));
        allureLifecycle.startTestCase(caseId);

        addAttachmentForService(allureLifecycle, "rangiffler-auth");
        addAttachmentForService(allureLifecycle, "rangiffler-geo");
        addAttachmentForService(allureLifecycle, "rangiffler-gateway");
        addAttachmentForService(allureLifecycle, "rangiffler-photo");
        addAttachmentForService(allureLifecycle, "rangiffler-userdata");

        allureLifecycle.stopTestCase(caseId);
        allureLifecycle.writeTestCase(caseId);
    }

    private static void addAttachmentForService(AllureLifecycle allureLifecycle, String serviceName) throws IOException {
        allureLifecycle.addAttachment(
                serviceName + " log",
                "text/html",
                ".log",
                Files.newInputStream(
                        Path.of("./logs/" + serviceName + "/app.log")
                )
        );
    }
}