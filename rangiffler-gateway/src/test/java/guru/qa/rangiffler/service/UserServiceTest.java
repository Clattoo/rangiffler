package guru.qa.rangiffler.service;

import guru.qa.rangiffler.controller.*;
import guru.qa.rangiffler.grpc.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Slice;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private static final UUID CURRENT_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID FRIEND_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID INVITED_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final String CURRENT_USERNAME = "currentUser";
    private static final String FRIEND_USERNAME = "friendUser";
    private static final String SECOND_FRIEND_USERNAME = "secondFriend";
    private static final String FIRSTNAME = "Max";
    private static final String SURNAME = "Shlemin";
    private static final String AVATAR = "avatar-data";
    private static final String COUNTRY_CODE = "gb";
    private static final String DEFAULT_COUNTRY_CODE = "ru";
    private static final String COUNTRY_NAME = "United Kingdom";

    private RangifflerUserdataServiceGrpc.RangifflerUserdataServiceBlockingStub userdataStub;
    private CountryService countryService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userdataStub = mock(RangifflerUserdataServiceGrpc.RangifflerUserdataServiceBlockingStub.class);
        countryService = mock(CountryService.class);
        userService = new UserService(countryService);
        ReflectionTestUtils.setField(userService, "userdataStub", userdataStub);

        when(countryService.countryByCode(COUNTRY_CODE))
                .thenReturn(new CountryGql("flag", COUNTRY_CODE, COUNTRY_NAME));
        when(countryService.countryByCode(DEFAULT_COUNTRY_CODE))
                .thenReturn(new CountryGql("flag", DEFAULT_COUNTRY_CODE, "Russian Federation"));
    }

    @Test
    void currentUserShouldMapGrpcResponseAndUseDefaultCountryCodeWhenBlank() {
        User grpcUser = User.newBuilder()
                .setId(CURRENT_USER_ID.toString())
                .setUsername(CURRENT_USERNAME)
                .setFirstname(FIRSTNAME)
                .setSurname(SURNAME)
                .setAvatar(AVATAR)
                .setCountryCode("")
                .setFriendStatus(FriendStatus.NOT_FRIEND)
                .build();

        when(userdataStub.getCurrentUser(any(GetCurrentUserRequest.class)))
                .thenReturn(UserResponse.newBuilder().setUser(grpcUser).build());

        UserGql result = userService.currentUser(CURRENT_USERNAME);

        assertEquals(CURRENT_USER_ID, result.id());
        assertEquals(CURRENT_USERNAME, result.username());
        assertEquals(FIRSTNAME, result.firstname());
        assertNull(result.friendStatus());
        assertEquals(DEFAULT_COUNTRY_CODE, result.location().code());
    }

    @Test
    void usersShouldMapSliceResponse() {
        UsersPage response = UsersPage.newBuilder()
                .addUsers(grpcUser(FRIEND_ID, FRIEND_USERNAME, COUNTRY_CODE, FriendStatus.FRIEND))
                .setHasNext(true)
                .build();

        when(userdataStub.searchUsers(any(SearchUsersRequest.class))).thenReturn(response);

        Slice<UserGql> result = userService.users(CURRENT_USERNAME, 0, 10, "friend");

        assertEquals(1, result.getNumberOfElements());
        assertTrue(result.hasNext());
        assertEquals(FRIEND_USERNAME, result.getContent().get(0).username());
        assertEquals(FriendStatusGql.FRIEND, result.getContent().get(0).friendStatus());
    }

    @Test
    void updateUserShouldConvertNullValuesToBlankInGrpcRequest() {
        UserInput input = new UserInput(null, SURNAME, null, new CountryInput(COUNTRY_CODE));
        when(userdataStub.updateUser(any(UpdateUserRequest.class)))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(grpcUser(CURRENT_USER_ID, CURRENT_USERNAME, COUNTRY_CODE, FriendStatus.NOT_FRIEND))
                        .build());

        userService.updateUser(CURRENT_USERNAME, input);

        ArgumentCaptor<UpdateUserRequest> captor = ArgumentCaptor.forClass(UpdateUserRequest.class);
        verify(userdataStub).updateUser(captor.capture());

        UpdateUserRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertEquals("", request.getFirstname());
        assertEquals(SURNAME, request.getSurname());
        assertEquals("", request.getAvatar());
        assertEquals(COUNTRY_CODE, request.getCountryCode());
    }

    @Test
    void friendshipActionShouldMapGraphqlActionToGrpcAction() {
        when(userdataStub.friendshipAction(any(FriendshipActionRequest.class)))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(grpcUser(FRIEND_ID, FRIEND_USERNAME, COUNTRY_CODE, FriendStatus.INVITATION_SENT))
                        .build());

        UserGql result = userService.friendshipAction(CURRENT_USERNAME, FRIEND_ID, FriendshipActionGql.ADD);

        ArgumentCaptor<FriendshipActionRequest> captor = ArgumentCaptor.forClass(FriendshipActionRequest.class);
        verify(userdataStub).friendshipAction(captor.capture());

        FriendshipActionRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertEquals(FRIEND_ID.toString(), request.getUserId());
        assertEquals(FriendshipAction.ADD, request.getAction());

        assertEquals(FriendStatusGql.INVITATION_SENT, result.friendStatus());
    }

    @Test
    void friendUsernamesShouldCollectDistinctValuesFromAllPages() {
        when(userdataStub.getCurrentUser(any(GetCurrentUserRequest.class)))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(grpcUser(CURRENT_USER_ID, CURRENT_USERNAME, COUNTRY_CODE, FriendStatus.NOT_FRIEND))
                        .build());

        UsersPage firstPage = UsersPage.newBuilder()
                .addUsers(grpcUser(FRIEND_ID, FRIEND_USERNAME, COUNTRY_CODE, FriendStatus.FRIEND))
                .addUsers(grpcUser(INVITED_ID, SECOND_FRIEND_USERNAME, COUNTRY_CODE, FriendStatus.FRIEND))
                .setHasNext(true)
                .build();

        UsersPage secondPage = UsersPage.newBuilder()
                .addUsers(grpcUser(FRIEND_ID, FRIEND_USERNAME, COUNTRY_CODE, FriendStatus.FRIEND))
                .setHasNext(false)
                .build();

        when(userdataStub.getUserConnections(any(UserConnectionsRequest.class)))
                .thenReturn(firstPage)
                .thenReturn(secondPage);

        List<String> result = userService.friendUsernames(CURRENT_USERNAME);

        assertEquals(List.of(FRIEND_USERNAME, SECOND_FRIEND_USERNAME), result);
    }

    private User grpcUser(UUID id, String username, String countryCode, FriendStatus friendStatus) {
        return User.newBuilder()
                .setId(id.toString())
                .setUsername(username)
                .setFirstname(FIRSTNAME)
                .setSurname(SURNAME)
                .setAvatar(AVATAR)
                .setCountryCode(countryCode)
                .setFriendStatus(friendStatus)
                .build();
    }
}
