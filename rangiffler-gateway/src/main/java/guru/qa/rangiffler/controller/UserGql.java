package guru.qa.rangiffler.controller;

import java.util.UUID;

public record UserGql(
        UUID id,
        String username,
        String firstname,
        String surname,
        String avatar,
        FriendStatusGql friendStatus,
        CountryGql location
) {
}
