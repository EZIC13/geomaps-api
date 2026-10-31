package com.expense.auth;

import java.time.Instant;

public record Session(String id, String tokenHash, Instant expiresAt, String userId) {}
