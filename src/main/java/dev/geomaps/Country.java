package dev.geomaps;

import java.time.Instant;

public record Country(String countryName, String iso2, String flagUrl, Instant updatedAt) {}
