package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.CountryEntity;
import jakarta.annotation.Nonnull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ParametersAreNonnullByDefault
public interface CountryRepository extends JpaRepository<CountryEntity, UUID> {

    Optional<CountryEntity> findByCode(String code);

    @Nonnull
    @Query("SELECT c FROM CountryEntity c")
    List<CountryEntity> findAll();
}
