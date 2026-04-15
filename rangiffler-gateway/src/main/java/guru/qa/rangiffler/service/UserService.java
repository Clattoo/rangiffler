package guru.qa.rangiffler.service;

import guru.qa.rangiffler.controller.*;
import guru.qa.rangiffler.grpc.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final int FRIENDS_BATCH_SIZE = 100;

    @GrpcClient("userdataClient")
    private RangifflerUserdataServiceGrpc.RangifflerUserdataServiceBlockingStub userdataStub;

    private final CountryService countryService;

    public UserService(CountryService countryService) {
        this.countryService = countryService;
    }

    public UserGql currentUser(String currentUsername) {
        UserResponse response = userdataStub.getCurrentUser(GetCurrentUserRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .build());
        return fromGrpc(response.getUser());
    }

    public Slice<UserGql> users(String currentUsername, int page, int size, String searchQuery) {
        SearchUsersRequest request = SearchUsersRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setPage(pageRequest(page, size, searchQuery))
                .build();
        return toSlice(userdataStub.searchUsers(request), page, size);
    }

    public Slice<UserGql> friends(String currentUsername, UUID targetUserId, int page, int size, String searchQuery) {
        return connections(currentUsername, targetUserId, ConnectionType.FRIENDS, page, size, searchQuery);
    }

    public Slice<UserGql> incomeInvitations(String currentUsername, UUID targetUserId, int page, int size, String searchQuery) {
        return connections(currentUsername, targetUserId, ConnectionType.INCOME, page, size, searchQuery);
    }

    public Slice<UserGql> outcomeInvitations(String currentUsername, UUID targetUserId, int page, int size, String searchQuery) {
        return connections(currentUsername, targetUserId, ConnectionType.OUTCOME, page, size, searchQuery);
    }

    public UserGql updateUser(String currentUsername, UserInput input) {
        UpdateUserRequest request = UpdateUserRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setFirstname(emptyToBlank(input.firstname()))
                .setSurname(emptyToBlank(input.surname()))
                .setAvatar(emptyToBlank(input.avatar()))
                .setCountryCode(input.location() == null ? "" : emptyToBlank(input.location().code()))
                .build();
        return fromGrpc(userdataStub.updateUser(request).getUser());
    }

    public UserGql friendshipAction(String currentUsername, UUID userId, FriendshipActionGql action) {
        FriendshipActionRequest request = FriendshipActionRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setUserId(userId.toString())
                .setAction(toGrpc(action))
                .build();
        return fromGrpc(userdataStub.friendshipAction(request).getUser());
    }

    public List<String> friendUsernames(String currentUsername) {
        UserGql currentUser = currentUser(currentUsername);
        List<String> usernames = new ArrayList<>();
        int page = 0;
        Slice<UserGql> slice;
        do {
            slice = friends(currentUsername, currentUser.id(), page, FRIENDS_BATCH_SIZE, null);
            slice.getContent().stream()
                    .map(UserGql::username)
                    .filter(username -> username != null && !username.isBlank())
                    .forEach(usernames::add);
            page++;
        } while (slice.hasNext());
        return usernames.stream().distinct().toList();
    }

    private Slice<UserGql> connections(String currentUsername,
                                       UUID targetUserId,
                                       ConnectionType type,
                                       int page,
                                       int size,
                                       String searchQuery) {
        UserConnectionsRequest request = UserConnectionsRequest.newBuilder()
                .setCurrentUsername(currentUsername)
                .setTargetUserId(targetUserId == null ? "" : targetUserId.toString())
                .setType(type)
                .setPage(pageRequest(page, size, searchQuery))
                .build();
        return toSlice(userdataStub.getUserConnections(request), page, size);
    }

    private PageRequest pageRequest(int page, int size, String searchQuery) {
        return PageRequest.newBuilder()
                .setPage(page)
                .setSize(size)
                .setSearchQuery(searchQuery == null ? "" : searchQuery)
                .build();
    }

    private Slice<UserGql> toSlice(UsersPage response, int page, int size) {
        List<UserGql> users = response.getUsersList().stream()
                .map(this::fromGrpc)
                .toList();
        return new SliceImpl<>(users, org.springframework.data.domain.PageRequest.of(page, size), response.getHasNext());
    }

    private UserGql fromGrpc(User user) {
        String countryCode = (user.getCountryCode() == null || user.getCountryCode().isBlank())
                ? "ru"
                : user.getCountryCode();

        CountryGql location = countryService.countryByCode(countryCode);

        return new UserGql(
                UUID.fromString(user.getId()),
                user.getUsername(),
                blankToNull(user.getFirstname()),
                blankToNull(user.getSurname()),
                blankToNull(user.getAvatar()),
                fromGrpc(user.getFriendStatus()),
                location
        );
    }

    private FriendStatusGql fromGrpc(FriendStatus status) {
        return switch (status) {
            case NOT_FRIEND, UNRECOGNIZED -> null;
            case INVITATION_SENT -> FriendStatusGql.INVITATION_SENT;
            case INVITATION_RECEIVED -> FriendStatusGql.INVITATION_RECEIVED;
            case FRIEND -> FriendStatusGql.FRIEND;
        };
    }

    private FriendshipAction toGrpc(FriendshipActionGql action) {
        return switch (action) {
            case ADD -> FriendshipAction.ADD;
            case ACCEPT -> FriendshipAction.ACCEPT;
            case REJECT -> FriendshipAction.REJECT;
            case DELETE -> FriendshipAction.DELETE;
        };
    }

    private String emptyToBlank(String value) {
        return value == null ? "" : value;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
