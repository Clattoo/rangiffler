package guru.qa.rangiffler.controller;

import java.util.List;

public record LikesGql(
        int total,
        List<LikeGql> likes
) {
}
