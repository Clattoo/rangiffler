package guru.qa.rangiffler.model.gql;

import java.util.UUID;

public record UserGql(
        UUID id,
        String username,
        String firstname,
        String surname,
        String avatar
) {
}
