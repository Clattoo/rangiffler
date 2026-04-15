package guru.qa.rangiffler.test.graphql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.UsersQuery;
import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class UsersGraphqlTest extends BaseGraphqlTest {

    private static final String FRIEND_FIRSTNAME = "GqlFriend";
    private static final String INCOME_FIRSTNAME = "GqlIncome";
    private static final String OUTCOME_FIRSTNAME = "GqlOutcome";

    @User(
            partners = {
                    @Partner(firstname = FRIEND_FIRSTNAME, status = FriendshipStatus.FRIEND)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: users возвращает пользователя со статусом FRIEND")
    void usersShouldReturnFriendStatusForFriend(@Token String bearerToken) {
        UsersQuery.Edge edge = findUserByFirstnameAndStatus(
                FRIEND_FIRSTNAME,
                guru.qa.type.FriendStatus.FRIEND,
                bearerToken
        );

        assertNotNull(edge);
        assertEquals(FRIEND_FIRSTNAME, edge.node.firstname);
        assertEquals(guru.qa.type.FriendStatus.FRIEND, edge.node.friendStatus);
    }

    @User(
            partners = {
                    @Partner(firstname = INCOME_FIRSTNAME, status = FriendshipStatus.INVITATION_RECEIVED)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: users возвращает пользователя со статусом INVITATION_RECEIVED")
    void usersShouldReturnFriendStatusForIncomeInvitation(@Token String bearerToken) {
        UsersQuery.Edge edge = findUserByFirstnameAndStatus(
                INCOME_FIRSTNAME,
                guru.qa.type.FriendStatus.INVITATION_RECEIVED,
                bearerToken
        );

        assertNotNull(edge);
        assertEquals(INCOME_FIRSTNAME, edge.node.firstname);
        assertEquals(guru.qa.type.FriendStatus.INVITATION_RECEIVED, edge.node.friendStatus);
    }

    @User(
            partners = {
                    @Partner(firstname = OUTCOME_FIRSTNAME, status = FriendshipStatus.INVITATION_SENT)
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: users возвращает пользователя из outcome scenario")
    void usersShouldReturnUserForOutcomeInvitation(@Token String bearerToken) {
        UsersQuery.Edge edge = findUserByFirstnameAndStatus(
                OUTCOME_FIRSTNAME,
                null,
                bearerToken
        );

        assertNotNull(edge);
        assertEquals(OUTCOME_FIRSTNAME, edge.node.firstname);
        assertNull(edge.node.friendStatus);
    }

    private UsersQuery.Edge findUserByFirstnameAndStatus(
            String firstname,
            guru.qa.type.FriendStatus expectedStatus,
            String bearerToken
    ) {
        ApolloResponse<UsersQuery.Data> response = Rx2Apollo.single(
                apolloClient.query(
                                UsersQuery.builder()
                                        .page(0)
                                        .size(100)
                                        .searchQuery(firstname)
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.users);

        return response.data.users.edges.stream()
                .filter(edge -> firstname.equals(edge.node.firstname))
                .filter(edge -> Objects.equals(expectedStatus, edge.node.friendStatus))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "User was not found by firstname=" + firstname + ", expectedStatus=" + expectedStatus
                ));
    }
}