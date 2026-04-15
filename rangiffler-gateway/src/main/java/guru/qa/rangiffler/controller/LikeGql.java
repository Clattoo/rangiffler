package guru.qa.rangiffler.controller;

import java.util.Date;
import java.util.UUID;

public record LikeGql(
        UUID user,
        String username,
        Date creationDate
) {
}
