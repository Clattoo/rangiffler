package guru.qa.rangiffler.data.repository.impl;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.data.entity.photo.PhotoEntity;
import guru.qa.rangiffler.data.entity.photo.PhotoLikeEntity;
import guru.qa.rangiffler.data.repository.PhotoRepository;
import jakarta.persistence.EntityManager;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.UUID;

import static guru.qa.rangiffler.data.jpa.EntityManagers.em;

public class PhotoRepositoryHibernate implements PhotoRepository {

    private static final Config CFG = Config.getInstance();

    private final EntityManager entityManager = em(CFG.photoJdbcUrl());

    @Nonnull
    @Override
    public PhotoEntity create(PhotoEntity photo) {
        entityManager.joinTransaction();
        entityManager.persist(photo);
        return photo;
    }

    @NotNull
    @Override
    public PhotoLikeEntity createLike(PhotoLikeEntity like) {
        entityManager.joinTransaction();
        entityManager.persist(like);
        return like;
    }

    @Override
    public void deleteByUserId(UUID userId) {
        entityManager.joinTransaction();
    }

    @Override
    public void deleteLikesByUserId(UUID userId) {

    }
}
