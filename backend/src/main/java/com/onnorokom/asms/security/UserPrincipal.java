package com.onnorokom.asms.security;

/**
 * Lightweight representation of the authenticated user, extracted from the JWT
 * and stored as the principal in the SecurityContext. Avoids a DB round-trip
 * on every request.
 */
public record UserPrincipal(Long id, String email, String role) {
}
