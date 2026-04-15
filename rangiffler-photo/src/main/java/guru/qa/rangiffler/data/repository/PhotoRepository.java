package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.PhotoEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PhotoRepository extends JpaRepository<PhotoEntity, UUID> {

    interface FeedPhotoView {
        UUID getId();
        UUID getUserId();
        String getUsername();
        String getCountryCode();
        byte[] getSrc();
        String getDescription();
        Instant getCreatedDate();
        boolean isOwner();
    }

    interface StatView {
        String getCountryCode();
        long getCount();
    }

    @Nonnull
    Slice<PhotoEntity> findByUsernameOrderByCreatedDateDesc(@Nonnull String username, @Nonnull Pageable pageable);

    @Nonnull
    @Query("select p.id as id, p.userId as userId, p.username as username, p.countryCode as countryCode, p.src as src, " +
            "p.description as description, p.createdDate as createdDate, " +
            "case when p.username = :currentUsername then true else false end as isOwner " +
            "from PhotoEntity p where p.username in :usernames order by p.createdDate desc")
    Slice<FeedPhotoView> findFeedPhotos(@Param("usernames") @Nonnull List<String> usernames,
                                        @Param("currentUsername") @Nonnull String currentUsername,
                                        @Nonnull Pageable pageable);

    @Nonnull
    @Query("select p.countryCode as countryCode, count(p) as count " +
            "from PhotoEntity p where p.username in :usernames group by p.countryCode")
    List<StatView> getStats(@Param("usernames") @Nonnull List<String> usernames);

    @Nonnull
    Optional<PhotoEntity> findByIdAndUsername(@Nonnull UUID id, @Nonnull String username);
}
