package guru.qa.rangiffler.test.graphql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.FriendshipMutation;
import guru.qa.UsersQuery;
import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.type.FriendshipAction;
import guru.qa.type.FriendshipInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class FriendshipGraphqlTest extends BaseGraphqlTest {

    private static final String ADD_FIRSTNAME = "GqlAdd";
    private static final String ACCEPT_FIRSTNAME = "GqlAccept";
    private static final String REJECT_FIRSTNAME = "GqlReject";
    private static final String DELETE_FIRSTNAME = "GqlDelete";

    @User(
            partners = {
                    @Partner(firstname = ADD_FIRSTNAME, status = FriendshipStatus.NOT_FRIEND)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: friendship ADD отправляет заявку")
    void friendshipAddShouldSendInvitation(@Token String bearerToken) {
        String targetUserId = findUserIdBySearchQueryAndStatus(
                ADD_FIRSTNAME,
                null,
                bearerToken
        );

        ApolloResponse<FriendshipMutation.Data> response = Rx2Apollo.single(
                apolloClient.mutation(
                                FriendshipMutation.builder()
                                        .input(
                                                FriendshipInput.builder()
                                                        .user(targetUserId)
                                                        .action(FriendshipAction.ADD)
                                                        .build()
                                        )
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.friendship);
        assertEquals(ADD_FIRSTNAME, response.data.friendship.firstname);
        assertEquals(guru.qa.type.FriendStatus.INVITATION_SENT, response.data.friendship.friendStatus);
    }

    @User(
            partners = {
                    @Partner(firstname = ACCEPT_FIRSTNAME, status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: friendship ACCEPT принимает заявку")
    void friendshipAcceptShouldAcceptInvitation(@Token String bearerToken) {
        String targetUserId = findUserIdBySearchQueryAndStatus(
                ACCEPT_FIRSTNAME,
                guru.qa.type.FriendStatus.INVITATION_RECEIVED,
                bearerToken
        );

        ApolloResponse<FriendshipMutation.Data> response = Rx2Apollo.single(
                apolloClient.mutation(
                                FriendshipMutation.builder()
                                        .input(
                                                FriendshipInput.builder()
                                                        .user(targetUserId)
                                                        .action(FriendshipAction.ACCEPT)
                                                        .build()
                                        )
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.friendship);
        assertEquals(ACCEPT_FIRSTNAME, response.data.friendship.firstname);
        assertEquals(guru.qa.type.FriendStatus.FRIEND, response.data.friendship.friendStatus);
    }

    @User(
            partners = {
                    @Partner(firstname = REJECT_FIRSTNAME, status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: friendship REJECT отклоняет заявку")
    void friendshipRejectShouldRejectInvitation(@Token String bearerToken) {
        String targetUserId = findUserIdBySearchQueryAndStatus(
                REJECT_FIRSTNAME,
                guru.qa.type.FriendStatus.INVITATION_RECEIVED,
                bearerToken
        );

        ApolloResponse<FriendshipMutation.Data> response = Rx2Apollo.single(
                apolloClient.mutation(
                                FriendshipMutation.builder()
                                        .input(
                                                FriendshipInput.builder()
                                                        .user(targetUserId)
                                                        .action(FriendshipAction.REJECT)
                                                        .build()
                                        )
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.friendship);
        assertEquals(REJECT_FIRSTNAME, response.data.friendship.firstname);

        UsersQuery.Edge updatedUser = findUserEdgeBySearchQueryAndId(REJECT_FIRSTNAME, targetUserId, bearerToken);
        assertNull(updatedUser.node.friendStatus);
    }

    @User(
            partners = {
                    @Partner(firstname = DELETE_FIRSTNAME, status = FriendshipStatus.FRIEND)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: friendship DELETE удаляет друга")
    void friendshipDeleteShouldRemoveFriend(@Token String bearerToken) {
        String targetUserId = findUserIdBySearchQueryAndStatus(
                DELETE_FIRSTNAME,
                guru.qa.type.FriendStatus.FRIEND,
                bearerToken
        );

        ApolloResponse<FriendshipMutation.Data> response = Rx2Apollo.single(
                apolloClient.mutation(
                                FriendshipMutation.builder()
                                        .input(
                                                FriendshipInput.builder()
                                                        .user(targetUserId)
                                                        .action(FriendshipAction.DELETE)
                                                        .build()
                                        )
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.friendship);
        assertEquals(DELETE_FIRSTNAME, response.data.friendship.firstname);

        UsersQuery.Edge updatedUser = findUserEdgeBySearchQueryAndId(DELETE_FIRSTNAME, targetUserId, bearerToken);
        assertNull(updatedUser.node.friendStatus);
    }

    private String findUserIdBySearchQueryAndStatus(
            String searchQuery,
            guru.qa.type.FriendStatus expectedStatus,
            String bearerToken
    ) {
        return findUserEdgeBySearchQueryAndStatus(searchQuery, expectedStatus, bearerToken).node.id;
    }

    private UsersQuery.Edge findUserEdgeBySearchQueryAndStatus(
            String searchQuery,
            guru.qa.type.FriendStatus expectedStatus,
            String bearerToken
    ) {
        ApolloResponse<UsersQuery.Data> response = queryUsers(searchQuery, bearerToken);

        return response.data.users.edges.stream()
                .filter(edge -> searchQuery.equals(edge.node.firstname))
                .filter(edge -> Objects.equals(expectedStatus, edge.node.friendStatus))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "User was not found by firstname=" + searchQuery + ", expectedStatus=" + expectedStatus
                ));
    }

    private UsersQuery.Edge findUserEdgeBySearchQueryAndId(
            String searchQuery,
            String userId,
            String bearerToken
    ) {
        ApolloResponse<UsersQuery.Data> response = queryUsers(searchQuery, bearerToken);

        return response.data.users.edges.stream()
                .filter(edge -> searchQuery.equals(edge.node.firstname))
                .filter(edge -> userId.equals(edge.node.id))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "User was not found by firstname=" + searchQuery + ", id=" + userId
                ));
    }

    private ApolloResponse<UsersQuery.Data> queryUsers(String searchQuery, String bearerToken) {
        ApolloResponse<UsersQuery.Data> response = Rx2Apollo.single(
                apolloClient.query(
                                UsersQuery.builder()
                                        .page(0)
                                        .size(100)
                                        .searchQuery(searchQuery)
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.users);
        return response;
    }
}