package guru.qa.rangiffler.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.page;

public class LoginPage extends BasePage<LoginPage> {

    private final SelenideElement loginForm = $("form[action='/login']"),
            usernameInput = $("input[name='username']"),
            passwordInput = $("input[name='password']"),
            passwordToggleBtn = $("button.form__password-button"),
            signInBtn = $("button.form__submit"),
            signUpBtn = $("a.form__link[href='/register']"),
            errorForm = $(".form__error");

    @Step("Set username: '{username}'")
    public LoginPage setUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    @Step("Set password: '{password}'")
    public LoginPage setPassword(String password) {
        passwordInput.setValue(password);
        return this;
    }

    @Step("Click Sign In button")
    public <T> T clickSignIn(Class<T> expectedPage) {
        signInBtn.click();
        return page(expectedPage);
    }

    @Step("Click Password Toggle Button")
    public LoginPage clickPasswordToggle() {
        passwordToggleBtn.click();
        return this;
    }

    @Step("Click Sign Up button")
    public RegistrationPage clickSignUpButton() {
        signUpBtn.click();
        return new RegistrationPage();
    }

    @Step("Submit login form")
    public <T> T fillUserdataAndLogin(String username, String password, Class<T> expectedPage) {
        setUsername(username);
        setPassword(password);
        return clickSignIn(expectedPage);
    }

    @Step("Check error message")
    public LoginPage checkErrorMessage(String error) {
        errorForm.shouldHave(text(error));
        return this;
    }

    @Step("Check password in password field")
    public LoginPage checkPasswordInField(String password) {
        passwordInput.shouldHave(attribute("type", "text"));
        passwordInput.shouldHave(exactValue(password));
        return this;
    }

    @Step("Check login page elements")
    public LoginPage checkLoginElements() {
        loginForm.shouldBe(visible);
        usernameInput.shouldBe(visible);
        passwordInput.shouldBe(visible);
        passwordToggleBtn.shouldBe(visible);
        signInBtn.shouldBe(visible);
        signUpBtn.shouldBe(visible);
        return this;
    }
}
