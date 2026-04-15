package guru.qa.rangiffler.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;

public class LandingPage extends BasePage<LandingPage>{

    private final SelenideElement loginButton = $$("button.landing__content-button").findBy(text("Login")),
            registerButton = $$("a.landing__content-button").findBy(text("Register"));

    @Step("Переход на страницу логина пользователя")
    public LoginPage clickLoginButton() {
        loginButton.click();
        return new LoginPage();
    }

    @Step("Переход на страницу регистрации нового пользователя")
    public RegistrationPage clickRegisterButton() {
        registerButton.click();
        return new RegistrationPage();
    }

    @Step("Проверить загрузку страницы логина")
    public LandingPage checkThatLandingPageLoaded() {
        loginButton.shouldBe(visible);
        registerButton.shouldBe(visible);
        return this;
    }
}
