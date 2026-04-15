package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.TestPhoto;
import guru.qa.rangiffler.data.TestUser;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.model.UserModel;

public interface UserClient {
    UserModel createUser(String username, String password, String firstname, String surname, String countryCode, String avatar);

    TestPhoto createPhoto(TestPhoto photo);

    UserModel createPartner(UserModel targetUser, Partner partner);

    void deleteUser(TestUser user);
}
