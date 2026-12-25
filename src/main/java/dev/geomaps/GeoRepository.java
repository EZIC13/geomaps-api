package dev.geomaps;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

import java.util.List;
import java.util.Optional;

public class GeoRepository {
    private final Jdbi jdbi;

    public GeoRepository(Jdbi jdbi) {
        this.jdbi = jdbi;
        jdbi.registerRowMapper(ConstructorMapper.factory(Country.class));
    }

    public List<Country> fetchAllCountries() {
        return jdbi.withHandle(handle -> handle
            .createQuery("SELECT country_name, iso2, flag_url, updated_at FROM country ORDER BY country_name ASC")
            .mapTo(Country.class)
            .list()
        );
    }

    public Optional<Country> fetchCountryFromCoordinates(double latitude, double longitude) {
        return jdbi.withHandle(handle -> handle
            .createQuery("SELECT country_name, iso2, flag_url, updated_at FROM country WHERE ST_Contains(geometry, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)) LIMIT 1")
            .bind("latitude", latitude)
            .bind("longitude", longitude)
            .mapTo(Country.class)
            .findOne()
        );
    }
}
