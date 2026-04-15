package guru.qa.rangiffler.test.grpc;

import guru.qa.rangiffler.grpc.DeletePhotoRequest;
import guru.qa.rangiffler.grpc.LikePhotoRequest;
import guru.qa.rangiffler.grpc.PhotoMutationResponse;
import guru.qa.rangiffler.grpc.PhotosPage;
import guru.qa.rangiffler.grpc.SavePhotoRequest;
import guru.qa.rangiffler.jupiter.annotation.Photo;
import guru.qa.rangiffler.jupiter.annotation.User;
import guru.qa.rangiffler.model.UserModel;
import guru.qa.rangiffler.utils.ImageUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PhotoGrpcTest extends BaseGrpcTest {

    private static final String OWN_PHOTO_DESCRIPTION = "own grpc photo";
    private static final String DELETE_TARGET_DESCRIPTION = "delete target grpc photo";
    private static final String CREATED_PHOTO_DESCRIPTION = "grpc created photo";

    @User(
            photos = {
                    @Photo(description = OWN_PHOTO_DESCRIPTION)
            }
    )
    @Test
    @DisplayName("gRPC: GetFeedPhotos возвращает фото текущего пользователя")
    void ownFeedShouldContainOwnPhotos(UserModel user) {
        PhotosPage response = getOwnFeed(user);

        assertEquals(1, response.getPhotosCount());

        boolean hasOwnerPhoto = response.getPhotosList().stream()
                .anyMatch(photo ->
                        photo.getIsOwner()
                                && OWN_PHOTO_DESCRIPTION.equals(photo.getDescription())
                                && user.getUsername().equals(photo.getOwnerUsername())
                );

        assertTrue(hasOwnerPhoto);
    }

    @User
    @Test
    @DisplayName("gRPC: SavePhoto создает новое фото")
    void savePhotoShouldCreatePhoto(UserModel user) {
        PhotoMutationResponse response = photoBlockingStub.savePhoto(
                SavePhotoRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setCurrentUserId(user.getId().toString())
                        .setSrc(ImageUtils.maybeClasspathToDataUrl("img/PFK_CSKA_Logo.png"))
                        .setCountryCode("gb")
                        .setDescription(CREATED_PHOTO_DESCRIPTION)
                        .build()
        );

        assertTrue(response.getSuccess());
        assertNotNull(response.getPhoto());
        assertEquals(CREATED_PHOTO_DESCRIPTION, response.getPhoto().getDescription());
        assertEquals("gb", response.getPhoto().getCountryCode());
        assertTrue(response.getPhoto().getIsOwner());
    }

    @User(
            photos = {
                    @Photo(description = OWN_PHOTO_DESCRIPTION)
            }
    )
    @Test
    @DisplayName("gRPC: LikePhoto увеличивает количество лайков")
    void likePhotoShouldIncreaseLikes(UserModel user) {
        PhotosPage feed = getOwnFeed(user);

        var targetPhoto = feed.getPhotosList().stream()
                .filter(photo -> OWN_PHOTO_DESCRIPTION.equals(photo.getDescription()))
                .findFirst();

        assertTrue(targetPhoto.isPresent(), "Own photo was not found in feed");

        PhotoMutationResponse response = photoBlockingStub.likePhoto(
                LikePhotoRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setCurrentUserId(user.getId().toString())
                        .setPhotoId(targetPhoto.get().getId())
                        .build()
        );

        assertTrue(response.getSuccess());
        assertNotNull(response.getPhoto());
        assertEquals(1, response.getPhoto().getLikes().getTotal());
    }

    @User(
            photos = {
                    @Photo(description = DELETE_TARGET_DESCRIPTION)
            }
    )
    @Test
    @DisplayName("gRPC: DeletePhoto удаляет фото")
    void deletePhotoShouldDeletePhoto(UserModel user) throws InterruptedException {
        PhotosPage feed = getOwnFeed(user);

        assertEquals(1, feed.getPhotosCount());
        String photoId = feed.getPhotos(0).getId();

        PhotoMutationResponse response = photoBlockingStub.deletePhoto(
                DeletePhotoRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setCurrentUserId(user.getId().toString())
                        .setPhotoId(photoId)
                        .build()
        );

        assertTrue(response.getSuccess());

        boolean deleted = false;
        for (int i = 0; i < 5; i++) {
            PhotosPage feedAfterDelete = getOwnFeed(user);
            boolean stillExists = feedAfterDelete.getPhotosList().stream()
                    .anyMatch(photo -> photo.getId().equals(photoId));

            if (!stillExists) {
                deleted = true;
                break;
            }
            Thread.sleep(500);
        }

        assertTrue(deleted, "Deleted photo is still present in feed");
    }

    private PhotosPage getOwnFeed(UserModel user) {
        return photoBlockingStub.getFeedPhotos(
                guru.qa.rangiffler.grpc.FeedRequest.newBuilder()
                        .setCurrentUsername(user.getUsername())
                        .setWithFriends(false)
                        .setPage(
                                guru.qa.rangiffler.grpc.PhotoPageRequest.newBuilder()
                                        .setPage(0)
                                        .setSize(20)
                                        .build()
                        )
                        .build()
        );
    }
}