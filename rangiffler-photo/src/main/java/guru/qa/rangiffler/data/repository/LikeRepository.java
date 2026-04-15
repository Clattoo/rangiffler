package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.LikeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LikeRepository extends JpaRepository<LikeEntity, UUID> {

    @Nonnull
    Optional<LikeEntity> findByPhotoIdAndUserId(@Nonnull UUID photoId, @Nonnull UUID userId);

    @Nonnull
    List<LikeEntity> findAllByPhotoIdOrderByCreatedDateDesc(@Nonnull UUID photoId);

    long countByPhotoId(@Nonnull UUID photoId);

    void deleteAllByPhotoId(@Nonnull UUID photoId);
}
