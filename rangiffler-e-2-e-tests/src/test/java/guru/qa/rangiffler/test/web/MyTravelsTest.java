package guru.qa.rangiffler.test.web;

import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.Photo;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.page.MyTravelsPage;
import guru.qa.rangiffler.utils.RandomDataUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(BrowserExtension.class)
public class MyTravelsTest {

    private static final Config CFG = Config.getInstance();

    private final static String randomDescription = RandomDataUtils.description(),
            successCreatedPhoto = "New post created",
            successDeletedPhoto = "Post deleted",
            successEditedPhoto = "Post updated",
            successLikedPhoto = "Post was succesfully liked",
            firstPhotoDescription = "First Photo",
            lastPhotoDescription = "Last Photo",
            addPhotoTitleName = "Add photo",
            editPhotoTitleName = "Edit photo",
            photoToUpload = "img/stock_2.jpg",
            countryCode = "gb",
            countryName = "United Kingdom";

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может выйти из аккаунта по нажатию кнопки logout")
    public void userCanLogoutFromAccountAfteClickToLogoutButton(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickLogout()
                .checkThatLandingPageLoaded();
    }

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может раскрыть сайдбар")
    public void userCanOpenSideBar(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickOpenDrawerButton()
                .checkSideBarElements();
    }

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может перейти в раздел Profile из сайдбара")
    public void userCanMoveToProfilePageFromSidebarButton(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickOpenDrawerButton()
                .sideBar()
                .checkSideBarElements()
                .clickProfile()
                .checkProfilePageLoaded()
                .checkUsername(user.getUsername());
    }

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может перейти в раздел People из сайдбара")
    public void userCanMoveToPeoplePageFromSidebarButton(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickOpenDrawerButton()
                .sideBar()
                .checkSideBarElements()
                .clickPeople()
                .checkPeoplePageLoaded();
    }

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может открыть окно с добавлением нового фото")
    public void userCanOpenAddNewPhotoDialog(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickAddPhotoButton()
                .photoDialog()
                .checkPhotoDialogLoaded(addPhotoTitleName);
    }

    @User
    @ApiLogin
    @Test
    @DisplayName("Пользователь может добавить новое фото")
    public void userCanAddNewPhoto(UserModel user) {
        MyTravelsPage myTravelsPage = Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickAddPhotoButton()
                .photoDialog()
                .checkPhotoDialogLoaded(addPhotoTitleName)
                .setDescription(randomDescription)
                .selectCountryByCode(countryCode)
                .checkSelectedCountry(countryName, countryCode)
                .uploadImage(photoToUpload)
                .clickSave()
                .checkSnackbarText(successCreatedPhoto);

        Selenide.refresh();

        myTravelsPage.checkPhotoCardsPresent()
                .photoCard(0)
                .checkPhotoCardVisible()
                .checkDescription(randomDescription)
                .checkCountry(countryName)
                .checkImageLoaded();
    }

    @User (
            photos = @Photo
    )
    @ApiLogin
    @Test
    @DisplayName("Пользователь может удалить фото")
    public void userCanDeletePhoto(UserModel user) {
        MyTravelsPage myTravelsPage = Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .checkPhotoCardsPresent()
                .photoCard(0)
                .clickDeleteButton()
                .checkSnackbarText(successDeletedPhoto);

        Selenide.refresh();
        myTravelsPage.checkPhotoCardsNotExists();
    }

    @User (
            photos = @Photo
    )
    @ApiLogin
    @Test
    @DisplayName("Пользователь может редактировать фото")
    public void userCanEditPhoto(UserModel user) {
        MyTravelsPage myTravelsPage = Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .checkPhotoCardsPresent()
                .photoCard(0)
                .clickEditButton()
                .photoDialog()
                .checkPhotoDialogLoaded(editPhotoTitleName)
                .setDescription(randomDescription)
                .selectCountryByCode(countryCode)
                .checkSelectedCountry(countryName, countryCode)
                .uploadImage(photoToUpload)
                .clickSave()
                .checkSnackbarText(successEditedPhoto);

        Selenide.refresh();
        myTravelsPage.checkPhotoCardsPresent()
                .photoCard(0)
                .checkPhotoCardVisible()
                .checkDescription(randomDescription)
                .checkCountry(countryName)
                .checkImageLoaded();
    }

    @User (
            partners = @Partner(
                    photos = @Photo
            )
    )
    @ApiLogin
    @Test
    @DisplayName("Пользователь может посмотреть фотографию друга")
    public void userCanSeeFriendsPhoto(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickWithFriends()
                .checkPhotoCardsPresent();
    }

    @User (
            partners = @Partner(
                    photos = @Photo
            )
    )
    @ApiLogin
    @Test
    @DisplayName("Пользователь не может редактировать или удалить фотографию друга")
    public void editAndDeleteButtonsNotExistForFriendsPhotos(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .clickWithFriends()
                .checkPhotoCardsPresent()
                .photoCard(0)
                .checkEditAndDeleteButtonsNotExists();
    }

    @User (
            photos = {
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo,
                    @Photo
            }
    )
    @ApiLogin
    @Test
    @DisplayName("Пользователь может переключать страницы с фото при наличии более 12 фото")
    public void userCanClickNextAndPreviousButtonsWhen(UserModel user) {
        Selenide.open(CFG.frontUrl(), MyTravelsPage.class)
                .checkMyTravelsPageLoaded()
                .checkPhotoCardsPresent()
                .checkPhotoCardsCount(12)
                .clickNextButton()
                .checkPhotoCardsPresent()
                .checkPhotoCardsCount(1)
                .clickPreviousButton()
                .checkPhotoCardsPresent()
                .checkPhotoCardsCount(12);
    }
}
