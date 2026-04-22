package guru.qa.rangiffler.service;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.data.CountryEntity;
import guru.qa.rangiffler.data.repository.CountryRepository;
import guru.qa.rangiffler.grpc.CountryPageResponse;
import guru.qa.rangiffler.grpc.CountryRequest;
import guru.qa.rangiffler.grpc.CountryResponse;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GrpcGeoServiceTest {

    private static final UUID COUNTRY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String COUNTRY_CODE = "gb";
    private static final String COUNTRY_NAME = "United Kingdom";
    private static final String COUNTRY_FLAG = "flag-bytes";
    private static final String PNG_DATA_URL_PREFIX = "data:image/png;base64,";

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private StreamObserver<CountryPageResponse> countriesObserver;

    @Mock
    private StreamObserver<CountryResponse> countryObserver;

    @Test
    void getCountriesShouldReturnMappedCountries() {
        GrpcGeoService grpcGeoService = new GrpcGeoService(countryRepository);
        CountryEntity country = countryEntity();

        when(countryRepository.findAll()).thenReturn(List.of(country));

        grpcGeoService.getCountries(Empty.getDefaultInstance(), countriesObserver);

        ArgumentCaptor<CountryPageResponse> captor = ArgumentCaptor.forClass(CountryPageResponse.class);
        verify(countriesObserver).onNext(captor.capture());
        verify(countriesObserver).onCompleted();

        CountryPageResponse response = captor.getValue();
        assertEquals(1, response.getCountriesCount());
        assertEquals(COUNTRY_ID.toString(), response.getCountries(0).getId());
        assertEquals(COUNTRY_CODE, response.getCountries(0).getCode());
        assertEquals(COUNTRY_NAME, response.getCountries(0).getName());
        assertEquals(
                PNG_DATA_URL_PREFIX + Base64.getEncoder().encodeToString(COUNTRY_FLAG.getBytes(StandardCharsets.UTF_8)),
                response.getCountries(0).getFlag()
        );
    }

    @Test
    void getCountryShouldReturnMappedCountryByCode() {
        GrpcGeoService grpcGeoService = new GrpcGeoService(countryRepository);
        CountryEntity country = countryEntity();

        when(countryRepository.findByCode(COUNTRY_CODE)).thenReturn(Optional.of(country));

        grpcGeoService.getCountry(
                CountryRequest.newBuilder().setCode(COUNTRY_CODE).build(),
                countryObserver
        );

        ArgumentCaptor<CountryResponse> captor = ArgumentCaptor.forClass(CountryResponse.class);
        verify(countryObserver).onNext(captor.capture());
        verify(countryObserver).onCompleted();

        CountryResponse response = captor.getValue();
        assertEquals(COUNTRY_ID.toString(), response.getId());
        assertEquals(COUNTRY_CODE, response.getCode());
        assertEquals(COUNTRY_NAME, response.getName());
    }

    @Test
    void getCountryShouldThrowWhenCountryNotFound() {
        GrpcGeoService grpcGeoService = new GrpcGeoService(countryRepository);

        when(countryRepository.findByCode(COUNTRY_CODE)).thenReturn(Optional.empty());

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> grpcGeoService.getCountry(
                        CountryRequest.newBuilder().setCode(COUNTRY_CODE).build(),
                        countryObserver
                )
        );

        assertTrue(exception.getStatus().getDescription().contains("Country not found by code: " + COUNTRY_CODE));
        verify(countryObserver, never()).onNext(any(CountryResponse.class));
    }

    private CountryEntity countryEntity() {
        CountryEntity country = new CountryEntity();
        country.setId(COUNTRY_ID);
        country.setCode(COUNTRY_CODE);
        country.setName(COUNTRY_NAME);
        country.setFlag(COUNTRY_FLAG.getBytes(StandardCharsets.UTF_8));
        return country;
    }
}
