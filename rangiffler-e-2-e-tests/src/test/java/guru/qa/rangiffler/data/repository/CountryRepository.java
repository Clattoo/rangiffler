package guru.qa.rangiffler.data.repository;

import guru.qa.rangiffler.data.entity.geo.CountryEntity;
import guru.qa.rangiffler.data.repository.impl.CountryRepositoryHibernate;

import javax.annotation.Nonnull;
import java.util.Optional;

public interface CountryRepository {

    @Nonnull
    static CountryRepository getInstance() {
        return new CountryRepositoryHibernate();
    }

    @Nonnull
    Optional<CountryEntity> findByCode(String code);
}
