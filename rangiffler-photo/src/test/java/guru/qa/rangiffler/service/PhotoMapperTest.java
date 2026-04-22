package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.LikeEntity;
import guru.qa.rangiffler.data.PhotoEntity;
import guru.qa.rangiffler.model.PhotoLikeModel;
import guru.qa.rangiffler.model.PhotoModel;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PhotoMapperTest {

    private static final UUID PHOTO_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OWNER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID LIKE_USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final String OWNER_USERNAME = "owner";
    private static final String CURRENT_USERNAME = "owner";
    private static final String ANOTHER_USERNAME = "another";
    private static final String COUNTRY_CODE = "gb";
    private static final String DESCRIPTION = "photo description";
    private static final byte[] SRC = "src-data".getBytes();
    private static final Instant CREATED_DATE = Instant.parse("2026-01-01T10:15:30Z");
    private static final Instant LIKE_CREATED_DATE = Instant.parse("2026-01-02T11:20:30Z");

    private final PhotoMapper photoMapper = new PhotoMapper();

    @Test
    void toModelShouldMapPhotoEntityWithLikesAndOwnerFlag() {
        PhotoEntity photo = new PhotoEntity();
        photo.setId(PHOTO_ID);
        photo.setUserId(OWNER_ID);
        photo.setUsername(OWNER_USERNAME);
        photo.setCountryCode(COUNTRY_CODE);
        photo.setSrc(SRC);
        photo.setDescription(DESCRIPTION);
        photo.setCreatedDate(CREATED_DATE);

        LikeEntity like = new LikeEntity();
        like.setUserId(LIKE_USER_ID);
        like.setUsername(ANOTHER_USERNAME);
        like.setCreatedDate(LIKE_CREATED_DATE);
        photo.setLikes(List.of(like));

        PhotoModel result = photoMapper.toModel(photo, CURRENT_USERNAME);

        assertEquals(PHOTO_ID, result.id());
        assertEquals(OWNER_ID, result.userId());
        assertEquals(OWNER_USERNAME, result.username());
        assertEquals(COUNTRY_CODE, result.countryCode());
        assertArrayEquals(SRC, result.src());
        assertEquals(DESCRIPTION, result.description());
        assertEquals(CREATED_DATE, result.createdDate());
        assertTrue(result.isOwner());
        assertEquals(1, result.likes().size());

        PhotoLikeModel likeModel = (PhotoLikeModel) result.likes().get(0);
        assertEquals(LIKE_USER_ID, likeModel.userId());
        assertEquals(ANOTHER_USERNAME, likeModel.username());
        assertEquals(LIKE_CREATED_DATE, likeModel.createdDate());
    }

    @Test
    void toModelShouldSetOwnerFlagToFalseForAnotherUser() {
        PhotoEntity photo = new PhotoEntity();
        photo.setId(PHOTO_ID);
        photo.setUserId(OWNER_ID);
        photo.setUsername(OWNER_USERNAME);
        photo.setCountryCode(COUNTRY_CODE);
        photo.setSrc(SRC);
        photo.setCreatedDate(CREATED_DATE);

        PhotoModel result = photoMapper.toModel(photo, ANOTHER_USERNAME);

        assertFalse(result.isOwner());
        assertTrue(result.likes().isEmpty());
    }

    @Test
    void toLikeModelShouldMapLikeEntity() {
        LikeEntity like = new LikeEntity();
        like.setUserId(LIKE_USER_ID);
        like.setUsername(ANOTHER_USERNAME);
        like.setCreatedDate(LIKE_CREATED_DATE);

        PhotoLikeModel result = photoMapper.toLikeModel(like);

        assertEquals(LIKE_USER_ID, result.userId());
        assertEquals(ANOTHER_USERNAME, result.username());
        assertEquals(LIKE_CREATED_DATE, result.createdDate());
    }
}
