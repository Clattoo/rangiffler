package guru.qa.rangiffler.service;

import guru.qa.rangiffler.grpc.*;
import guru.qa.rangiffler.model.PhotoModel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GrpcPhotoServiceTest {

    private static final String USERNAME = "owner";
    private static final String EMPTY_USERNAME = "";
    private static final UUID PHOTO_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID USER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String COUNTRY_CODE = "gb";
    private static final String DESCRIPTION = "grpc description";
    private static final String SRC = "data:image/png;base64,AAA";
    private static final Instant CREATED_DATE = Instant.parse("2026-01-01T10:15:30Z");

    @Mock
    private PhotoService photoService;

    @Mock
    private StreamObserver<PhotosPage> photosPageObserver;

    @Mock
    private StreamObserver<PhotoMutationResponse> mutationObserver;

    @Mock
    private StreamObserver<StatsResponse> statsObserver;

    @Test
    void getFeedPhotosShouldReturnEmptyResponseWhenUsernamesForFeedIsEmpty() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        FeedRequest request = FeedRequest.newBuilder()
                .setCurrentUsername(EMPTY_USERNAME)
                .setWithFriends(false)
                .setPage(PhotoPageRequest.newBuilder().setPage(0).setSize(10).build())
                .build();

        grpcPhotoService.getFeedPhotos(request, photosPageObserver);

        ArgumentCaptor<PhotosPage> captor = ArgumentCaptor.forClass(PhotosPage.class);
        verify(photosPageObserver).onNext(captor.capture());
        verify(photosPageObserver).onCompleted();
        verifyNoInteractions(photoService);

        PhotosPage response = captor.getValue();
        assertEquals(0, response.getPhotosCount());
        assertFalse(response.getHasNext());
    }

    @Test
    void savePhotoShouldReturnInvalidArgumentWhenCurrentUserIdIsMissing() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        SavePhotoRequest request = SavePhotoRequest.newBuilder()
                .setCurrentUsername(USERNAME)
                .setId("")
                .setSrc(SRC)
                .setCountryCode(COUNTRY_CODE)
                .setDescription(DESCRIPTION)
                .build();

        grpcPhotoService.savePhoto(request, mutationObserver);

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(mutationObserver).onError(captor.capture());

        StatusRuntimeException exception = (StatusRuntimeException) captor.getValue();
        assertEquals(Status.Code.INVALID_ARGUMENT, exception.getStatus().getCode());
        assertTrue(exception.getStatus().getDescription().contains("current_user_id is required"));
    }

    @Test
    void likePhotoShouldReturnInvalidArgumentWhenPhotoIdIsMalformed() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        LikePhotoRequest request = LikePhotoRequest.newBuilder()
                .setCurrentUsername(USERNAME)
                .setCurrentUserId(USER_ID.toString())
                .setPhotoId("invalid-uuid")
                .build();

        grpcPhotoService.likePhoto(request, mutationObserver);

        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(mutationObserver).onError(captor.capture());

        StatusRuntimeException exception = (StatusRuntimeException) captor.getValue();
        assertEquals(Status.Code.INVALID_ARGUMENT, exception.getStatus().getCode());
        assertTrue(exception.getStatus().getDescription().contains("photo_id must be a valid UUID"));
    }

    @Test
    void deletePhotoShouldSucceedWhenCurrentUserIdIsMissing() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
                .setCurrentUsername(USERNAME)
                .setPhotoId(PHOTO_ID.toString())
                .build();

        grpcPhotoService.deletePhoto(request, mutationObserver);

        ArgumentCaptor<PhotoMutationResponse> captor = ArgumentCaptor.forClass(PhotoMutationResponse.class);
        verify(mutationObserver).onNext(captor.capture());
        verify(mutationObserver).onCompleted();
        verify(mutationObserver, never()).onError(any());

        assertTrue(captor.getValue().getSuccess());
    }

    @Test
    void getFeedStatsShouldReturnStatsResponse() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        FeedRequest request = FeedRequest.newBuilder()
                .setCurrentUsername(USERNAME)
                .setWithFriends(false)
                .setPage(PhotoPageRequest.newBuilder().setPage(0).setSize(10).build())
                .build();

        PhotoRepositoryStatView stat = new PhotoRepositoryStatView(COUNTRY_CODE, 2L);
        when(photoService.stats(List.of(USERNAME))).thenReturn(List.of(stat));

        grpcPhotoService.getFeedStats(request, statsObserver);

        ArgumentCaptor<StatsResponse> captor = ArgumentCaptor.forClass(StatsResponse.class);
        verify(statsObserver).onNext(captor.capture());
        verify(statsObserver).onCompleted();

        StatsResponse response = captor.getValue();
        assertEquals(1, response.getStatsCount());
        assertEquals(COUNTRY_CODE, response.getStats(0).getCountryCode());
        assertEquals(2, response.getStats(0).getCount());
    }

    @Test
    void savePhotoShouldReturnMutationResponseOnSuccess() {
        GrpcPhotoService grpcPhotoService = new GrpcPhotoService(photoService);
        SavePhotoRequest request = SavePhotoRequest.newBuilder()
                .setCurrentUsername(USERNAME)
                .setCurrentUserId(USER_ID.toString())
                .setId("")
                .setSrc(SRC)
                .setCountryCode(COUNTRY_CODE)
                .setDescription(DESCRIPTION)
                .build();

        PhotoModel model = new PhotoModel(
                PHOTO_ID,
                USER_ID,
                USERNAME,
                COUNTRY_CODE,
                SRC.getBytes(StandardCharsets.UTF_8),
                DESCRIPTION,
                CREATED_DATE,
                true,
                List.of()
        );
        when(photoService.savePhoto(USERNAME, USER_ID, "", SRC, COUNTRY_CODE, DESCRIPTION)).thenReturn(model);

        grpcPhotoService.savePhoto(request, mutationObserver);

        ArgumentCaptor<PhotoMutationResponse> captor = ArgumentCaptor.forClass(PhotoMutationResponse.class);
        verify(mutationObserver).onNext(captor.capture());
        verify(mutationObserver).onCompleted();

        PhotoMutationResponse response = captor.getValue();
        assertTrue(response.getSuccess());
        assertEquals(PHOTO_ID.toString(), response.getPhoto().getId());
        assertEquals(USERNAME, response.getPhoto().getOwnerUsername());
    }

    private record PhotoRepositoryStatView(String countryCode, long count) implements guru.qa.rangiffler.data.repository.PhotoRepository.StatView {
        @Override
        public String getCountryCode() {
            return countryCode;
        }

        @Override
        public long getCount() {
            return count;
        }
    }
}
