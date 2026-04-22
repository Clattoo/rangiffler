package guru.qa.rangiffler.service;

import guru.qa.rangiffler.controller.*;
import guru.qa.rangiffler.grpc.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Slice;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PhotoServiceTest {

    private static final UUID CURRENT_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PHOTO_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID LIKE_USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final String CURRENT_USERNAME = "currentUser";
    private static final String FRIEND_USERNAME = "friendUser";
    private static final String SRC = "data:image/png;base64,AAA";
    private static final String COUNTRY_CODE = "gb";
    private static final String COUNTRY_NAME = "United Kingdom";
    private static final String DESCRIPTION = "gateway photo";
    private static final String CREATION_DATE = "2026-01-01T10:15:30Z";
    private static final int PAGE = 0;
    private static final int SIZE = 10;

    private RangifflerPhotoServiceGrpc.RangifflerPhotoServiceBlockingStub photoStub;
    private CountryService countryService;
    private UserService userService;
    private PhotoService photoService;

    @BeforeEach
    void setUp() {
        photoStub = mock(RangifflerPhotoServiceGrpc.RangifflerPhotoServiceBlockingStub.class);
        countryService = mock(CountryService.class);
        userService = mock(UserService.class);

        photoService = new PhotoService(countryService, userService);
        ReflectionTestUtils.setField(photoService, "photoStub", photoStub);

        when(countryService.countryByCode(COUNTRY_CODE))
                .thenReturn(new CountryGql("flag", COUNTRY_CODE, COUNTRY_NAME));
        when(userService.currentUser(CURRENT_USERNAME))
                .thenReturn(new UserGql(
                        CURRENT_USER_ID,
                        CURRENT_USERNAME,
                        "Max",
                        "Shlemin",
                        "avatar",
                        null,
                        new CountryGql("flag", COUNTRY_CODE, COUNTRY_NAME)
                ));
    }

    @Test
    void feedPhotosShouldRequestFriendIdsWhenWithFriendsIsTrueAndMapResponse() {
        when(userService.friendUsernames(CURRENT_USERNAME)).thenReturn(List.of(FRIEND_USERNAME));

        Photo grpcPhoto = grpcPhoto(true);
        when(photoStub.getFeedPhotos(any(FeedRequest.class)))
                .thenReturn(PhotosPage.newBuilder().addPhotos(grpcPhoto).setHasNext(true).build());

        Slice<PhotoGql> result = photoService.feedPhotos(CURRENT_USERNAME, true, PAGE, SIZE);

        ArgumentCaptor<FeedRequest> captor = ArgumentCaptor.forClass(FeedRequest.class);
        verify(photoStub).getFeedPhotos(captor.capture());

        FeedRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertTrue(request.getWithFriends());
        assertEquals(List.of(FRIEND_USERNAME), request.getFriendIdsList());

        assertEquals(1, result.getNumberOfElements());
        assertTrue(result.hasNext());
        assertEquals(PHOTO_ID, result.getContent().get(0).id());
        assertEquals(COUNTRY_CODE, result.getContent().get(0).country().code());
        assertEquals(1, result.getContent().get(0).likes().total());
    }

    @Test
    void feedStatsShouldMapStatsResponse() {
        when(photoStub.getFeedStats(any(FeedRequest.class)))
                .thenReturn(StatsResponse.newBuilder()
                        .addStats(Stat.newBuilder().setCount(3).setCountryCode(COUNTRY_CODE).build())
                        .build());

        List<StatGql> result = photoService.feedStats(CURRENT_USERNAME, false);

        assertEquals(1, result.size());
        assertEquals(3, result.get(0).count());
        assertEquals(COUNTRY_CODE, result.get(0).country().code());
    }

    @Test
    void upsertShouldBuildSavePhotoRequestAndMapResponse() {
        PhotoInput input = new PhotoInput(PHOTO_ID, SRC, new CountryInput(COUNTRY_CODE), DESCRIPTION, null);

        when(photoStub.savePhoto(any(SavePhotoRequest.class)))
                .thenReturn(PhotoMutationResponse.newBuilder().setPhoto(grpcPhoto(true)).setSuccess(true).build());

        PhotoGql result = photoService.upsert(CURRENT_USERNAME, input);

        ArgumentCaptor<SavePhotoRequest> captor = ArgumentCaptor.forClass(SavePhotoRequest.class);
        verify(photoStub).savePhoto(captor.capture());

        SavePhotoRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertEquals(CURRENT_USER_ID.toString(), request.getCurrentUserId());
        assertEquals(PHOTO_ID.toString(), request.getId());
        assertEquals(SRC, request.getSrc());
        assertEquals(COUNTRY_CODE, request.getCountryCode());
        assertEquals(DESCRIPTION, request.getDescription());

        assertEquals(PHOTO_ID, result.id());
        assertTrue(result.isOwner());
    }

    @Test
    void likeShouldBuildRequestAndMapResponse() {
        when(photoStub.likePhoto(any(LikePhotoRequest.class)))
                .thenReturn(PhotoMutationResponse.newBuilder().setPhoto(grpcPhoto(false)).setSuccess(true).build());

        PhotoGql result = photoService.like(CURRENT_USERNAME, PHOTO_ID);

        ArgumentCaptor<LikePhotoRequest> captor = ArgumentCaptor.forClass(LikePhotoRequest.class);
        verify(photoStub).likePhoto(captor.capture());

        LikePhotoRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertEquals(CURRENT_USER_ID.toString(), request.getCurrentUserId());
        assertEquals(PHOTO_ID.toString(), request.getPhotoId());

        assertFalse(result.isOwner());
    }

    @Test
    void deleteShouldBuildRequestAndReturnSuccessFlag() {
        when(photoStub.deletePhoto(any(DeletePhotoRequest.class)))
                .thenReturn(PhotoMutationResponse.newBuilder().setSuccess(true).build());

        boolean result = photoService.delete(CURRENT_USERNAME, PHOTO_ID);

        ArgumentCaptor<DeletePhotoRequest> captor = ArgumentCaptor.forClass(DeletePhotoRequest.class);
        verify(photoStub).deletePhoto(captor.capture());

        DeletePhotoRequest request = captor.getValue();
        assertEquals(CURRENT_USERNAME, request.getCurrentUsername());
        assertEquals(CURRENT_USER_ID.toString(), request.getCurrentUserId());
        assertEquals(PHOTO_ID.toString(), request.getPhotoId());
        assertTrue(result);
    }

    private Photo grpcPhoto(boolean isOwner) {
        return Photo.newBuilder()
                .setId(PHOTO_ID.toString())
                .setSrc(SRC)
                .setCountryCode(COUNTRY_CODE)
                .setDescription(DESCRIPTION)
                .setCreationDate(CREATION_DATE)
                .setIsOwner(isOwner)
                .setOwnerUsername(CURRENT_USERNAME)
                .setLikes(
                        Likes.newBuilder()
                                .setTotal(1)
                                .addLikes(
                                        Like.newBuilder()
                                                .setUser(LIKE_USER_ID.toString())
                                                .setUsername(FRIEND_USERNAME)
                                                .setCreationDate(CREATION_DATE)
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}
