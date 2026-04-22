package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.LikeEntity;
import guru.qa.rangiffler.data.PhotoEntity;
import guru.qa.rangiffler.data.repository.LikeRepository;
import guru.qa.rangiffler.data.repository.PhotoRepository;
import guru.qa.rangiffler.model.PhotoLikeModel;
import guru.qa.rangiffler.model.PhotoModel;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    private static final UUID PHOTO_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OWNER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID ANOTHER_USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final String USERNAME = "owner";
    private static final String ANOTHER_USERNAME = "friend";
    private static final String COUNTRY_CODE = "gb";
    private static final String DESCRIPTION = "created description";
    private static final String UPDATED_DESCRIPTION = "updated description";
    private static final String SRC = "data:image/png;base64,AAA";
    private static final Instant CREATED_DATE = Instant.parse("2026-01-01T10:15:30Z");

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private LikeRepository likeRepository;

    @InjectMocks
    private PhotoService photoService;

    @Test
    void currentUserPhotosShouldReturnRepositoryResult() {
        Pageable pageable = Pageable.ofSize(10);
        Slice<PhotoEntity> expected = new SliceImpl<>(List.of(new PhotoEntity()));

        when(photoRepository.findByUsernameOrderByCreatedDateDesc(USERNAME, pageable)).thenReturn(expected);

        Slice<PhotoEntity> result = photoService.currentUserPhotos(USERNAME, pageable);

        assertEquals(expected, result);
    }

    @Test
    void feedShouldReturnRepositoryResult() {
        Pageable pageable = Pageable.ofSize(10);
        List<String> usernames = List.of(USERNAME, ANOTHER_USERNAME);
        Slice<PhotoRepository.FeedPhotoView> expected = new SliceImpl<>(List.of());

        when(photoRepository.findFeedPhotos(usernames, USERNAME, pageable)).thenReturn(expected);

        Slice<PhotoRepository.FeedPhotoView> result = photoService.feed(usernames, USERNAME, pageable);

        assertEquals(expected, result);
    }

    @Test
    void statsShouldReturnRepositoryResult() {
        List<String> usernames = List.of(USERNAME, ANOTHER_USERNAME);
        PhotoRepository.StatView statView = mock(PhotoRepository.StatView.class);
        List<PhotoRepository.StatView> expected = List.of(statView);

        when(photoRepository.getStats(usernames)).thenReturn(expected);

        List<PhotoRepository.StatView> result = photoService.stats(usernames);

        assertEquals(expected, result);
    }

    @Test
    void photoShouldReturnMappedModelWhenEntityExists() {
        PhotoEntity photo = photoEntity();
        LikeEntity like = likeEntity();
        photo.setLikes(List.of(like));

        when(photoRepository.findById(PHOTO_ID)).thenReturn(Optional.of(photo));

        PhotoModel result = photoService.photo(PHOTO_ID, USERNAME);

        assertEquals(PHOTO_ID, result.id());
        assertEquals(OWNER_ID, result.userId());
        assertEquals(USERNAME, result.username());
        assertEquals(COUNTRY_CODE, result.countryCode());
        assertArrayEquals(SRC.getBytes(StandardCharsets.UTF_8), result.src());
        assertEquals(DESCRIPTION, result.description());
        assertEquals(CREATED_DATE, result.createdDate());
        assertTrue(result.isOwner());
        assertEquals(1, result.likes().size());

        PhotoLikeModel likeModel = (PhotoLikeModel) result.likes().get(0);
        assertEquals(ANOTHER_USER_ID, likeModel.userId());
    }

    @Test
    void photoShouldThrowWhenEntityNotFound() {
        when(photoRepository.findById(PHOTO_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> photoService.photo(PHOTO_ID, USERNAME));
    }

    @Test
    void savePhotoShouldCreateNewPhoto() {
        when(photoRepository.save(any(PhotoEntity.class))).thenAnswer(invocation -> {
            PhotoEntity entity = invocation.getArgument(0);
            entity.setId(PHOTO_ID);
            entity.setCreatedDate(CREATED_DATE);
            return entity;
        });

        PhotoModel result = photoService.savePhoto(USERNAME, OWNER_ID, null, SRC, COUNTRY_CODE, DESCRIPTION);

        ArgumentCaptor<PhotoEntity> captor = ArgumentCaptor.forClass(PhotoEntity.class);
        verify(photoRepository).save(captor.capture());

        PhotoEntity saved = captor.getValue();
        assertEquals(OWNER_ID, saved.getUserId());
        assertEquals(USERNAME, saved.getUsername());
        assertEquals(COUNTRY_CODE, saved.getCountryCode());
        assertArrayEquals(SRC.getBytes(StandardCharsets.UTF_8), saved.getSrc());
        assertEquals(DESCRIPTION, saved.getDescription());

        assertEquals(PHOTO_ID, result.id());
        assertTrue(result.isOwner());
    }

    @Test
    void savePhotoShouldUpdateExistingPhoto() {
        PhotoEntity existing = photoEntity();

        when(photoRepository.findByIdAndUsername(PHOTO_ID, USERNAME)).thenReturn(Optional.of(existing));
        when(photoRepository.save(existing)).thenAnswer(invocation -> invocation.getArgument(0));

        PhotoModel result = photoService.savePhoto(
                USERNAME,
                OWNER_ID,
                PHOTO_ID.toString(),
                SRC,
                "",
                UPDATED_DESCRIPTION
        );

        assertEquals("", existing.getCountryCode());
        assertEquals(UPDATED_DESCRIPTION, existing.getDescription());
        assertEquals(PHOTO_ID, result.id());
    }

    @Test
    void savePhotoShouldThrowWhenSrcIsMissingForNewPhoto() {
        assertThrows(
                IllegalArgumentException.class,
                () -> photoService.savePhoto(USERNAME, OWNER_ID, null, "", COUNTRY_CODE, DESCRIPTION)
        );

        verify(photoRepository, never()).save(any(PhotoEntity.class));
    }

    @Test
    void likePhotoShouldCreateLikeWhenPhotoExistsAndNotLikedYet() {
        PhotoEntity photo = photoEntity();
        photo.setLikes(new java.util.ArrayList<>());

        when(photoRepository.findById(PHOTO_ID)).thenReturn(Optional.of(photo));
        when(likeRepository.findByPhotoIdAndUserId(PHOTO_ID, ANOTHER_USER_ID)).thenReturn(Optional.empty());
        when(likeRepository.save(any(LikeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PhotoModel result = photoService.likePhoto(PHOTO_ID, ANOTHER_USER_ID, ANOTHER_USERNAME);

        ArgumentCaptor<LikeEntity> captor = ArgumentCaptor.forClass(LikeEntity.class);
        verify(likeRepository).save(captor.capture());

        LikeEntity savedLike = captor.getValue();
        assertEquals(photo, savedLike.getPhoto());
        assertEquals(ANOTHER_USER_ID, savedLike.getUserId());
        assertEquals(ANOTHER_USERNAME, savedLike.getUsername());

        assertEquals(1, result.likes().size());
    }

    @Test
    void likePhotoShouldThrowWhenAlreadyLiked() {
        PhotoEntity photo = photoEntity();
        LikeEntity existingLike = likeEntity();

        when(photoRepository.findById(PHOTO_ID)).thenReturn(Optional.of(photo));
        when(likeRepository.findByPhotoIdAndUserId(PHOTO_ID, ANOTHER_USER_ID)).thenReturn(Optional.of(existingLike));

        assertThrows(
                IllegalStateException.class,
                () -> photoService.likePhoto(PHOTO_ID, ANOTHER_USER_ID, ANOTHER_USERNAME)
        );

        verify(likeRepository, never()).save(any(LikeEntity.class));
    }

    @Test
    void deletePhotoShouldDeleteLikesAndPhoto() {
        PhotoEntity photo = photoEntity();

        when(photoRepository.findByIdAndUsername(PHOTO_ID, USERNAME)).thenReturn(Optional.of(photo));

        photoService.deletePhoto(PHOTO_ID, USERNAME);

        verify(likeRepository).deleteAllByPhotoId(PHOTO_ID);
        verify(photoRepository).delete(photo);
    }

    @Test
    void deletePhotoShouldThrowWhenPhotoNotFound() {
        when(photoRepository.findByIdAndUsername(PHOTO_ID, USERNAME)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> photoService.deletePhoto(PHOTO_ID, USERNAME));

        verify(likeRepository, never()).deleteAllByPhotoId(any(UUID.class));
        verify(photoRepository, never()).delete(any(PhotoEntity.class));
    }

    private PhotoEntity photoEntity() {
        PhotoEntity photo = new PhotoEntity();
        photo.setId(PHOTO_ID);
        photo.setUserId(OWNER_ID);
        photo.setUsername(USERNAME);
        photo.setCountryCode(COUNTRY_CODE);
        photo.setSrc(SRC.getBytes(StandardCharsets.UTF_8));
        photo.setDescription(DESCRIPTION);
        photo.setCreatedDate(CREATED_DATE);
        photo.setLikes(new java.util.ArrayList<>());
        return photo;
    }

    private LikeEntity likeEntity() {
        LikeEntity like = new LikeEntity();
        like.setUserId(ANOTHER_USER_ID);
        like.setUsername(ANOTHER_USERNAME);
        like.setCreatedDate(CREATED_DATE.plusSeconds(60));
        return like;
    }
}
