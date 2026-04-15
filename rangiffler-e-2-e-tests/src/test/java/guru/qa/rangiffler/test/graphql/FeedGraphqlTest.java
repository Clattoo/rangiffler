package guru.qa.rangiffler.test.graphql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.FeedQuery;
import guru.qa.rangiffler.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.jupiter.annotation.Partner;
import guru.qa.rangiffler.jupiter.annotation.Photo;
import guru.qa.rangiffler.jupiter.annotation.Token;
import guru.qa.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedGraphqlTest extends BaseGraphqlTest {

    @User(
            photos = {
                    @Photo(description = "owner gql photo")
            },
            partners = {
                    @Partner(
                            photos = {
                                    @Photo(description = "friend gql photo")
                            }
                    )
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: feed без друзей возвращает только свои фото")
    void ownFeedShouldContainOnlyOwnPhotos(@Token String bearerToken) {
        ApolloResponse<FeedQuery.Data> response = Rx2Apollo.single(
                apolloClient.query(
                                FeedQuery.builder()
                                        .withFriends(false)
                                        .page(0)
                                        .size(20)
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.feed);
        assertFalse(response.data.feed.photos.edges.isEmpty());

        assertEquals(1, response.data.feed.photos.edges.size());
        assertEquals("owner gql photo", response.data.feed.photos.edges.get(0).node.description);
        assertTrue(response.data.feed.photos.edges.get(0).node.isOwner);
        assertFalse(response.data.feed.photos.pageInfo.hasPreviousPage);
    }

    @User(
            photos = {
                    @Photo(description = "owner gql photo")
            },
            partners = {
                    @Partner(
                            photos = {
                                    @Photo(description = "friend gql photo")
                            }
                    )
            }
    )
    @ApiLogin
    @Test
    @DisplayName("GraphQL: feed с друзьями возвращает и свои, и чужие фото")
    void feedWithFriendsShouldContainFriendPhotos(@Token String bearerToken) {
        ApolloResponse<FeedQuery.Data> response = Rx2Apollo.single(
                apolloClient.query(
                                FeedQuery.builder()
                                        .withFriends(true)
                                        .page(0)
                                        .size(20)
                                        .build()
                        )
                        .addHttpHeader("authorization", bearerToken)
        ).blockingGet();

        assertNotNull(response.data);
        assertNotNull(response.data.feed);
        assertEquals(2, response.data.feed.photos.edges.size());

        boolean hasOwnerPhoto = response.data.feed.photos.edges.stream()
                .anyMatch(edge -> edge.node.isOwner && "owner gql photo".equals(edge.node.description));

        boolean hasFriendPhoto = response.data.feed.photos.edges.stream()
                .anyMatch(edge -> !edge.node.isOwner && "friend gql photo".equals(edge.node.description));

        assertTrue(hasOwnerPhoto);
        assertTrue(hasFriendPhoto);
    }
}