package guru.qa.rangiffler.controller;

import guru.qa.rangiffler.service.PhotoService;
import guru.qa.rangiffler.service.UserService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class MutationController {

    private final UserService userService;
    private final PhotoService photoService;

    public MutationController(UserService userService, PhotoService photoService) {
        this.userService = userService;
        this.photoService = photoService;
    }

    @MutationMapping
    public UserGql user(@AuthenticationPrincipal Jwt principal, @Argument UserInput input) {
        return userService.updateUser(principal.getClaimAsString("sub"), input);
    }

    @MutationMapping
    public PhotoGql photo(@AuthenticationPrincipal Jwt principal, @Argument PhotoInput input) {
        String currentUsername = principal.getClaimAsString("sub");
        if (input.like() != null) {
            if (input.id() == null) {
                throw new IllegalArgumentException("Photo id is required for like mutation");
            }
            return photoService.like(currentUsername, input.id());
        }
        return photoService.upsert(currentUsername, input);
    }

    @MutationMapping
    public Boolean deletePhoto(@AuthenticationPrincipal Jwt principal, @Argument UUID id) {
        return photoService.delete(principal.getClaimAsString("sub"), id);
    }

    @MutationMapping
    public UserGql friendship(@AuthenticationPrincipal Jwt principal, @Argument FriendshipInput input) {
        return userService.friendshipAction(principal.getClaimAsString("sub"), input.user(), input.action());
    }
}
