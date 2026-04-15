package guru.qa.rangiffler.page.component;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;

public class SnackbarComponent extends BaseComponent<SnackbarComponent> {

    private final SelenideElement alert = self.$("[role='alert']");
    private final SelenideElement message = self.$(".MuiAlert-message");
    private final SelenideElement closeButton = self.$("button[aria-label='Close']");

    public SnackbarComponent() {
        super($(".MuiSnackbar-root"));
    }

    public SnackbarComponent(SelenideElement self) {
        super(self);
    }

    @Step("Проверить, что snackbar отображается")
    public SnackbarComponent checkSnackbarVisible() {
        self.shouldBe(visible);
        alert.shouldBe(visible);
        message.shouldBe(visible);
        closeButton.shouldBe(visible);
        return this;
    }

    @Step("Проверить текст snackbar: {text}")
    public SnackbarComponent checkMessage(String text) {
        message.shouldHave(text(text));
        return this;
    }

    @Step("Закрыть snackbar")
    public SnackbarComponent close() {
        closeButton.click();
        self.should(disappear);
        return this;
    }
}