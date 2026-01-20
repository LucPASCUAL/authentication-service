package com.lpa.authentication_service.utils;

/**
  * Utility class for role name normalization.<br />
  * This class provides helper methods to normalize role names
  * according to Spring Security conventions.<br />
  * Normalization rules:
  * <ul>
  *   <li>Trims leading and trailing spaces</li>
  *   <li>Replaces one or more whitespace characters with underscores</li>
  *   <li>Converts the name to uppercase</li>
  *   <li>Ensures the {@code ROLE_} prefix is present</li>
  * </ul>
  * Example:
  * <pre><code>
  * normalizeName("admin user") -> "ROLE_ADMIN_USER"
  * </code</pre>
  */
public class RoleUtils {

    public static final String SPRING_SECURITY_ROLE_PREFIX = "ROLE_";

    public static String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Role name is null or blank");
        }
        String trimmed = name.trim();
        String normalized = trimmed.replaceAll("\\s+", "_").toUpperCase();
        if (!normalized.startsWith(SPRING_SECURITY_ROLE_PREFIX)) {
            return SPRING_SECURITY_ROLE_PREFIX + normalized;
        }
        return normalized;
    }
}
