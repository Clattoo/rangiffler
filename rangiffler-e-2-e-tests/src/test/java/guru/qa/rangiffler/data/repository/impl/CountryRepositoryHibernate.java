package guru.qa.rangiffler.data.repository.impl;

import guru.qa.rangiffler.config.Config;
import guru.qa.rangiffler.data.entity.geo.CountryEntity;
import guru.qa.rangiffler.data.repository.CountryRepository;
import jakarta.persistence.EntityManager;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;

import static guru.qa.rangiffler.data.jpa.EntityManagers.em;

@ParametersAreNonnullByDefault
public class CountryRepositoryHibernate implements CountryRepository {

    private static final Config CFG = Config.getInstance();

    private final EntityManager entityManager = em(CFG.geoJdbcUrl());

    @Override
    @Nonnull
    public Optional<CountryEntity> findByCode(String code) {
        return Optional.ofNullable(
                entityManager.find(CountryEntity.class, code)
        );
    }
}
