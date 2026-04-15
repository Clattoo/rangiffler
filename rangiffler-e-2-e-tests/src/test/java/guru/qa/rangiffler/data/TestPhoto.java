package guru.qa.rangiffler.data;

import guru.qa.rangiffler.jupiter.annotation.Photo;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public record TestPhoto(
        UUID id,
        UUID userId,
        String username,
        String countryCode,
        String imageClasspath,
        String description,
        List<TestPhotoLike> likes
) {

    public static TestPhoto from(Photo photo, UUID userId, String username) {
        return new TestPhoto(
                null,
                userId,
                username,
                photo.country().code(),
                photo.imageClasspath(),
                blankToNull(photo.description()),
                Arrays.stream(photo.likes())
                        .map(TestPhotoLike::from)
                        .toList()
        );
    }

    public TestPhoto withId(UUID id) {
        return new TestPhoto(
                id,
                userId,
                username,
                countryCode,
                imageClasspath,
                description,
                likes
        );
    }

    public TestPhoto withLikes(List<TestPhotoLike> likes) {
        return new TestPhoto(
                id,
                userId,
                username,
                countryCode,
                imageClasspath,
                description,
                likes
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}