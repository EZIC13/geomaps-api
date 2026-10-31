package com.expense.auth;

import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;
import java.util.UUID;

public class AuthController {
    private final AuthRepository authRepository;
    private final AuthService authService;

    public AuthController(AuthRepository authRepository, AuthService authService) {
        this.authRepository = authRepository;
        this.authService = authService;
    }

    public void currentUser(Context ctx) {
        String userId = authService.requireUserId(ctx);
        User user = authRepository.findUserById(userId).orElseThrow(UnauthorizedResponse::new);
        CurrentUserResponse currentUserResponse = new CurrentUserResponse(user.username());

        ctx.json(currentUserResponse);
    }

    public void registerUser(Context ctx) {
        Login login = ctx.bodyAsClass(Login.class);

        if (isBlank(login.username()) || isBlank(login.password())) {
            throw new BadRequestResponse("Username and password are required");
        }

        if (authRepository.findUserByUsername(login.username()).isPresent()) {
            throw new ConflictResponse("Username is already taken");
        }

        User user = new User(
            UUID.randomUUID().toString(),
            login.username(),
            BCrypt.hashpw(login.password(), BCrypt.gensalt())
        );
        authRepository.insertUser(user);

        authService.startSession(ctx, user.id());

        ctx.status(201);
    }

    public void loginUser(Context ctx) {
        Login login = ctx.bodyAsClass(Login.class);

        if (isBlank(login.username()) || isBlank(login.password())) {
            throw new UnauthorizedResponse("Invalid credentials");
        }

        Optional<User> user = authRepository.findUserByUsername(login.username());
        if (user.isEmpty() || !BCrypt.checkpw(login.password(), user.get().passwordHash())) {
            throw new UnauthorizedResponse("Invalid credentials");
        }

        authService.startSession(ctx, user.get().id());
    }

    public void logoutUser(Context ctx) {
        authService.endSession(ctx);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}