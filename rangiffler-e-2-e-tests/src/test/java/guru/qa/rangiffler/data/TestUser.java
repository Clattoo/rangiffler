package guru.qa.rangiffler.data;

import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.model.TestData;
import guru.qa.rangiffler.utils.ImageUtils;
import guru.qa.rangiffler.utils.RandomDataUtils;

import java.util.UUID;

public record TestUser(
        UUID authId,
        UUID userdataId,
        String username,
        String password,
        String firstname,
        String surname,
        String countryCode,
        String avatar,
        TestData testData
) {

    public static TestUser from(User user, String defaultPassword) {
        return new TestUser(
                UUID.randomUUID(),
                UUID.randomUUID(),
                blankToRandom(user.username(), RandomDataUtils.randomUsername()),
                blankToRandom(user.password(), defaultPassword),
                blankToRandom(user.firstname(), RandomDataUtils.firstName()),
                blankToRandom(user.surname(), RandomDataUtils.surname()),
                blankToRandom(user.countryCode(), "ru"),
                ImageUtils.maybeClasspathToDataUrl(blankToNull(user.avatar())),
                null
        );
    }

    public static TestUser from(Partner partner, String defaultPassword) {
        return new TestUser(
                UUID.randomUUID(),
                UUID.randomUUID(),
                blankToRandom(partner.username(), RandomDataUtils.randomUsername()),
                blankToRandom(partner.password(), defaultPassword),
                blankToRandom(partner.firstname(), RandomDataUtils.firstName()),
                blankToRandom(partner.surname(), RandomDataUtils.surname()),
                blankToRandom(partner.countryCode(), "ru"),
                ImageUtils.maybeClasspathToDataUrl(blankToNull(partner.avatar())),
                null
        );
    }

    public TestUser addTestData(TestData testData) {
        return new TestUser(
                authId,
                userdataId,
                username,
                password,
                firstname,
                surname,
                countryCode,
                avatar,
                testData
        );
    }

    private static String blankToRandom(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
