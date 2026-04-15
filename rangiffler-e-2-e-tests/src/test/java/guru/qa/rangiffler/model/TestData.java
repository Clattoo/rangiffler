package guru.qa.rangiffler.model;

import guru.qa.rangiffler.data.TestPhoto;

import java.util.List;

public record TestData(
        String password,
        List<UserModel> incomeInvitations,
        List<UserModel> outcomeInvitations,
        List<UserModel> friends,
        List<TestPhoto> photos
) {
}
