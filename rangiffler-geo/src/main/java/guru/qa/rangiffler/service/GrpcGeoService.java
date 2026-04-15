package guru.qa.rangiffler.service;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.data.CountryEntity;
import guru.qa.rangiffler.data.repository.CountryRepository;
import guru.qa.rangiffler.grpc.CountryPageResponse;
import guru.qa.rangiffler.grpc.CountryRequest;
import guru.qa.rangiffler.grpc.CountryResponse;
import guru.qa.rangiffler.grpc.RangifflerGeoServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;


@GrpcService
public class GrpcGeoService extends RangifflerGeoServiceGrpc.RangifflerGeoServiceImplBase {

    private static final Logger LOG = LoggerFactory.getLogger(GrpcGeoService.class);

    private final CountryRepository countryRepository;

    private static final String PNG_DATA_URL_PREFIX = "data:image/png;base64,";

    @Autowired
    public GrpcGeoService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void getCountries(Empty request, StreamObserver<CountryPageResponse> responseObserver) {
        CountryPageResponse response = CountryPageResponse.newBuilder()
                .addAllCountries(countryRepository.findAll().stream()
                        .map(this::countryFromEntity)
                        .toList())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    @Transactional(readOnly = true)
    public void getCountry(CountryRequest request, StreamObserver<CountryResponse> responseObserver) {
        CountryResponse response = countryRepository.findByCode(request.getCode())
                .map(this::countryFromEntity)
                .orElseThrow(() -> Status.NOT_FOUND
                        .withDescription("Country not found by code: " + request.getCode())
                        .asRuntimeException());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private CountryResponse countryFromEntity(CountryEntity countryEntity) {
        String flag = countryEntity.getFlag() == null || countryEntity.getFlag().length == 0 ? "" : PNG_DATA_URL_PREFIX + Base64.getEncoder().encodeToString(countryEntity.getFlag());

        return CountryResponse.newBuilder()
                .setId(countryEntity.getId() == null ? "" : countryEntity.getId().toString())
                .setCode(countryEntity.getCode())
                .setName(countryEntity.getName())
                .setFlag(flag)
                .build();
    }
}
