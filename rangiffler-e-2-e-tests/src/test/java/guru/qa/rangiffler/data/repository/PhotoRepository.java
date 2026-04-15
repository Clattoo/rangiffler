package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.entity.photo.PhotoEntity;
import guru.qa.rangiffler.data.entity.photo.PhotoLikeEntity;
import guru.qa.rangiffler.data.repository.impl.PhotoRepositoryHibernate;

import javax.annotation.Nonnull;
import java.util.UUID;

public interface PhotoRepository {

    @Nonnull
    static PhotoRepository getInstance() {
        return new PhotoRepositoryHibernate();
    }

    @Nonnull
    PhotoEntity create(PhotoEntity photo);

    @Nonnull
    PhotoLikeEntity createLike(PhotoLikeEntity like);

    void deleteByUserId(UUID userId);

    void deleteLikesByUserId(UUID userId);
}
