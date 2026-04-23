package guru.qa.rangiffler.service;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.controller.CountryGql;
import guru.qa.rangiffler.grpc.CountryPageResponse;
import guru.qa.rangiffler.grpc.CountryRequest;
import guru.qa.rangiffler.grpc.CountryResponse;
import guru.qa.rangiffler.grpc.RangifflerGeoServiceGrpc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CountryServiceTest {

    private static final String COUNTRY_CODE = "gb";
    private static final String UPPERCASE_COUNTRY_CODE = "GB";
    private static final String COUNTRY_NAME = "United Kingdom";
    private static final String COUNTRY_FLAG = "flag-data";
    private static final String BLANK_VALUE = " ";

    private RangifflerGeoServiceGrpc.RangifflerGeoServiceBlockingStub geoStub;
    private CountryService countryService;

    @BeforeEach
    void setUp() {
        geoStub = mock(RangifflerGeoServiceGrpc.RangifflerGeoServiceBlockingStub.class);
        countryService = new CountryService();
        ReflectionTestUtils.setField(countryService, "geoStub", geoStub);
    }

    @Test
    void countriesShouldReturnMappedCountriesAndFillCache() {
        CountryResponse country = countryResponse(COUNTRY_CODE, COUNTRY_NAME, COUNTRY_FLAG);
        when(geoStub.getCountries(Empty.getDefaultInstance()))
                .thenReturn(CountryPageResponse.newBuilder().addCountries(country).build());

        List<CountryGql> result = countryService.countries();

        assertEquals(1, result.size());
        assertEquals(COUNTRY_CODE, result.get(0).code());
        assertEquals(COUNTRY_NAME, result.get(0).name());
        assertEquals(COUNTRY_FLAG, result.get(0).flag());

        CountryGql cached = countryService.countryByCode(UPPERCASE_COUNTRY_CODE);
        assertEquals(COUNTRY_CODE, cached.code());
        verify(geoStub, times(1)).getCountries(Empty.getDefaultInstance());
        verify(geoStub, never()).getCountry(any(CountryRequest.class));
    }

    @Test
    void countryByCodeShouldReturnNullForBlankCode() {
        CountryGql result = countryService.countryByCode(BLANK_VALUE);

        assertNull(result);
        verifyNoInteractions(geoStub);
    }

    @Test
    void countryByCodeShouldUseNormalizedCodeAndCacheResult() {
        CountryResponse country = countryResponse(COUNTRY_CODE, COUNTRY_NAME, COUNTRY_FLAG);
        when(geoStub.getCountry(any(CountryRequest.class))).thenReturn(country);

        CountryGql first = countryService.countryByCode(UPPERCASE_COUNTRY_CODE);
        CountryGql second = countryService.countryByCode(COUNTRY_CODE);

        assertEquals(COUNTRY_CODE, first.code());
        assertSame(first, second);
        verify(geoStub, times(1)).getCountry(CountryRequest.newBuilder().setCode(COUNTRY_CODE).build());
    }

    private CountryResponse countryResponse(String code, String name, String flag) {
        return CountryResponse.newBuilder()
                .setId("1")
                .setCode(code)
                .setName(name)
                .setFlag(flag)
                .build();
    }
}
