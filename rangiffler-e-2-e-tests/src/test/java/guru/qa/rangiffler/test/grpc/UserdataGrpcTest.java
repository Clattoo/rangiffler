package guru.qa.rangiffler.test.grpc;

import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.grpc.ConnectionType;
import guru.qa.rangiffler.grpc.FriendStatus;
import guru.qa.rangiffler.grpc.FriendshipAction;
import guru.qa.rangiffler.grpc.FriendshipActionRequest;
import guru.qa.rangiffler.grpc.GetCurrentUserRequest;
import guru.qa.rangiffler.grpc.PageRequest;
import guru.qa.rangiffler.grpc.SearchUsersRequest;
import guru.qa.rangiffler.grpc.UserConnectionsRequest;
import guru.qa.rangiffler.grpc.UserResponse;
import guru.qa.rangiffler.grpc.UsersPage;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.model.UserModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserdataGrpcTest extends BaseGrpcTest {

    private static final String SEARCH_FIRSTNAME = "GrpcSearchTarget1",
            FRIEND_FIRSTNAME = "GrpcFriend",
            INCOME_FIRSTNAME = "GrpcIncome",
            OUTCOME_FIRSTNAME = "GrpcOutcome";

    @User(
            firstname = "Grpc",
            surname = "User",
            countryCode = "au"
    )
    @Test
    @DisplayName("gRPC: GetCurrentUser возвращает текущего пользователя")
    void currentUserShouldBeReturned(UserModel user) {
        UserResponse response = userdataBlockingStub.getCurrentUser(
                GetCurrentUserRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .build()
        );

        assertNotNull(response);
        assertEquals(user.getUsername(), response.getUser().getUsername());
        assertEquals("Grpc", response.getUser().getFirstname());
        assertEquals("User", response.getUser().getSurname());
        assertEquals("au", response.getUser().getCountryCode());
    }

    @User(
            partners = {
                    @Partner(firstname = SEARCH_FIRSTNAME, status = FriendshipStatus.NOT_FRIEND)
            }
    )
    @Test
    @DisplayName("gRPC: SearchUsers ищет пользователя по searchQuery")
    void searchUsersShouldFindTargetUser(UserModel user) {
        UsersPage response = userdataBlockingStub.searchUsers(
                SearchUsersRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setPage(
                                PageRequest.newBuilder()
                                        .setPage(0)
                                        .setSize(10)
                                        .setSearchQuery(SEARCH_FIRSTNAME)
                                        .build()
                        )
                        .build()
        );

        assertTrue(
                response.getUsersList().stream().anyMatch(foundUser ->
                        SEARCH_FIRSTNAME.equals(foundUser.getFirstname())
                                && FriendStatus.NOT_FRIEND.equals(foundUser.getFriendStatus())
                ),
                "User with expected firstname and NOT_FRIEND status was not found"
        );
    }

    @User(
            partners = {
                    @Partner(firstname = FRIEND_FIRSTNAME, status = FriendshipStatus.FRIEND),
                    @Partner(firstname = INCOME_FIRSTNAME, status = FriendshipStatus.INVITATION_RECEIVED),
                    @Partner(firstname = OUTCOME_FIRSTNAME, status = FriendshipStatus.INVITATION_SENT)
            }
    )
    @Test
    @DisplayName("gRPC: GetUserConnections корректно делит users по типам")
    void userConnectionsShouldBeSeparatedByType(UserModel user) {
        PageRequest page = PageRequest.newBuilder()
                .setPage(0)
                .setSize(10)
                .build();

        UsersPage friends = userdataBlockingStub.getUserConnections(
                UserConnectionsRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setTargetUserId(user.getId().toString())
                        .setType(ConnectionType.FRIENDS)
                        .setPage(page)
                        .build()
        );

        UsersPage income = userdataBlockingStub.getUserConnections(
                UserConnectionsRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setTargetUserId(user.getId().toString())
                        .setType(ConnectionType.INCOME)
                        .setPage(page)
                        .build()
        );

        UsersPage outcome = userdataBlockingStub.getUserConnections(
                UserConnectionsRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setTargetUserId(user.getId().toString())
                        .setType(ConnectionType.OUTCOME)
                        .setPage(page)
                        .build()
        );

        assertEquals(1, friends.getUsersCount());
        assertEquals(FRIEND_FIRSTNAME, friends.getUsers(0).getFirstname());

        assertEquals(1, income.getUsersCount());
        assertEquals(INCOME_FIRSTNAME, income.getUsers(0).getFirstname());

        assertEquals(1, outcome.getUsersCount());
        assertEquals(OUTCOME_FIRSTNAME, outcome.getUsers(0).getFirstname());
    }

    @User(
            partners = {
                    @Partner(status = FriendshipStatus.FRIEND)
            }
    )
    @Test
    @DisplayName("gRPC: FriendshipAction DELETE удаляет друга")
    void friendshipDeleteShouldRemoveFriend(UserModel user) {
        UsersPage friends = userdataBlockingStub.getUserConnections(
                UserConnectionsRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setTargetUserId(user.getId().toString())
                        .setType(ConnectionType.FRIENDS)
                        .setPage(PageRequest.newBuilder().setPage(0).setSize(10).build())
                        .build()
        );

        assertEquals(1, friends.getUsersCount());
        String targetUserId = friends.getUsers(0).getId();

        UserResponse mutationResponse = userdataBlockingStub.friendshipAction(
                FriendshipActionRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setUserId(targetUserId)
                        .setAction(FriendshipAction.DELETE)
                        .build()
        );

        assertNotNull(mutationResponse);
        assertEquals(FriendStatus.NOT_FRIEND, mutationResponse.getUser().getFriendStatus());
    }
}