package com.expense.auth;

import io.javalin.http.Context;
import io.javalin.http.Cookie;
import io.javalin.http.SameSite;
import io.javalin.http.UnauthorizedResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private static final Duration SESSION_LENGTH = Duration.ofHours(8);

    private final AuthRepository authRepository;
    private final String cookieName;
    private final boolean secureCookies;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(AuthRepository authRepository, String cookieName, boolean secureCookies) {
        this.authRepository = authRepository;
        this.cookieName = cookieName;
        this.secureCookies = secureCookies;
    }

    public String requireUserId(Context ctx) {
        String token = ctx.cookie(cookieName);
        if (token == null) {
            throw unauthorized(ctx);
        }

        Optional<Session> session = authRepository.findActiveSessionByTokenHash(hashToken(token));
        if (session.isEmpty()) {
            throw unauthorized(ctx);
        }

        return session.get().userId();
    }

    public void startSession(Context ctx, String userId) {
        authRepository.deleteExpiredSessions();

        String sessionToken = generateToken();

        Session session = new Session(
            UUID.randomUUID().toString(),
            hashToken(sessionToken),
            Instant.now().plus(SESSION_LENGTH),
            userId
        );
        authRepository.insertSession(session);

        Cookie cookie = new Cookie(
            cookieName,
            sessionToken,
            "/",                                 // path: sent with every request
            (int) SESSION_LENGTH.toSeconds(),    // maxAge
            secureCookies,                       // secure: HTTPS only (off in dev)
            true,                                // httpOnly: JavaScript can't read it
            null,                                // domain: none = only the host that set it
            SameSite.LAX
        );
        ctx.cookie(cookie);
    }

    public void endSession(Context ctx) {
        String token = ctx.cookie(cookieName);
        if (token != null) {
            authRepository.deleteSessionByTokenHash(hashToken(token));
        }
        clearCookie(ctx);
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private UnauthorizedResponse unauthorized(Context ctx) {
        clearCookie(ctx);
        return new UnauthorizedResponse();
    }

    private void clearCookie(Context ctx) {
        ctx.cookie(new Cookie(cookieName, "", "/", 0, secureCookies, true, null, SameSite.LAX));
    }
}