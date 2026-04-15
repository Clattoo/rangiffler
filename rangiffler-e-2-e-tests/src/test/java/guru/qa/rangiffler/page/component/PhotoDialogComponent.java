package guru.qa.rangiffler.page.component;

import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.page.MyTravelsPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.executeJavaScript;

public class PhotoDialogComponent extends BaseComponent<PhotoDialogComponent> {

    private final SelenideElement title = self.$("h2"),
            imageInput = self.$("#image__input"),
            uploadImageButton = self.$("label[for='image__input']"),
            countrySelect = self.$("#country"),
            countryValueInput = self.$("#select-country"),
            countryMenu = $("ul[role='listbox'][aria-labelledby='select-country-label']"),
            descriptionInput = self.$("#description"),
            saveButton = self.$("button[type='submit']"),
            closeButton = self.$$("button[type='button']").findBy(text("Close"));

    public PhotoDialogComponent(SelenideElement self) {
        super(self);
    }

    @Step("Проверить загрузку диалогового окна")
    public PhotoDialogComponent checkPhotoDialogLoaded(String titleName) {
        self.shouldBe(visible);
        title.shouldHave(text(titleName)).shouldBe(visible);
        imageInput.should(exist);
        uploadImageButton.shouldBe(visible);
        countrySelect.shouldBe(visible);
        descriptionInput.shouldBe(visible);
        saveButton.shouldBe(visible).shouldHave(exactText("Save"));
        closeButton.shouldBe(visible);
        return this;
    }

    @Step("Загрузить изображение в диалоговом окне фото: {path}")
    public PhotoDialogComponent uploadImage(String path) {
        imageInput.uploadFromClasspath(path);
        return this;
    }

    @Step("Установить описание фото: {description}")
    public PhotoDialogComponent setDescription(String description) {
        replaceInputValue(descriptionInput, description);
        return this;
    }

    @Step("Нажать Save в диалоговом окне фото")
    public MyTravelsPage clickSave() {
        saveButton.click();
        return new MyTravelsPage();
    }

    @Step("Нажать Close в диалоговом окне фото")
    public PhotoDialogComponent clickClose() {
        closeButton.click();
        return this;
    }

    @Step("Открыть список стран в диалоговом окне фото")
    public PhotoDialogComponent openCountrySelect() {
        countrySelect.shouldBe(visible).click();
        countryMenu.shouldBe(visible);
        return this;
    }

    @Step("Выбрать страну по коду в диалоговом окне фото: {countryCode}")
    public PhotoDialogComponent selectCountryByCode(String countryCode) {
        openCountrySelect();
        countryMenu.$("li[data-value='" + countryCode + "']")
                .shouldBe(visible)
                .click();
        countryMenu.should(disappear);
        return this;
    }

    @Step("Проверить выбранную страну в диалоговом окне фото: {countryName} ({countryCode})")
    public PhotoDialogComponent checkSelectedCountry(String countryName, String countryCode) {
        countrySelect.shouldHave(text(countryName));
        countryValueInput.shouldHave(value(countryCode));
        return this;
    }

    private void replaceInputValue(SelenideElement input, String newValue) {
        input.shouldBe(visible);

        executeJavaScript("""
        const element = arguments[0];
        const value = arguments[1];

        const prototype = Object.getPrototypeOf(element);
        const valueSetter = Object.getOwnPropertyDescriptor(prototype, 'value').set;
        valueSetter.call(element, '');

        element.dispatchEvent(new Event('input', { bubbles: true }));
        element.dispatchEvent(new Event('change', { bubbles: true }));

        valueSetter.call(element, value);

        element.dispatchEvent(new Event('input', { bubbles: true }));
        element.dispatchEvent(new Event('change', { bubbles: true }));
        """, input, newValue);

        input.shouldHave(value(newValue));
    }
}