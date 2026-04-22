package guru.qa.rangiffler.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class DateMapperTest {

    private static final String ISO_DATE = "2026-01-01T10:15:30Z";

    @Test
    void fromIsoShouldReturnNullForNullValue() {
        assertNull(DateMapper.fromIso(null));
    }

    @Test
    void fromIsoShouldReturnNullForBlankValue() {
        assertNull(DateMapper.fromIso(" "));
    }

    @Test
    void fromIsoShouldParseDate() {
        Date result = DateMapper.fromIso(ISO_DATE);

        assertNotNull(result);
        assertEquals(Date.from(Instant.parse(ISO_DATE)), result);
    }
}
