package com.septeo.ulyses.technical.test.config;

/**
 * Application security roles.
 *
 * <p>Centralizes the role names so they are declared once and reused across the
 * security configuration. Spring Security prepends {@code "ROLE_"} to the name, so
 * {@code Role.ADMIN.name()} ("ADMIN") maps to the authority {@code ROLE_ADMIN}.
 */
public enum Role {
    ADMIN
}
