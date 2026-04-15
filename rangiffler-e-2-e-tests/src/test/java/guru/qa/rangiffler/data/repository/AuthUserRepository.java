package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.data.repository.impl.AuthUserRepositoryHibernate;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.UUID;

@ParametersAreNonnullByDefault
public interface AuthUserRepository {

    @Nonnull
    static AuthUserRepository getInstance() {
        return new AuthUserRepositoryHibernate();
    }

    @Nonnull
    AuthUserEntity create(AuthUserEntity user);

    @Nonnull
    AuthUserEntity update(AuthUserEntity user);

    @Nonnull
    Optional<AuthUserEntity> findByUsername(String username);

    @Nonnull
    Optional<AuthUserEntity> findById(UUID id);

    void delete(AuthUserEntity user);
}
