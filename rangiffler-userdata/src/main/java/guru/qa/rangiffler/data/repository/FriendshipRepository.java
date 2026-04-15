package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.FriendshipEntity;
import guru.qa.rangiffler.data.FriendshipId;
import guru.qa.rangiffler.data.FriendshipStatus;
import jakarta.annotation.Nonnull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<FriendshipEntity, FriendshipId> {

    @Nonnull
    Optional<FriendshipEntity> findByIdRequesterIdAndIdAddresseeId(@Nonnull UUID requesterId, @Nonnull UUID addresseeId);

    @Nonnull
    @Query("""
            select f from FriendshipEntity f
            where (f.id.requesterId = :leftId and f.id.addresseeId = :rightId)
               or (f.id.requesterId = :rightId and f.id.addresseeId = :leftId)
            """)
    List<FriendshipEntity> findBetween(@Param("leftId") @Nonnull UUID leftId,
                                       @Param("rightId") @Nonnull UUID rightId);

    @Nonnull
    @Query("select f.id.addresseeId from FriendshipEntity f where f.id.requesterId = :requesterId and f.status = :status")
    List<UUID> findAddresseeIdsByRequesterAndStatus(@Param("requesterId") @Nonnull UUID requesterId,
                                                    @Param("status") @Nonnull FriendshipStatus status);

    @Nonnull
    @Query("select f.id.requesterId from FriendshipEntity f where f.id.addresseeId = :addresseeId and f.status = :status")
    List<UUID> findRequesterIdsByAddresseeAndStatus(@Param("addresseeId") @Nonnull UUID addresseeId,
                                                    @Param("status") @Nonnull FriendshipStatus status);

    void deleteByIdRequesterIdAndIdAddresseeId(@Nonnull UUID requesterId, @Nonnull UUID addresseeId);
}
