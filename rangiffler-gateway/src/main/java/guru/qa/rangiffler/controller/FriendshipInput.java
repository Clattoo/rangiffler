package guru.qa.rangiffler.controller;

import java.util.UUID;

public record FriendshipInput(
        UUID user,
        FriendshipActionGql action
) {
}
