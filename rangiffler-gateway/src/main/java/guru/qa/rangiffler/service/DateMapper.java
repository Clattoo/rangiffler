package guru.qa.rangiffler.service;

import java.time.Instant;
import java.util.Date;

public final class DateMapper {

    private DateMapper() {
    }

    public static Date fromIso(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Date.from(Instant.parse(value));
    }
}
