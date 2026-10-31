package com.geo;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

import java.util.List;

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
}
