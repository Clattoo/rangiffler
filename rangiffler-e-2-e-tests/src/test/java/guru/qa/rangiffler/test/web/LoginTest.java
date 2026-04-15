package guru.qa.rangiffler.test.web;

import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.page.LandingPage;
import guru.qa.rangiffler.page.LoginPage;
import guru.qa.rangiffler.page.MyTravelsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(BrowserExtension.class)
public class LoginTest {

    private static final Config CFG = Config.getInstance();

    private static final String incorrectPassword = "qwtfdv",
            userLogin = "TestPassword",
            errorText = "Неверные учетные данные пользователя";

    @User
    @Test
    @DisplayName("Успешный логин пользователя в систему")
    public void userShouldLoginWithCorrectData(UserModel user) {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickLoginButton()
                .checkLoginElements()
                .fillUserdataAndLogin(user.getUsername(), user.getTestData().password(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded();
    }

    @User
    @Test
    @DisplayName("Логин с неверным паролем: получение ошибки")
    public void checkErrorWhenUserLoginWithIncorrectPassword(UserModel user) {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickLoginButton()
                .checkLoginElements()
                .fillUserdataAndLogin(user.getUsername(), incorrectPassword, LoginPage.class)
                .checkErrorMessage(errorText);
    }

    @Test
    @DisplayName("Страница логина: переключение тоггла в поле пароля: пользователь может посмотреть введенный пароль")
    public void userCanSeeHisPasswordAfterInputInPasswordField() {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickLoginButton()
                .checkLoginElements()
                .setUsername(userLogin)
                .setPassword(incorrectPassword)
                .clickPasswordToggle()
                .checkPasswordInField(incorrectPassword);
    }

    @Test
    @DisplayName("Пользователь может перейти на страницу регистрации со страницы логина")
    public void userCanMoveToRegistrationPageFromLoginPage() {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickLoginButton()
                .checkLoginElements()
                .clickSignUpButton()
                .checkRegistrationElements();
    }
}
