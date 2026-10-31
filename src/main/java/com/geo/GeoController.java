package com.geo;

import io.javalin.http.Context;

public class GeoController {
    private final GeoRepository geoRepository;

    public GeoController(GeoRepository geoRepository) {
        this.geoRepository = geoRepository;
    }

    public void fetchAllCountries(Context ctx) {
        ctx.json(geoRepository.fetchAllCountries());
    }
}
