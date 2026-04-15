package guru.qa.rangiffler.test.web;

import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.ScreenShotTest;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.page.ProfilePage;
import guru.qa.rangiffler.utils.RandomDataUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.awt.image.BufferedImage;
import java.io.IOException;

@ExtendWith(BrowserExtension.class)
public class ProfileTest {

    private static final Config CFG = Config.getInstance();

    private static final String firstname = RandomDataUtils.firstName(),
            surname = RandomDataUtils.surname(),
            countryCode = "au",
            countryName = "Australia",
            avatarToUpload = "img/PFK_CSKA_Logo.png",
            expectedAvatarScreenshot = "screenshots/profile/avatar-PFK_CSKA_Logo.png",
            successSaveUpdateMessage = "Your profile is successfully updated";

    @User
    @Test
    @ApiLogin
    @DisplayName("Пользователь может изменить имя и фамилию в профиле")
    public void userCanChangeFirstnameAndSurnameInProfile(UserModel user) {
        Selenide.open(ProfilePage.url, ProfilePage.class)
                .checkProfilePageLoaded()
                .checkUsername(user.getUsername())
                .setFirstnameAndSurnameInProfile(firstname, surname)
                .clickSave()
                .checkFirstnameAndSurnameAfterSafe(firstname, surname)
                .checkSnackbarText(successSaveUpdateMessage);
    }

    @User
    @Test
    @ApiLogin
    @DisplayName("Пользователь может сохранить профиль с другой страной")
    public void userCanSaveProfileWithAnotherCountry(UserModel user) {
        Selenide.open(ProfilePage.url, ProfilePage.class)
                .checkProfilePageLoaded()
                .checkUsername(user.getUsername())
                .selectLocationByCode(countryCode)
                .clickSave()
                .checkSnackbarText(successSaveUpdateMessage)
                .checkSelectedLocation(countryName, countryCode);
    }

    @User
    @ApiLogin
    @ScreenShotTest(value = expectedAvatarScreenshot)
    @DisplayName("Пользователь может загрузить новый аватар в профиле")
    public void userCanUploadStockAvatar(UserModel user, BufferedImage expected) throws IOException {
        Selenide.open(ProfilePage.url, ProfilePage.class)
                .checkProfilePageLoaded()
                .checkUsername(user.getUsername())
                .uploadProfileImage(avatarToUpload)
                .clickSave()
                .checkAvatarScreenshot(expected);
    }

    @User
    @Test
    @ApiLogin
    @DisplayName("Пользователь может сбросить все изменения при нажатии Reset")
    public void userCanResetAllChanges(UserModel user) throws IOException {
        ProfilePage profilePage = Selenide.open(ProfilePage.url, ProfilePage.class)
                .checkProfilePageLoaded()
                .checkUsername(user.getUsername());

        String initialFirstName = profilePage.getCurrentFirstName();
        String initialSurname = profilePage.getCurrentSurname();
        String initialLocationName = profilePage.getCurrentLocationName();
        String initialLocationCode = profilePage.getCurrentLocationCode();
        BufferedImage initialAvatar = profilePage.getCurrentAvatarScreenshot();

        profilePage
                .setFirstnameAndSurnameInProfile(firstname, surname)
                .selectLocationByCode(countryCode)
                .uploadProfileImage(avatarToUpload)
                .clickReset()
                .checkAllEditableFieldsAfterReset(
                        initialFirstName,
                        initialSurname,
                        initialLocationName,
                        initialLocationCode,
                        initialAvatar
                );
    }
}