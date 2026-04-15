package guru.qa.rangiffler.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;

public class RegistrationPage extends BasePage<RegistrationPage> {

    private final SelenideElement registerForm = $("#register-form"),
            usernameInput = $("#username"),
            passwordInput = $("#password"),
            passwordSubmitInput = $("#passwordSubmit"),
            registerBtn = $("#register-form button[type='submit']"),
            signInBtn = $("#register-form a.form__link"),
            passwordToggleBtn = $("#passwordBtn"),
            passwordSubmitToggleBtn = $("#passwordSubmitBtn"),
            errorForm = $(".form__error"),
            successRegisterMessage = $(".form__paragraph_success"),
            signInBtnAfterRegister = $(".form_sign-in");

    @Step("Set username: '{username}'")
    public RegistrationPage setUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    @Step("Set password: '{password}'")
    public RegistrationPage setPassword(String password) {
        passwordInput.setValue(password);
        return this;
    }

    @Step("Set confirmation password: '{password}'")
    public RegistrationPage setPasswordSubmit(String password) {
        passwordSubmitInput.setValue(password);
        return this;
    }

    @Step("Click registration button")
    public RegistrationPage clickRegistrationButton() {
        registerBtn.click();
        return this;
    }

    @Step("Click Sign In on Registration Page")
    public LandingPage clickSignInButtonOnRegistrationPage() {
        signInBtn.click();
        return new LandingPage();
    }

    @Step("Click Password Toggle in Password Field")
    public void clickPasswordToggleInPasswordFieldOnRegistrationPage() {
        passwordToggleBtn.click();
    }

    @Step("Click Password Submit Toggle in Password Submit Field")
    private void clickPasswordSubmitToggleInPasswordFieldOnRegistrationPage() {
        passwordSubmitToggleBtn.click();
    }

    @Step("Check password in password field")
    public RegistrationPage checkPasswordInPasswordField(String password) {
        passwordInput.shouldHave(attribute("type", "text"));
        passwordInput.shouldHave(exactValue(password));
        return this;
    }

    @Step("Check submit password in password submit field")
    public RegistrationPage checkPasswordSubmitInPasswordField(String password) {
        passwordSubmitInput.shouldHave(attribute("type", "text"));
        passwordSubmitInput.shouldHave(exactValue(password));
        return this;
    }

    @Step("Fill registration form")
    public RegistrationPage fillUserdataInRegistrationForms(String username, String password, String confirmPassword) {
        setUsername(username);
        setPassword(password);
        setPasswordSubmit(confirmPassword);
        return this;
    }

    @Step("Check user registration")
    public RegistrationPage checkUserSuccessfullyRegister(String messageText) {
        successRegisterMessage.shouldBe(visible);
        successRegisterMessage.shouldHave(text(messageText));
        signInBtnAfterRegister.shouldBe(visible);
        return this;
    }

    @Step("Check error message")
    public RegistrationPage checkErrorMessage(String errorText) {
        errorForm.shouldBe(visible);
        errorForm.shouldHave(text(errorText));
        return this;
    }

    @Step("Sign In with new user into account after registration")
    public LandingPage signInWithNewUserAfterRegistration() {
        signInBtnAfterRegister.click();
        return new LandingPage();
    }

    @Step("Check passwords in password fields")
    public RegistrationPage checkPasswordsInFields(String password, String submitPassword) {
        clickPasswordToggleInPasswordFieldOnRegistrationPage();
        clickPasswordSubmitToggleInPasswordFieldOnRegistrationPage();
        checkPasswordInPasswordField(password);
        checkPasswordSubmitInPasswordField(submitPassword);
        return this;
    }

    @Step("Check registration page elements")
    public RegistrationPage checkRegistrationElements() {
        registerForm.shouldBe(visible);
        usernameInput.shouldBe(visible);
        passwordInput.shouldBe(visible);
        passwordToggleBtn.shouldBe(visible);
        passwordSubmitInput.shouldBe(visible);
        passwordSubmitToggleBtn.shouldBe(visible);
        registerBtn.shouldBe(visible);
        signInBtn.shouldBe(visible);
        return this;
    }
}