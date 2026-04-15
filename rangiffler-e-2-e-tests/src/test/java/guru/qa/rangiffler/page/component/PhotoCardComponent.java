package guru.qa.rangiffler.page.component;

import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.page.MyTravelsPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;

public class PhotoCardComponent extends BaseComponent<PhotoCardComponent> {

    private final SelenideElement image = self.$("img.photo-card__image"),
            countryFlag = self.$("h3 img[alt]"),
            countryName = self.$("h3"),
            description = self.$("p.photo-card__content"),
            editButton = self.$$("button").findBy(text("Edit")),
            deleteButton = self.$$("button").findBy(text("Delete"));

    public PhotoCardComponent(SelenideElement self) {
        super(self);
    }

    @Step("Проверить видимость карточки фото")
    public PhotoCardComponent checkPhotoCardVisible() {
        self.shouldBe(visible);
        image.shouldBe(visible);
        countryFlag.shouldBe(visible);
        countryName.shouldBe(visible);
        description.shouldBe(visible);
        editButton.shouldBe(visible);
        deleteButton.shouldBe(visible);
        return this;
    }

    @Step("Проверить описание фото: {expectedDescription}")
    public PhotoCardComponent checkDescription(String expectedDescription) {
        description.shouldHave(exactText(expectedDescription));
        return this;
    }

    @Step("Проверить страну фото: {expectedCountryName}")
    public PhotoCardComponent checkCountry(String expectedCountryName) {
        countryName.shouldHave(text(expectedCountryName));
        countryFlag.shouldHave(attribute("alt", expectedCountryName));
        return this;
    }

    @Step("Проверить, что изображение загружено")
    public PhotoCardComponent checkImageLoaded() {
        image.shouldHave(attributeMatching("src", ".+"));
        return this;
    }

    @Step("Нажать Edit у фото")
    public MyTravelsPage clickEditButton() {
        editButton.click();
        return new MyTravelsPage();
    }

    @Step("Нажать Delete у фото")
    public MyTravelsPage clickDeleteButton() {
        deleteButton.click();
        return new MyTravelsPage();
    }

    @Step("Проверить отсутствие кнопок Edit и Delete")
    public PhotoCardComponent checkEditAndDeleteButtonsNotExists() {
        deleteButton.shouldNot(exist);
        editButton.shouldNot(exist);
        return this;
    }
}