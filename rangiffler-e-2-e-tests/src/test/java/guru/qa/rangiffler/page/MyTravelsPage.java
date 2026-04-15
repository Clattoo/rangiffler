package guru.qa.rangiffler.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.page.component.PhotoCardComponent;
import guru.qa.rangiffler.page.component.PhotoDialogComponent;
import guru.qa.rangiffler.page.component.SideBarComponent;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class MyTravelsPage extends BasePage<MyTravelsPage> {

    private final SelenideElement pageTitle = $("h2"),
            mapContainer = $("figure.worldmap__figure-container"),
            onlyMyTravelsButton = $("button[value='my']"),
            withFriendsButton = $("button[value='friends']"),
            openDrawerButton = $("button[aria-label='open drawer']"),
            logoutButton = $("button[aria-label='Logout']"),
            addPhotoButton = $$("button[type='button']").findBy(text("Add photo")),
            nextButton = $$("button[type='button']").findBy(text("Next")),
            previousButton = $$("button[type='button']").findBy(text("Previous"));

    private final SideBarComponent sideBar = new SideBarComponent(
            $("a[href='/profile']").closest("ul")
    );

    private final PhotoDialogComponent photoDialog = new PhotoDialogComponent(
            $("div[role='dialog']")
    );

    private final ElementsCollection photoCards = $$("div.MuiGrid-root.MuiGrid-item div.MuiPaper-root");

    @Step("Проверить загрузку страницы My Travels")
    public MyTravelsPage checkMyTravelsPageLoaded() {
        pageTitle.shouldHave(text("Travels map")).shouldBe(visible);
        mapContainer.shouldBe(visible);
        onlyMyTravelsButton.shouldBe(visible);
        withFriendsButton.shouldBe(visible);
        openDrawerButton.shouldBe(visible);
        logoutButton.shouldBe(visible);
        return this;
    }

    public SideBarComponent sideBar() {
        return sideBar;
    }

    public PhotoDialogComponent photoDialog() {
        return photoDialog;
    }

    @Step("Нажать на кнопку Next")
    public MyTravelsPage clickNextButton() {
        nextButton.click();
        return this;
    }

    @Step("Нажать на кнопку Previous")
    public MyTravelsPage clickPreviousButton() {
        previousButton.click();
        return this;
    }

    @Step("Показать только мои путешествия")
    public MyTravelsPage clickOnlyMyTravels() {
        onlyMyTravelsButton.click();
        return this;
    }

    @Step("Показать путешествия с друзьями")
    public MyTravelsPage clickWithFriends() {
        withFriendsButton.click();
        return this;
    }

    @Step("Нажать Logout")
    public LandingPage clickLogout() {
        logoutButton.click();
        return new LandingPage();
    }

    @Step("Открыть сайдбар")
    public MyTravelsPage clickOpenDrawerButton() {
        openDrawerButton.click();
        return this;
    }

    @Step("Проверить элементы сайдбара")
    public MyTravelsPage checkSideBarElements() {
        sideBar.checkSideBarElements();
        return this;
    }

    @Step("Клинкуть на кнопку добавления нового фото")
    public MyTravelsPage clickAddPhotoButton() {
        addPhotoButton.click();
        return this;
    }

    @Step("Проверить, что карточки фото отображаются")
    public MyTravelsPage checkPhotoCardsPresent() {
        photoCards.shouldHave(sizeGreaterThan(0));
        return this;
    }

    @Step("Проверить, что карточки фото не отображаются")
    public MyTravelsPage checkPhotoCardsNotExists() {
        photoCards.shouldHave(size(0));
        return this;
    }

    @Step("Проверить количество карточек фото: {expectedCount}")
    public MyTravelsPage checkPhotoCardsCount(int expectedCount) {
        photoCards.shouldHave(size(expectedCount));
        return this;
    }

    public PhotoCardComponent photoCard(int index) {
        return new PhotoCardComponent(photoCards.get(index));
    }
}