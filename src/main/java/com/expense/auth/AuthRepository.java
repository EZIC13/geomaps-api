package com.expense.auth;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

import java.util.Optional;

public class AuthRepository {
    private final Jdbi jdbi;

    public AuthRepository(Jdbi jdbi) {
        this.jdbi = jdbi;
        jdbi.registerRowMapper(ConstructorMapper.factory(User.class));
        jdbi.registerRowMapper(ConstructorMapper.factory(Session.class));
    }

    public void insertUser(User user) {
        jdbi.useHandle(handle -> handle
            .createUpdate("INSERT INTO auth.users (id, username, password_hash) VALUES (:id, :username, :passwordHash)")
            .bind("id", user.id())
            .bind("username", user.username())
            .bind("passwordHash", user.passwordHash())
            .execute()
        );
    }

    public Optional<User> findUserByUsername(String username) {
        return jdbi.withHandle(handle -> handle
            .createQuery("SELECT * FROM auth.users WHERE username = :username")
            .bind("username", username)
            .mapTo(User.class)
            .findOne()
        );
    }

    public Optional<User> findUserById(String id) {
        return jdbi.withHandle(handle -> handle
            .createQuery("SELECT * FROM auth.users WHERE id = :id")
            .bind("id", id)
            .mapTo(User.class)
            .findOne()
        );
    }

    public void insertSession(Session session) {
        jdbi.useHandle(handle -> handle
            .createUpdate("INSERT INTO auth.sessions (id, token_hash, expires_at, user_id) VALUES (:id, :tokenHash, :expiresAt, :userId)")
            .bind("id", session.id())
            .bind("tokenHash", session.tokenHash())
            .bind("expiresAt", session.expiresAt())
            .bind("userId", session.userId())
            .execute()
        );
    }

    public Optional<Session> findActiveSessionByTokenHash(String tokenHash) {
        return jdbi.withHandle(handle -> handle
            .createQuery("SELECT * FROM auth.sessions WHERE token_hash = :tokenHash AND expires_at > NOW()")
            .bind("tokenHash", tokenHash)
            .mapTo(Session.class)
            .findOne()
        );
    }

    public void deleteSessionByTokenHash(String tokenHash) {
        jdbi.useHandle(handle -> handle
            .createUpdate("DELETE FROM auth.sessions WHERE token_hash = :tokenHash")
            .bind("tokenHash", tokenHash)
            .execute()
        );
    }

    public void deleteExpiredSessions() {
        jdbi.useHandle(handle -> handle
            .createUpdate("DELETE FROM auth.sessions WHERE expires_at < NOW()")
            .execute()
        );
    }
}