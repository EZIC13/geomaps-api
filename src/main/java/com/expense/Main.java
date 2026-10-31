package com.expense;

import com.expense.auth.AuthController;
import com.expense.auth.AuthRepository;
import com.expense.auth.AuthService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import org.jdbi.v3.core.Jdbi;

public class Main {
    static void main() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(env("DB_URL"));
        hikariConfig.setUsername(env("DB_USERNAME"));
        hikariConfig.setPassword(env("DB_PASSWORD"));
        hikariConfig.setMaximumPoolSize(3);

        HikariDataSource hikariDataSource = new HikariDataSource(hikariConfig);
        Jdbi jdbi = Jdbi.create(hikariDataSource);

        AuthRepository authRepository = new AuthRepository(jdbi);
        AuthService authService = new AuthService(authRepository, "expense_session", !env("APP_ENV").equalsIgnoreCase("DEV"));
        AuthController authController = new AuthController(authRepository, authService);

        Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> {
                rule.allowHost(env("CORS_ORIGIN"));
                rule.allowCredentials = true;
            }));

            config.routes.post("/auth/register", authController::registerUser);
            config.routes.post("/auth/login", authController::loginUser);
            config.routes.get("/auth/current-user", authController::currentUser);
            config.routes.post("/auth/logout", authController::logoutUser);
        }).start(8080);
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null) throw new IllegalStateException("Missing environment variable: " + name);
        return value;
    }
}
