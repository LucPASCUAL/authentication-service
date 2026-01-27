package com.lpa.authentication_service.utils;

import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.entity.Privilege;

/**
  * Utility class providing helper methods used across the service layer.<br />
  * This class is not meant to be instantiated.
  */
public final class ServiceUtils {

    private ServiceUtils() {
    }

    /**
     * Common utility methods.
     */
    public static final class Common {

        private Common() {
        }

        public static boolean isIdValid(Long id) {
            return id != null && id > 0;
        }

        public static boolean isNameValid(String name) {
            return name != null && !name.isBlank();
        }
    }

    /**
      * Utility methods specific to {@link Role} service logic.
      */
    public static final class RoleService {

        private RoleService() {
        }

        public static final String SPRING_SECURITY_ROLE_PREFIX = "ROLE_";

        public static void normalizeRoleName(Role role) {
            String nameNormalized = normalizeName(role.getName());
            role.setName(nameNormalized);
        }

        private static String normalizeName(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Role name is null or blank");
            }
            String trimmed = name.trim();
            String normalized = trimmed.replaceAll("\\s+", "_").toUpperCase();
            if (!normalized.startsWith(SPRING_SECURITY_ROLE_PREFIX))
                return SPRING_SECURITY_ROLE_PREFIX + normalized;
            return normalized;
        }
    }


    /**
     * Utility methods specific to {@link Privilege} service logic.
     */
    public static final class PrivilegeService {

        private PrivilegeService() {}

        public static void normalizePrivilegeName(Privilege privilege) {
            String nameNormalized = normalizeName(privilege.getName());
            privilege.setName(nameNormalized);
        }

        public static String normalizeName(String name) {
            if (name == null || name.isBlank())
                throw new IllegalArgumentException("Privilege name is null or blank");
            String trimmed = name.trim();
            return trimmed.replaceAll("\\s+", "_").toUpperCase();
        }
    }
}
