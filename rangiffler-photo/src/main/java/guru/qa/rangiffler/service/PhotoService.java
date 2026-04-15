package guru.qa.rangiffler.service;

import guru.qa.rangiffler.data.LikeEntity;
import guru.qa.rangiffler.data.PhotoEntity;
import guru.qa.rangiffler.data.repository.LikeRepository;
import guru.qa.rangiffler.data.repository.PhotoRepository;
import guru.qa.rangiffler.model.PhotoModel;
import guru.qa.rangiffler.util.StringAsByte;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final LikeRepository likeRepository;
    private final PhotoMapper photoMapper;

    public PhotoService(PhotoRepository photoRepository,
                        LikeRepository likeRepository) {
        this.photoRepository = photoRepository;
        this.likeRepository = likeRepository;
        this.photoMapper = new PhotoMapper();
    }

    @Transactional(readOnly = true)
    public Slice<PhotoEntity> currentUserPhotos(String username, Pageable pageable) {
        return photoRepository.findByUsernameOrderByCreatedDateDesc(username, pageable);
    }

    @Transactional(readOnly = true)
    public Slice<PhotoRepository.FeedPhotoView> feed(List<String> usernames, String currentUsername, Pageable pageable) {
        return photoRepository.findFeedPhotos(usernames, currentUsername, pageable);
    }

    @Transactional(readOnly = true)
    public List<PhotoRepository.StatView> stats(List<String> usernames) {
        return photoRepository.getStats(usernames);
    }

    @Transactional(readOnly = true)
    public PhotoModel photo(UUID photoId, String currentUsername) {
        PhotoEntity photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new EntityNotFoundException("Photo not found: " + photoId));
        photo.getLikes().size();
        return photoMapper.toModel(photo, currentUsername);
    }

    @Transactional
    public PhotoModel savePhoto(String currentUsername,
                                UUID currentUserId,
                                String photoId,
                                String src,
                                String countryCode,
                                String description) {
        PhotoEntity entity;
        if (photoId == null || photoId.isBlank()) {
            entity = new PhotoEntity();
        } else {
            UUID id = UUID.fromString(photoId);
            entity = photoRepository.findByIdAndUsername(id, currentUsername)
                    .orElseThrow(() -> new EntityNotFoundException("Photo not found or access denied: " + photoId));
        }

        if ((entity.getSrc() == null || entity.getSrc().length == 0) && (src == null || src.isBlank())) {
            throw new IllegalArgumentException("Photo src is required");
        }

        entity.setUserId(currentUserId);
        entity.setUsername(currentUsername);
        entity.setCountryCode(countryCode == null ? "" : countryCode);
        if (src != null && !src.isBlank()) {
            entity.setSrc(new StringAsByte(src).bytes());
        }
        entity.setDescription(description == null || description.isBlank() ? null : description);

        PhotoEntity saved = photoRepository.save(entity);
        saved.getLikes().size();
        return photoMapper.toModel(saved, currentUsername);
    }

    @Transactional
    public PhotoModel likePhoto(UUID photoId, UUID userId, String username) {
        PhotoEntity photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new EntityNotFoundException("Photo not found: " + photoId));

        likeRepository.findByPhotoIdAndUserId(photoId, userId)
                .ifPresent(existing -> {
                    throw new IllegalStateException("Photo is already liked by user: " + userId);
                });

        LikeEntity like = new LikeEntity();
        like.setPhoto(photo);
        like.setUserId(userId);
        like.setUsername(username);
        likeRepository.save(like);

        photo.getLikes().add(0, like);
        return photoMapper.toModel(photo, username);
    }

    @Transactional
    public void deletePhoto(UUID photoId, String currentUsername) {
        PhotoEntity photo = photoRepository.findByIdAndUsername(photoId, currentUsername)
                .orElseThrow(() -> new EntityNotFoundException("Photo not found or access denied: " + photoId));

        likeRepository.deleteAllByPhotoId(photoId);
        photoRepository.delete(photo);
    }
}
