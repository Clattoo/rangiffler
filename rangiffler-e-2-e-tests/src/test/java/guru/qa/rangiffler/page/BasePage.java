package guru.qa.rangiffler.page;

import guru.qa.rangiffler.page.component.SnackbarComponent;
import io.qameta.allure.Step;

public abstract class BasePage<T extends BasePage<?>> {

    protected final SnackbarComponent snackbar = new SnackbarComponent();

    @SuppressWarnings("unchecked")
    @Step("Проверить сообщение алерта: {text}")
    public T checkSnackbarText(String text) {
        snackbar.checkSnackbarVisible().checkMessage(text);
        return (T) this;
    }
}