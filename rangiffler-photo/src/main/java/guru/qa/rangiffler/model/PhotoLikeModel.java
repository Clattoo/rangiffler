package guru.qa.rangiffler.model;

import java.time.Instant;
import java.util.UUID;

public record PhotoLikeModel(
        UUID userId,
        String username,
        Instant createdDate
) {
}
