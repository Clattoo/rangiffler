package guru.qa.rangiffler.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PhotoModel(
        UUID id,
        UUID userId,
        String username,
        String countryCode,
        byte[] src,
        String description,
        Instant createdDate,
        boolean isOwner,
        List<PhotoLikeModel> likes
) {
}
