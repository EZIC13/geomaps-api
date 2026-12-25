package dev.geomaps;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import org.jdbi.v3.core.Jdbi;

public class Main {
    static void main() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(env("DB_URL"));
        hikariConfig.setUsername(env("DB_USERNAME"));
        hikariConfig.setPassword(env("DB_PASSWORD"));
        hikariConfig.setMaximumPoolSize(3);
        hikariConfig.setMinimumIdle(0);           // keep no connections open when idle
        hikariConfig.setIdleTimeout(60_000);      // close a connection after 1 minute unused
        hikariConfig.setKeepaliveTime(0);         // no background pings (they'd keep Neon awake)

        HikariDataSource hikariDataSource = new HikariDataSource(hikariConfig);
        Jdbi jdbi = Jdbi.create(hikariDataSource);

        GeoRepository geoRepository = new GeoRepository(jdbi);
        GeoController geoController = new GeoController(geoRepository);

        Javalin.create(config -> {
            // Write Instants as "2026-10-31T12:00:00Z" instead of a number
            config.jsonMapper(new JavalinJackson().updateMapper(mapper ->
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            ));

            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> {
                rule.anyHost();
            }));

            config.routes.get("/countries", geoController::fetchAllCountries);
            config.routes.get("/countries/at", geoController::fetchCountryFromCoordinates);
        }).start(8080);
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null) throw new IllegalStateException("Missing environment variable: " + name);
        return value;
    }
}
