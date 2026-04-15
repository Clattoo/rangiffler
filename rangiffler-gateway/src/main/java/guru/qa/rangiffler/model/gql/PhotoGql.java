package guru.qa.rangiffler.model.gql;

import java.util.Date;
import java.util.UUID;

public record PhotoGql(
        UUID id,
        String src,
        CountryGql country,
        String description,
        Date creationDate,
        boolean isOwner
) {
}