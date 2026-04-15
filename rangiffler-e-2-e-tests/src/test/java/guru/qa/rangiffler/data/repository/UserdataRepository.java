package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.entity.userdata.UserEntity;
import guru.qa.rangiffler.data.repository.impl.UserdataRepositoryHibernate;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.UUID;

@ParametersAreNonnullByDefault
public interface UserdataRepository {

    @Nonnull
    static UserdataRepository getInstance() {
        return new UserdataRepositoryHibernate();
    }

    @Nonnull
    UserEntity create(UserEntity user);

    @Nonnull
    UserEntity update(UserEntity user);

    @Nonnull
    Optional<UserEntity> findById(UUID id);

    @Nonnull
    Optional<UserEntity> findByUsername(String username);

    void delete(UserEntity user);

    void sendInvitation(UserEntity requester, UserEntity addressee);

    void addFriend(UserEntity requester, UserEntity addressee);

    void deleteFriendships(UUID userId);
}
