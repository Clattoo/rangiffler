package guru.qa.rangiffler.service;

import com.fasterxml.jackson.databind.JsonNode;
import guru.qa.rangiffler.api.AuthApi;
import guru.qa.rangiffler.api.core.ThreadSafeCookieStore;
import guru.qa.rangiffler.model.AuthSession;
import guru.qa.rangiffler.utils.OauthUtils;
import io.qameta.allure.Step;
import okhttp3.HttpUrl;
import okhttp3.ResponseBody;
import retrofit2.Response;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ParametersAreNonnullByDefault
public final class AuthApiClient extends RestClient {

    private static final String RESPONSE_TYPE = "code";
    private static final String CLIENT_ID = "client";
    private static final String SCOPE = "openid";
    private static final String CODE_CHALLENGE_METHOD = "S256";
    private static final String GRANT_TYPE = "authorization_code";
    private static final String REDIRECT_URL = CFG.frontUrl() + "authorized";

    private final AuthApi authApi;

    public AuthApiClient() {
        super(CFG.authUrl(), true);
        this.authApi = create(AuthApi.class);
    }

    @Step("API login for user: {username}")
    public AuthSession loginUser(String username, String password) {
        ThreadSafeCookieStore.INSTANCE.removeAll();

        final String codeVerifier = OauthUtils.generateCodeVerifier();
        final String codeChallenge = OauthUtils.generateCodeChallenge(codeVerifier);

        try {
            String loginPageHtml = authorize(codeChallenge);
            String csrf = extractCsrf(loginPageHtml);

            final String code = login(username, password, csrf);
            final String idToken = token(code, codeVerifier);

            return new AuthSession(
                    idToken,
                    ThreadSafeCookieStore.INSTANCE.cookieValue("JSESSIONID"),
                    codeVerifier,
                    codeChallenge
            );
        } catch (IOException e) {
            throw new RuntimeException("Can not API-login user: " + username, e);
        }
    }

    private String authorize(String codeChallenge) throws IOException {
        Response<ResponseBody> response = authApi.authorize(
                RESPONSE_TYPE,
                CLIENT_ID,
                SCOPE,
                REDIRECT_URL,
                codeChallenge,
                CODE_CHALLENGE_METHOD
        ).execute();

        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("Authorize page was not returned");
        }

        return response.body().string();
    }

    private String login(String username, String password, String csrf) throws IOException {
        Response<?> response = authApi.login(username, password, csrf).execute();
        HttpUrl finalUrl = response.raw().request().url();
        String code = finalUrl.queryParameter("code");

        if (code == null || code.isBlank()) {
            throw new IllegalStateException("Authorization code was not returned. Final url: " + finalUrl);
        }

        return code;
    }

    private String token(String code, String codeVerifier) throws IOException {
        Response<JsonNode> response = authApi.token(
                code,
                REDIRECT_URL,
                CLIENT_ID,
                codeVerifier,
                GRANT_TYPE
        ).execute();

        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("Token endpoint returned unexpected response: " + response.code());
        }

        JsonNode idToken = response.body().get("id_token");
        if (idToken == null || idToken.asText().isBlank()) {
            throw new IllegalStateException("id_token is absent in token response");
        }

        return idToken.asText();
    }

    private String extractCsrf(String html) {
        Pattern pattern = Pattern.compile(
                "<input[^>]*name=[\"']_csrf[\"'][^>]*value=[\"']([^\"']+)[\"'][^>]*>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );
        Matcher matcher = pattern.matcher(html);

        if (matcher.find()) {
            return matcher.group(1);
        }

        Pattern reversePattern = Pattern.compile(
                "<input[^>]*value=[\"']([^\"']+)[\"'][^>]*name=[\"']_csrf[\"'][^>]*>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );
        Matcher reverseMatcher = reversePattern.matcher(html);

        if (reverseMatcher.find()) {
            return reverseMatcher.group(1);
        }

        throw new IllegalStateException("CSRF token was not found on login page.\nHTML:\n" + html);
    }
}