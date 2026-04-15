package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.UserEntity;
import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    @Nonnull
    Optional<UserEntity> findByUsername(@Nonnull String username);

    @Nonnull
    @Query("""
            select u from UserEntity u
            where u.username <> :currentUsername
              and (:searchQuery = ''
                   or lower(u.username) like lower(concat('%', :searchQuery, '%'))
                   or lower(coalesce(u.firstname, '')) like lower(concat('%', :searchQuery, '%'))
                   or lower(coalesce(u.surname, '')) like lower(concat('%', :searchQuery, '%')))
              and u.id not in :excludedIds
            order by u.username asc
            """)
    Slice<UserEntity> searchVisibleUsers(@Param("currentUsername") @Nonnull String currentUsername,
                                         @Param("searchQuery") @Nonnull String searchQuery,
                                         @Param("excludedIds") @Nonnull Collection<UUID> excludedIds,
                                         @Nonnull Pageable pageable);

    @Nonnull
    @Query("""
            select u from UserEntity u
            where u.id in :ids
              and (:searchQuery = ''
                   or lower(u.username) like lower(concat('%', :searchQuery, '%'))
                   or lower(coalesce(u.firstname, '')) like lower(concat('%', :searchQuery, '%'))
                   or lower(coalesce(u.surname, '')) like lower(concat('%', :searchQuery, '%')))
            order by u.username asc
            """)
    Slice<UserEntity> findAllByIds(@Param("ids") @Nonnull Collection<UUID> ids,
                                   @Param("searchQuery") @Nonnull String searchQuery,
                                   @Nonnull Pageable pageable);

    @Nonnull
    List<UserEntity> findAllByIdIn(@Nonnull Collection<UUID> ids);
}
