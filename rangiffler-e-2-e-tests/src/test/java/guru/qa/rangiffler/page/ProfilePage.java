package guru.qa.rangiffler.page;

import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.page.component.SideBarComponent;
import guru.qa.rangiffler.utils.ScreenDiffResult;
import io.qameta.allure.Step;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ProfilePage extends BasePage<ProfilePage> {

    public static final String url = Config.getInstance().frontUrl() + "profile";

    private final SelenideElement pageTitle = $("h2"),
            avatarInput = $("#image__input"),
            avatarImage = $("img[class*='MuiAvatar-img']"),
            updateAvatarButton = $("label[for='image__input']"),
            firstNameInput = $("#firstname"),
            surnameInput = $("#surname"),
            usernameInput = $("#username"),
            locationSelect = $("#location"),
            locationValueInput = $("#select-location"),
            locationMenu = $("#menu-location"),

            resetButton = $$("button[type='button']").findBy(exactText("Reset")),
            saveButton = $("button[type='submit']");

    private final SideBarComponent sideBar = new SideBarComponent(
            $("a[href='/profile']").closest("ul")
    );

    @Step("Проверить загрузку страницы Profile")
    public ProfilePage checkProfilePageLoaded() {
        pageTitle.shouldBe(visible).shouldHave(exactText("My profile"));
        avatarInput.should(exist);
        updateAvatarButton.shouldBe(visible);
        firstNameInput.shouldBe(visible);
        surnameInput.shouldBe(visible);
        usernameInput.shouldBe(visible).shouldBe(disabled);
        locationSelect.shouldBe(visible).shouldNotBe(empty);
        resetButton.shouldBe(visible);
        saveButton.shouldBe(visible);
        return this;
    }

    @Step("Установить First Name: {firstName}")
    public ProfilePage setFirstName(String firstName) {
        replaceInputValue(firstNameInput, firstName);
        return this;
    }

    @Step("Установить Surname: {surname}")
    public ProfilePage setSurname(String surname) {
        replaceInputValue(surnameInput, surname);
        return this;
    }

    @Step("Загрузить изображение профиля из classpath: {path}")
    public ProfilePage uploadProfileImage(String path) {
        avatarInput.uploadFromClasspath(path);
        return this;
    }

    @Step("Проверить Username: {username}")
    public ProfilePage checkUsername(String username) {
        usernameInput.shouldHave(value(username));
        return this;
    }

    @Step("Проверить First Name: {firstName}")
    public ProfilePage checkFirstName(String firstName) {
        firstNameInput.shouldHave(value(firstName));
        return this;
    }

    @Step("Проверить Surname: {surname}")
    public ProfilePage checkSurname(String surname) {
        surnameInput.shouldHave(value(surname));
        return this;
    }

    @Step("Проверить выбранную локацию: {location}")
    public ProfilePage checkLocation(String location) {
        locationSelect.shouldHave(text(location));
        return this;
    }

    @Step("Открыть список стран")
    public ProfilePage openLocationSelect() {
        locationSelect.shouldBe(visible).click();
        locationMenu.shouldBe(visible);
        return this;
    }

    @Step("Выбрать страну по коду: {countryCode}")
    public ProfilePage selectLocationByCode(String countryCode) {
        openLocationSelect();
        locationMenu.$("li[data-value='" + countryCode + "']").shouldBe(visible).click();
        locationMenu.should(disappear);
        return this;
    }

    @Step("Проверить выбранную страну: {countryName} ({countryCode})")
    public ProfilePage checkSelectedLocation(String countryName, String countryCode) {
        locationSelect.shouldHave(text(countryName));
        locationValueInput.shouldHave(value(countryCode));
        return this;
    }

    @Step("Запись новых firstname: {firstName} и surname: {surname} в поля ввода")
    public ProfilePage setFirstnameAndSurnameInProfile(String firstName, String surname) {
        setFirstName(firstName);
        setSurname(surname);
        return this;
    }

    @Step("Проверка сохранения новых имени и фамилии")
    public ProfilePage checkFirstnameAndSurnameAfterSafe(String firstName, String surname) {
        checkFirstName(firstName);
        checkSurname(surname);
        return this;
    }

    @Step("Проверка скриншота загруженного аватара")
    public ProfilePage checkAvatarScreenshot(BufferedImage expected) throws IOException {
        avatarImage.shouldBe(visible);
        BufferedImage actual = ImageIO.read(avatarImage.screenshot());

        ScreenDiffResult diffResult = new ScreenDiffResult(expected, actual);
        assertFalse(diffResult.getAsBoolean(), "Screen comparison failure");

        return this;
    }

    @Step("Нажать Save")
    public ProfilePage clickSave() {
        saveButton.click();
        return this;
    }

    @Step("Нажать Reset")
    public ProfilePage clickReset() {
        resetButton.click();
        return this;
    }

    @Step("Проверить элементы сайдбара")
    public ProfilePage checkSideBarElements() {
        sideBar.checkSideBarElements();
        return this;
    }

    @Step("Получить текущее значение First Name")
    public String getCurrentFirstName() {
        return firstNameInput.shouldBe(visible).getValue();
    }

    @Step("Получить текущее значение Surname")
    public String getCurrentSurname() {
        return surnameInput.shouldBe(visible).getValue();
    }

    @Step("Получить текущее название выбранной локации")
    public String getCurrentLocationName() {
        return locationSelect.shouldBe(visible).getText().trim();
    }

    @Step("Получить текущий код выбранной локации")
    public String getCurrentLocationCode() {
        return locationValueInput.should(exist).getValue();
    }

    @Step("Сделать скриншот текущего аватара")
    public BufferedImage getCurrentAvatarScreenshot() throws IOException {
        avatarImage.shouldBe(visible);
        return ImageIO.read(avatarImage.screenshot());
    }

    @Step("Проверить, что все редактируемые поля и аватар сброшены к исходному состоянию")
    public ProfilePage checkAllEditableFieldsAfterReset(
            String expectedFirstName,
            String expectedSurname,
            String expectedLocationName,
            String expectedLocationCode,
            BufferedImage expectedAvatar
    ) throws IOException {
        checkFirstName(expectedFirstName);
        checkSurname(expectedSurname);
        checkSelectedLocation(expectedLocationName, expectedLocationCode);
        checkAvatarScreenshot(expectedAvatar);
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