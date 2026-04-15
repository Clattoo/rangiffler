package guru.qa.rangiffler.test.web;

import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.page.PeoplePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(BrowserExtension.class)
public class PeopleTest {

    private static final Config CFG = Config.getInstance();

    private static final String removeFriendText = "Friend deleted",
            invitationSentText = "Invitation sent";

    @User(
            partners = {
                    @Partner,
                    @Partner,
                    @Partner
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Friends: друзья отображаются для пользователя")
    public void userCanSeeFriendsInFriendsList(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .checkFriendsRowsCount(3);
    }

    @User(
            partners = {
                    @Partner,
                    @Partner,
                    @Partner
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Friends: пользователь может удалить друга")
    public void userCanRemoveFriendFromFriendsList(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .checkFriendsRowsCount(3);

        final String friendUsername = peoplePage.getFriendUsernameByIndex(0);

        peoplePage.clickRemoveButton(friendUsername)
                .checkSnackbarText(removeFriendText);

        Selenide.refresh();

        peoplePage.waitForFriendsListLoaded()
                .checkFriendsRowsCount(2)
                .checkFriendNotPresentInTable(friendUsername);
    }

    @User(
            partners = {
                    @Partner,
                    @Partner,
                    @Partner
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Friends: пользователь может найти определенного друга через Search")
    public void userCanFilterFriendsInFriendsList(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .checkFriendsRowsCount(3);

        final String friendUsername = peoplePage.getFriendUsernameByIndex(0);

        peoplePage.searchPeople(friendUsername)
                .checkFriendsRowsCount(1)
                .checkUserPresentInTable(friendUsername);
    }

    @User(
            partners = {
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner,
                    @Partner
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Friends: пользователь может переключать вкладки при наличии более чем 10 друзей")
    public void userCanSwitchPagesOnFriendsTab(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .checkFriendsRowsCount(10)
                .clickNextButton()
                .checkFriendsRowsCount(1)
                .clickPreviousButton()
                .checkFriendsRowsCount(10);
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Outcome Invitations: исходные заявки отображаются в списке у пользователя")
    public void userCanSeeOutcomeInvitationsInOutcomeInvitationsList(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickOutcomeInvitationsTab()
                .checkOutcomeInvitationsRowsCount(3);
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Outcome Invitations: пользователь может найти определенного человека через Search")
    public void userCanFilterPeopleInOutcomeInvitationsList(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickOutcomeInvitationsTab()
                .checkOutcomeInvitationsRowsCount(3);

        final String outcomeInvitationUsername = peoplePage.getOutcomeInvitationsUsernameByIndex(0);

        peoplePage.searchPeople(outcomeInvitationUsername)
                .checkOutcomeInvitationsRowsCount(1)
                .checkUserPresentInTable(outcomeInvitationUsername);
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT),
                    @Partner(status = FriendshipStatus.INVITATION_SENT)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Outcome Invitations: пользователь может переключать страницу при наличии более чем 10 полученных приглашений")
    public void userCanSwitchPagesOnOutcomeInvitationsTab(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .clickOutcomeInvitationsTab()
                .checkTableHeaders()
                .checkOutcomeInvitationsRowsCount(10)
                .clickNextButton()
                .checkOutcomeInvitationsRowsCount(1)
                .clickPreviousButton()
                .checkOutcomeInvitationsRowsCount(10);
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Income Invitations: входящие заявки отображаются в списке у пользователя")
    public void userCanSeeIncomeInvitationsInIncomeInvitationsList(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickIncomeInvitationsTab()
                .checkIncomeInvitationsRowsCount(3);
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Income Invitations: пользователь может найти определенного человека через Search")
    public void userCanFilterPeopleInIncomeInvitationsList(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickIncomeInvitationsTab()
                .checkIncomeInvitationsRowsCount(3);

        final String incomeInvitationUsername = peoplePage.getIncomeInvitationsUsernameByIndex(0);

        peoplePage.searchPeople(incomeInvitationUsername)
                .checkIncomeInvitationsRowsCount(1)
                .checkUserPresentInTable(incomeInvitationUsername);
    }


    @User(
            partners = {
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка Income Invitations: пользователь может переключать страницу при наличии более чем 10 исходящих приглашений")
    public void userCanSwitchPagesOnIncomeInvitationsTab(UserModel user) {
        Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickIncomeInvitationsTab()
                .checkIncomeInvitationsRowsCount(10)
                .clickNextButton()
                .checkIncomeInvitationsRowsCount(1)
                .clickPreviousButton()
                .checkIncomeInvitationsRowsCount(10);
    }

    @User
    @Test
    @ApiLogin
    @DisplayName("Вкладка All People: пользователь может переключать страницу при наличии более чем 10 пользователей в базе")
    public void userCanSwitchPagesOnAllPeopleTab(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickAllPeopleTab()
                .checkAllPeopleRowsCount(10);

        final String allPeopleUsername = peoplePage.getAllPeopleUsernameByIndex(0);

        peoplePage.clickNextButton()
                .checkUserNotPresentInTable(allPeopleUsername)
                .clickPreviousButton()
                .checkAllPeopleRowsCount(10)
                .checkUserPresentInTable(allPeopleUsername);
    }

    @User
    @Test
    @ApiLogin
    @DisplayName("Вкладка All People: пользователь может отправить заявку в друзья другому пользователю")
    public void userCanSendFriendInviteOnAllPeopleTab(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .clickAllPeopleTab();

        final String allPeopleUsername = peoplePage.getAllPeopleUsernameByIndex(0);

        peoplePage.clickAddButton(allPeopleUsername)
                .checkSnackbarText(invitationSentText)
                .clickOutcomeInvitationsTab()
                .checkUserPresentInTable(allPeopleUsername);

    }

    @User(
            partners = {
                    @Partner
            }
    )
    @Test
    @ApiLogin
    @DisplayName("Вкладка All People: пользователь может удалить друга из списка пользователей")
    public void userCanRemoveFriendOnAllPeopleTab(UserModel user) {
        PeoplePage peoplePage = Selenide.open(PeoplePage.url, PeoplePage.class)
                .checkPeoplePageLoaded()
                .checkTableHeaders()
                .checkFriendsRowsCount(1);

        final String friendUsername = peoplePage.getFriendUsernameByIndex(0);

        peoplePage.clickAllPeopleTab()
                .searchPeople(friendUsername)
                .clickRemoveButton(friendUsername)
                .checkSnackbarText(removeFriendText);

                Selenide.refresh();

        peoplePage.clickFriendsTab()
                .checkUserNotPresentInTable(friendUsername);
    }
}
