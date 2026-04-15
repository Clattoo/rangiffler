package guru.qa.rangiffler.data;

import guru.qa.rangiffler.jupiter.annotation.PhotoLike;

import java.util.UUID;

public record TestPhotoLike(
        UUID id,
        UUID photoId,
        UUID userId,
        String username
) {

    public static TestPhotoLike from(PhotoLike like) {
        return new TestPhotoLike(
                null,
                null,
                null,
                like.username()
        );
    }

    public TestPhotoLike materialize(UUID id, UUID photoId, UUID userId) {
        return new TestPhotoLike(
                id,
                photoId,
                userId,
                username
        );
    }
}