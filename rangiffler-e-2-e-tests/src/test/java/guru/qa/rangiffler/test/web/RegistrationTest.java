package guru.qa.rangiffler.test.web;

import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.page.LandingPage;
import guru.qa.rangiffler.page.MyTravelsPage;
import guru.qa.rangiffler.utils.RandomDataUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static java.lang.String.format;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(BrowserExtension.class)
public class RegistrationTest {

    private static final Config CFG = Config.getInstance();

    private static final String incorrectPassword = "qwtfdv",
            passwordInput1 = RandomDataUtils.password(),
            passwordInput2 = RandomDataUtils.password(),
            messageText = "Congratulations! You've registered!",
            passwordEqualErrorText = "Passwords should be equal",
            passwordLengthErrorText = "Allowed password length should be from 3 to 12 characters",
            passwordWhitespacesErrorText = "Password must not contain whitespaces",
            passwordBlankErrorText = "Password can not be blank",
            userAlreadyExistsErrorText = "Username `%s` already exists";

    @Test
    @DisplayName("Успешная регистрация пользователя в систему")
    public void userShouldLoginWithCorrectData() {
        final String userLogin = RandomDataUtils.randomUsername();
        final String password = RandomDataUtils.password();

        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickRegisterButton()
                .checkRegistrationElements()
                .fillUserdataInRegistrationForms(userLogin, password, password)
                .clickRegistrationButton()
                .checkUserSuccessfullyRegister(messageText)
                .signInWithNewUserAfterRegistration()
                .clickLoginButton()
                .fillUserdataAndLogin(userLogin, password, MyTravelsPage.class)
                .checkMyTravelsPageLoaded();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRegistrationPasswords")
    @DisplayName("Ошибки регистрации при невалидных паролях")
    public void errorShownWhenUserInputInvalidPasswords(
            String testName,
            String password,
            String confirmPassword,
            String expectedError
    ) {
        final String userLogin = RandomDataUtils.randomUsername();

        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickRegisterButton()
                .checkRegistrationElements()
                .fillUserdataInRegistrationForms(userLogin, password, confirmPassword)
                .clickRegistrationButton()
                .checkErrorMessage(expectedError);
    }

    @User
    @Test
    @DisplayName("Ошибка регистрации: пользователь уже существует")
    public void errorShownWhenUserAlreadyExists(UserModel user) {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickRegisterButton()
                .checkRegistrationElements()
                .fillUserdataInRegistrationForms(
                        user.getUsername(),
                        user.getTestData().password(),
                        user.getTestData().password()
                )
                .clickRegistrationButton()
                .checkErrorMessage(format(userAlreadyExistsErrorText, user.getUsername()));
    }

    @Test
    @DisplayName("Пользователь может перейти на приветственную страницу со страницы регистрации")
    public void userMovesToLandingPageAfterClickingSignInButton() {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickRegisterButton()
                .checkRegistrationElements()
                .clickSignInButtonOnRegistrationPage()
                .checkThatLandingPageLoaded();
    }

    @Test
    @DisplayName("Страница регистрации: переключение тоггла в поле пароля: пользователь может посмотреть введенный пароль")
    public void userCanSeeHisPasswordAfterInputInPasswordFields() {
        Selenide.open(CFG.frontUrl(), LandingPage.class)
                .checkThatLandingPageLoaded()
                .clickRegisterButton()
                .checkRegistrationElements()
                .fillUserdataInRegistrationForms(RandomDataUtils.randomUsername(), passwordInput1, passwordInput2)
                .checkPasswordsInFields(passwordInput1, passwordInput2);
    }

    private static Stream<Arguments> invalidRegistrationPasswords() {
        final String shortPassword = RandomDataUtils.shortPassword();
        final String longPassword = RandomDataUtils.longPassword();
        final String passwordWithWhitespaces = RandomDataUtils.password() + " ";
        final String validPassword = RandomDataUtils.password();

        return Stream.of(
                arguments(
                        "Ошибка регистрации: пользователь ввел два разных пароля",
                        validPassword,
                        incorrectPassword,
                        passwordEqualErrorText
                ),
                arguments(
                        "Ошибка регистрации: пользователь ввел пароль менее 3 символов",
                        shortPassword,
                        shortPassword,
                        passwordLengthErrorText
                ),
                arguments(
                        "Ошибка регистрации: пользователь ввел пароль более 12 символов",
                        longPassword,
                        longPassword,
                        passwordLengthErrorText
                ),
                arguments(
                        "Ошибка регистрации: пользователь ввел пароль с пробелом",
                        passwordWithWhitespaces,
                        passwordWithWhitespaces,
                        passwordWhitespacesErrorText
                ),
                arguments(
                        "Ошибка регистрации: пользователь ввел только пробелы в поля паролей",
                        "   ",
                        "   ",
                        passwordBlankErrorText
                )
        );
    }
}