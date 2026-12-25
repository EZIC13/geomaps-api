package dev.geomaps;

import io.javalin.http.NotFoundResponse;
import io.javalin.http.Context;

public class GeoController {
    private final GeoRepository geoRepository;

    public GeoController(GeoRepository geoRepository) {
        this.geoRepository = geoRepository;
    }

    public void fetchAllCountries(Context ctx) {
        ctx.json(geoRepository.fetchAllCountries());
    }

    public void fetchCountryFromCoordinates(Context ctx) {
        double latitude = ctx.queryParamAsClass("latitude", Double.class)
            .check(lat -> lat >= -90 && lat <= 90, "latitude must be between -90 and 90")
            .get();

        double longitude = ctx.queryParamAsClass("longitude", Double.class)
            .check(lon -> lon >= -180 && lon <= 180, "longitude must be between -180 and 180")
            .get();

        Country country = geoRepository.fetchCountryFromCoordinates(latitude, longitude)
            .orElseThrow(() -> new NotFoundResponse("No country found at those coordinates"));

        ctx.json(country);
    }
}
