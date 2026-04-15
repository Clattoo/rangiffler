package guru.qa.rangiffler.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.page.component.SideBarComponent;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class PeoplePage extends BasePage<PeoplePage> {

    public static final String url = Config.getInstance().frontUrl() + "people";

    private final SelenideElement openDrawerButton = $("button[aria-label='open drawer']");
    private final SelenideElement logoutButton = $("button[aria-label='Logout']");

    private final SideBarComponent sideBar = new SideBarComponent(
            $("a[href='/profile']").closest("ul")
    );

    private final SelenideElement tabsBlock = $("div[aria-label='People tabs']"),
            friendsTab = $$("button[role='tab']").findBy(text("Friends")),
            allPeopleTab = $$("button[role='tab']").findBy(text("All People")),
            outcomeInvitationsTab = $$("button[role='tab']").findBy(text("Outcome invitations")),
            incomeInvitationsTab = $$("button[role='tab']").findBy(text("Income invitations")),
            selectedTab = $("button[role='tab'][aria-selected='true']"),
            friendsTabPanel = $("#simple-tabpanel-friends"),
            friendsTableBody = $("#simple-tabpanel-friends tbody"),
            searchInput = $("input[aria-label='search people']"),
            searchButton = $("button[aria-label='search']"),
            peopleTable = $("table[aria-labelledby='tableTitle']"),
            tableHead = $("table[aria-labelledby='tableTitle'] thead"),
            tableBody = $("table[aria-labelledby='tableTitle'] tbody"),
            previousButton = $$("button[type='button']").findBy(text("Previous")),
            nextButton = $$("button[type='button']").findBy(text("Next"));

    private final ElementsCollection tableRows = $$("table[aria-labelledby='tableTitle'] tbody tr"),
            tableHeaders = $$("table[aria-labelledby='tableTitle'] thead th"),
            friendsRows = $$("#simple-tabpanel-friends tbody tr"),
            allRows = $$("#simple-tabpanel-all tbody tr"),
            outcomeRows = $$("#simple-tabpanel-outcome tbody tr"),
            incomeRows = $$("#simple-tabpanel-income tbody tr");


    @Step("Проверить загрузку страницы People")
    public PeoplePage checkPeoplePageLoaded() {
        openDrawerButton.shouldBe(visible);
        logoutButton.shouldBe(visible);
        tabsBlock.shouldBe(visible);
        friendsTab.shouldBe(visible);
        allPeopleTab.shouldBe(visible);
        outcomeInvitationsTab.shouldBe(visible);
        incomeInvitationsTab.shouldBe(visible);
        friendsTabPanel.shouldBe(visible);
        searchInput.shouldBe(visible);
        searchButton.shouldBe(visible);
        peopleTable.shouldBe(visible);
        tableHead.shouldBe(visible);
//        tableBody.shouldBe(visible);
        previousButton.shouldBe(visible);
        nextButton.shouldBe(visible);
        return this;
    }

    @Step("Открыть сайдбар")
    public PeoplePage clickOpenDrawerButton() {
        openDrawerButton.click();
        return this;
    }

    public SideBarComponent sideBar() {
        return sideBar;
    }

    @Step("Проверить элементы сайдбара")
    public PeoplePage checkSideBarElements() {
        sideBar.checkSideBarElements();
        return this;
    }

    @Step("Открыть вкладку Friends")
    public PeoplePage clickFriendsTab() {
        friendsTab.click();
        return this;
    }

    @Step("Открыть вкладку All People")
    public PeoplePage clickAllPeopleTab() {
        allPeopleTab.click();
        return this;
    }

    @Step("Открыть вкладку Outcome invitations")
    public PeoplePage clickOutcomeInvitationsTab() {
        outcomeInvitationsTab.click();
        return this;
    }

    @Step("Открыть вкладку Income invitations")
    public PeoplePage clickIncomeInvitationsTab() {
        incomeInvitationsTab.click();
        return this;
    }

    @Step("Проверить выбранную вкладку: {tabName}")
    public PeoplePage checkSelectedTab(String tabName) {
        selectedTab.shouldHave(exactText(tabName));
        return this;
    }

    @Step("Проверить, что открыта вкладка Friends")
    public PeoplePage checkFriendsTabOpened() {
        friendsTab.shouldHave(attribute("aria-selected", "true"));
        friendsTabPanel.shouldBe(visible);
        return this;
    }

    @Step("Ввести в поиск пользователей: {value}")
    public PeoplePage setSearchValue(String value) {
        searchInput.setValue(value);
        return this;
    }

    @Step("Нажать кнопку поиска")
    public PeoplePage clickSearchButton() {
        searchButton.click();
        return this;
    }

    @Step("Выполнить поиск пользователя: {value}")
    public PeoplePage searchPeople(String value) {
        setSearchValue(value);
        clickSearchButton();
        return this;
    }

    @Step("Проверить заголовки таблицы People")
    public PeoplePage checkTableHeaders() {
        tableHeaders.get(0).shouldHave(text("Avatar"));
        tableHeaders.get(1).shouldHave(text("Username"));
        tableHeaders.get(2).shouldHave(text("Name"));
        tableHeaders.get(3).shouldHave(text("Surname"));
        tableHeaders.get(4).shouldHave(text("Location"));
        tableHeaders.get(5).shouldHave(text("Actions"));
        return this;
    }

    @Step("Получить строку пользователя по username: {username}")
    public SelenideElement rowByUsername(String username) {
        return tableRows.findBy(text(username));
    }

    @Step("Получить строку друга по username: {username}")
    public SelenideElement friendRowByUsername(String username) {
        return friendsRows.findBy(text(username));
    }

    @Step("Проверить наличие пользователя в таблице: {username}")
    public PeoplePage checkUserPresentInTable(String username) {
        rowByUsername(username).shouldBe(visible);
        return this;
    }

    @Step("Проверить отсутствия пользователя в таблице: {username}")
    public PeoplePage checkUserNotPresentInTable(String username) {
        rowByUsername(username).shouldNotBe(visible);
        return this;
    }

    @Step("Нажать Remove у друга: {username}")
    public PeoplePage clickRemoveButton(String username) {
        rowByUsername(username).$("button").shouldHave(text("Remove")).click();
        return this;
    }

    @Step("Нажать Add у пользователя: {username}")
    public PeoplePage clickAddButton(String username) {
        rowByUsername(username).$("button").shouldHave(text("Add")).click();
        return this;
    }

    @Step("Проверить количество строк в таблице: {expectedSize}")
    public PeoplePage checkRowsCount(int expectedSize) {
        tableRows.shouldHave(size(expectedSize));
        return this;
    }

    @Step("Проверить количество строк во вкладке Friends: {expectedSize}")
    public PeoplePage checkFriendsRowsCount(int expectedSize) {
        friendsRows.shouldHave(size(expectedSize));
        return this;
    }

    @Step("Проверить количество строк во вкладке All People: {expectedSize}")
    public PeoplePage checkAllPeopleRowsCount(int expectedSize) {
        allRows.shouldHave(size(expectedSize));
        return this;
    }

    @Step("Проверить количество строк во вкладке Outcome Invitations: {expectedSize}")
    public PeoplePage checkOutcomeInvitationsRowsCount(int expectedSize) {
        outcomeRows.shouldHave(size(expectedSize));
        return this;
    }

    @Step("Проверить количество строк во вкладке Income Invitations: {expectedSize}")
    public PeoplePage checkIncomeInvitationsRowsCount(int expectedSize) {
        incomeRows.shouldHave(size(expectedSize));
        return this;
    }

    @Step("Получить username друга из строки с индексом: {index}")
    public String getFriendUsernameByIndex(int index) {
        return friendsRows.get(index)
                .$("td")
                .shouldBe(visible)
                .getText()
                .trim();
    }

    @Step("Получить username пользователя с исходящими заявками из строки с индексом: {index}")
    public String getOutcomeInvitationsUsernameByIndex(int index) {
        return outcomeRows.get(index)
                .$("td")
                .shouldBe(visible)
                .getText()
                .trim();
    }

    @Step("Получить username пользователя с входящими заявками из строки с индексом: {index}")
    public String getIncomeInvitationsUsernameByIndex(int index) {
        return incomeRows.get(index)
                .$("td")
                .shouldBe(visible)
                .getText()
                .trim();
    }

    @Step("Получить username пользователя со страницы со всеми пользователями из строки с индексом: {index}")
    public String getAllPeopleUsernameByIndex(int index) {
        return allRows.get(index)
                .$("td")
                .shouldBe(visible)
                .getText()
                .trim();
    }

    @Step("Проверить, что друг отсутствует в таблице Friends: {username}")
    public PeoplePage checkFriendNotPresentInTable(String username) {
        friendRowByUsername(username).shouldNot(exist);
        return this;
    }

    @Step("Дождаться загрузки списка друзей")
    public PeoplePage waitForFriendsListLoaded() {
        friendsTabPanel.shouldBe(visible);
        friendsTableBody.shouldBe(visible);
        friendsRows.first().shouldBe(visible);
        return this;
    }

    @Step("Нажать кнопку Previous")
    public PeoplePage clickPreviousButton() {
        previousButton.click();
        return this;
    }

    @Step("Нажать кнопку Next")
    public PeoplePage clickNextButton() {
        nextButton.click();
        return this;
    }
}