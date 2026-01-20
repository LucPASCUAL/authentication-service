package com.lpa.authentication_service.utils;

import com.lpa.authentication_service.model.entity.Role;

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

        public static void normalizeRoleName(Role role) {
            String nameNormalized = RoleUtils.normalizeName(role.getName());
            role.setName(nameNormalized);
        }
    }
}
