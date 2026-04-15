package guru.qa.rangiffler.service;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.controller.CountryGql;
import guru.qa.rangiffler.grpc.CountryPageResponse;
import guru.qa.rangiffler.grpc.CountryRequest;
import guru.qa.rangiffler.grpc.CountryResponse;
import guru.qa.rangiffler.grpc.RangifflerGeoServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CountryService {

    @GrpcClient("geoClient")
    private RangifflerGeoServiceGrpc.RangifflerGeoServiceBlockingStub geoStub;

    private final Map<String, CountryGql> cache = new ConcurrentHashMap<>();

    public List<CountryGql> countries() {
        CountryPageResponse response = geoStub.getCountries(Empty.getDefaultInstance());
        List<CountryGql> countries = response.getCountriesList().stream()
                .map(this::fromGrpc)
                .toList();
        countries.forEach(country -> cache.put(normalizeCode(country.code()), country));
        return countries;
    }

    public CountryGql countryByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String normalizedCode = normalizeCode(code);
        return cache.computeIfAbsent(normalizedCode,
                key -> fromGrpc(geoStub.getCountry(CountryRequest.newBuilder().setCode(key).build())));
    }

    private CountryGql fromGrpc(CountryResponse country) {
        return new CountryGql(
                emptyToBlank(country.getFlag()),
                country.getCode(),
                country.getName()
        );
    }

    private String normalizeCode(String code) {
        return code.toLowerCase(Locale.ROOT);
    }

    private String emptyToBlank(String value) {
        return value == null ? "" : value;
    }
}
