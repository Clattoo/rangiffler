package guru.qa.rangiffler.test.graphql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.GetUserQuery;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.model.UserModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GetUserGraphqlTest extends BaseGraphqlTest {

    @User(
            firstname = "Graphql",
            surname = "User",
            countryCode = "au"
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: текущий пользователь возвращается корректно")
    void currentUserShouldBeReturned(UserModel user, @Token String bearerToken) {
        ApolloResponse<GetUserQuery.Data> response = Rx2Apollo.single(
                apolloClient.query(new GetUserQuery())
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.user);

        assertEquals(user.getUsername(), response.data.user.username);
        assertEquals("Graphql", response.data.user.firstname);
        assertEquals("User", response.data.user.surname);
        assertNotNull(response.data.user.location);
        assertEquals("au", response.data.user.location.code);
        assertEquals("Australia", response.data.user.location.name);
    }
}