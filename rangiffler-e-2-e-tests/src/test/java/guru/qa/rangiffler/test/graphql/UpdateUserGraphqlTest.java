package guru.qa.rangiffler.test.graphql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.UpdateUserMutation;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.utils.ImageUtils;
import guru.qa.type.CountryInput;
import guru.qa.type.UserInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UpdateUserGraphqlTest extends BaseGraphqlTest {

    @User
    @ApiLogin
    @Test
    @DisplayName("GraphQL: mutation user обновляет профиль")
    void userMutationShouldUpdateProfile(@Token String bearerToken) {
        UserInput input = UserInput.builder()
                .firstname("UpdatedName")
                .surname("UpdatedSurname")
                .avatar(ImageUtils.maybeClasspathToDataUrl("img/PFK_CSKA_Logo.png"))
                .location(
                        CountryInput.builder()
                                .code("gb")
                                .build()
                )
                .build();

        ApolloResponse<UpdateUserMutation.Data> response = Rx2Apollo.single(
                apolloClient.mutation(
                                UpdateUserMutation.builder()
                                        .input(input)
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.user);
        assertEquals("UpdatedName", response.data.user.firstname);
        assertEquals("UpdatedSurname", response.data.user.surname);
        assertNotNull(response.data.user.avatar);
        assertNotNull(response.data.user.location);
        assertEquals("gb", response.data.user.location.code);
        assertEquals("United Kingdom", response.data.user.location.name);
    }
}