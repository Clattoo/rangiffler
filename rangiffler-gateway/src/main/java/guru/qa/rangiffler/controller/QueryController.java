package guru.qa.rangiffler.controller;

import guru.qa.rangiffler.service.CountryService;
import guru.qa.rangiffler.service.UserService;
import org.springframework.data.domain.Slice;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class QueryController {

    private final CountryService countryService;
    private final UserService userService;

    public QueryController(CountryService countryService, UserService userService) {
        this.countryService = countryService;
        this.userService = userService;
    }

    @QueryMapping
    public List<CountryGql> countries() {
        return countryService.countries();
    }

    @QueryMapping
    public UserGql user(@AuthenticationPrincipal Jwt principal) {
        return userService.currentUser(principal.getClaimAsString("sub"));
    }

    @QueryMapping
    public Slice<UserGql> users(@AuthenticationPrincipal Jwt principal,
                                @Argument Integer page,
                                @Argument Integer size,
                                @Argument String searchQuery) {
        return userService.users(principal.getClaimAsString("sub"), page(page), size(size), searchQuery);
    }

    @QueryMapping
    public FeedGql feed(@AuthenticationPrincipal Jwt principal, @Argument boolean withFriends) {
        return new FeedGql(principal.getClaimAsString("sub"), withFriends);
    }

    private int page(Integer value) {
        return value == null ? 0 : value;
    }

    private int size(Integer value) {
        return value == null ? 10 : value;
    }
}
