package guru.qa.rangiffler.data.repository.impl;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.data.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.data.entity.userdata.UserEntity;
import guru.qa.rangiffler.data.repository.UserdataRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.rangiffler.data.jpa.EntityManagers.em;

@ParametersAreNonnullByDefault
public class UserdataRepositoryHibernate implements UserdataRepository {

    private static final Config CFG = Config.getInstance();

    private final EntityManager entityManager = em(CFG.userdataJdbcUrl());

    @Override
    public UserEntity create(UserEntity user) {
        entityManager.joinTransaction();
        entityManager.persist(user);
        return user;
    }

    @Override
    public UserEntity update(UserEntity user) {
        entityManager.joinTransaction();
        entityManager.merge(user);
        return user;
    }

    @Override
    public Optional<UserEntity> findByUsername(String username) {
        try {
            return Optional.of(
                    entityManager.createQuery("select u from UserEntity u where u.username = :username", UserEntity.class)
                            .setParameter("username", username)
                            .getSingleResult()
            );
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<UserEntity> findById(UUID id) {
        return Optional.ofNullable(
                entityManager.find(UserEntity.class, id)
        );
    }

    @Override
    public void delete(UserEntity user) {
        entityManager.joinTransaction();
        if (!entityManager.contains(user)) {
            entityManager.merge(user);
        }
        entityManager.remove(user);
    }

    @Override
    public void sendInvitation(UserEntity requester, UserEntity addressee) {
        entityManager.joinTransaction();
        requester.addFriends(FriendshipStatus.PENDING, addressee);
    }

    @Override
    public void addFriend(UserEntity requester, UserEntity addressee) {
        entityManager.joinTransaction();
        requester.addFriends(FriendshipStatus.FRIEND, addressee);
        addressee.addFriends(FriendshipStatus.FRIEND, requester);
    }

    @Override
    public void deleteFriendships(UUID userId) {
        entityManager.joinTransaction();
        entityManager.createQuery("""
            delete from FriendshipEntity f
            where f.requester.id = :userId or f.addressee.id = :userId
            """)
                .setParameter("userId", userId)
                .executeUpdate();
    }

}
