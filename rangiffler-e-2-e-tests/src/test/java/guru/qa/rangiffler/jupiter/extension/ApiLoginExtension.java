package guru.qa.rangiffler.jupiter.extension;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.model.AuthSession;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.service.AuthApiClient;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.platform.commons.support.AnnotationSupport;
import org.openqa.selenium.Cookie;

public class ApiLoginExtension implements BeforeEachCallback, ParameterResolver {

    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ApiLoginExtension.class);
    private static final Config CFG = Config.getInstance();

    private final AuthApiClient authApiClient = new AuthApiClient();
    private final boolean setupBrowser;

    private ApiLoginExtension(boolean setupBrowser) {
        this.setupBrowser = setupBrowser;
    }

    public ApiLoginExtension() {
        this.setupBrowser = true;
    }

    public static ApiLoginExtension restApiLoginExtension() {
        return new ApiLoginExtension(false);
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), ApiLogin.class)
                .ifPresent(apiLogin -> {
                    final UserModel userToLogin = UserExtension.createdUser()
                            .orElseThrow(() -> new IllegalStateException("@User must be present together with @ApiLogin"));

                    final String password = userToLogin.getTestData().password();
                    final AuthSession session = authApiClient.loginUser(userToLogin.getUsername(), password);

                    setSession(session);

                    Selenide.open(CFG.frontUrl());
                    Selenide.localStorage().setItem("id_token", session.idToken());
                    Selenide.localStorage().setItem("codeVerifier", session.codeVerifier());
                    Selenide.localStorage().setItem("codeChallenge", session.codeChallenge());

                    WebDriverRunner.getWebDriver().manage().addCookie(
                            new Cookie("JSESSIONID", session.jsessionId())
                    );

                    Selenide.open(CFG.frontUrl());
                });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType().isAssignableFrom(String.class)
                && AnnotationSupport.isAnnotated(parameterContext.getParameter(), Token.class);
    }

    @Override
    public String resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return "Bearer " + getSession().idToken();
    }

    public static void setSession(AuthSession session) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("authSession", session);
    }

    public static AuthSession getSession() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("authSession", AuthSession.class);
    }

    public static String getToken() {
        return getSession().idToken();
    }
}