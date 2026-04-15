package guru.qa.rangiffler.model;

public record AuthSession(
        String idToken,
        String jsessionId,
        String codeVerifier,
        String codeChallenge
) {
}
