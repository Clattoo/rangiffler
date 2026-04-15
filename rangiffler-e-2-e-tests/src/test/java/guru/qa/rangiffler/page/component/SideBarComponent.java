package guru.qa.rangiffler.page.component;

import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.page.MyTravelsPage;
import guru.qa.rangiffler.page.PeoplePage;
import guru.qa.rangiffler.page.ProfilePage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;

public class SideBarComponent extends BaseComponent<SideBarComponent> {

    private final SelenideElement profileLink = self.$("a[href='/profile']"),
            myMapLink = self.$("a[href='/my-travels']"),
            peopleLink = self.$("a[href='/people']");

    public SideBarComponent(SelenideElement self) {
        super(self);
    }

    @Step("Проверить элементы бокового меню")
    public SideBarComponent checkSideBarElements() {
        profileLink.shouldBe(visible);
        myMapLink.shouldBe(visible);
        peopleLink.shouldBe(visible);
        return this;
    }

    @Step("Открыть страницу Profile")
    public ProfilePage clickProfile() {
        profileLink.click();
        return new ProfilePage();
    }

    @Step("Открыть страницу My map")
    public MyTravelsPage clickMyMap() {
        myMapLink.click();
        return new MyTravelsPage();
    }

    @Step("Открыть страницу People")
    public PeoplePage clickPeople() {
        peopleLink.click();
        return new PeoplePage();
    }
}