package guru.qa.rangiffler.controller;

import guru.qa.rangiffler.service.UserService;
import org.springframework.data.domain.Slice;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

@Controller
public class UserFieldController {

    private final UserService userService;

    public UserFieldController(UserService userService) {
        this.userService = userService;
    }

    @SchemaMapping(typeName = "User", field = "friends")
    public Slice<UserGql> friends(@AuthenticationPrincipal Jwt principal,
                                  UserGql user,
                                  @Argument Integer page,
                                  @Argument Integer size,
                                  @Argument String searchQuery) {
        return userService.friends(principal.getClaimAsString("sub"), user.id(), page(page), size(size), searchQuery);
    }

    @SchemaMapping(typeName = "User", field = "incomeInvitations")
    public Slice<UserGql> incomeInvitations(@AuthenticationPrincipal Jwt principal,
                                            UserGql user,
                                            @Argument Integer page,
                                            @Argument Integer size,
                                            @Argument String searchQuery) {
        return userService.incomeInvitations(principal.getClaimAsString("sub"), user.id(), page(page), size(size), searchQuery);
    }

    @SchemaMapping(typeName = "User", field = "outcomeInvitations")
    public Slice<UserGql> outcomeInvitations(@AuthenticationPrincipal Jwt principal,
                                             UserGql user,
                                             @Argument Integer page,
                                             @Argument Integer size,
                                             @Argument String searchQuery) {
        return userService.outcomeInvitations(principal.getClaimAsString("sub"), user.id(), page(page), size(size), searchQuery);
    }

    private int page(Integer value) {
        return value == null ? 0 : value;
    }

    private int size(Integer value) {
        return value == null ? 10 : value;
    }
}
