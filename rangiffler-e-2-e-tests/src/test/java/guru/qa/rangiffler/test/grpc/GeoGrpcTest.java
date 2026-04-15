package guru.qa.rangiffler.test.grpc;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.grpc.CountryRequest;
import guru.qa.rangiffler.grpc.CountryResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GeoGrpcTest extends BaseGrpcTest {

    @Test
    @DisplayName("gRPC: список стран возвращается корректно")
    void countriesShouldBeReturned() {
        var response = geoBlockingStub.getCountries(Empty.getDefaultInstance());

        assertNotNull(response);
        assertFalse(response.getCountriesList().isEmpty());
        assertTrue(
                response.getCountriesList().stream()
                        .anyMatch(country ->
                                "gb".equalsIgnoreCase(country.getCode()) &&
                                        "United Kingdom".equals(country.getName())
                        )
        );
    }

    @Test
    @DisplayName("gRPC: страна по коду возвращается корректно")
    void countryShouldBeReturnedByCode() {
        CountryResponse response = geoBlockingStub.getCountry(
                CountryRequest.newBuilder()
                        .setCode("gb")
                        .build()
        );

        assertNotNull(response);
        assertEquals("gb", response.getCode());
        assertEquals("United Kingdom", response.getName());
        assertFalse(response.getFlag().isBlank());
    }
}