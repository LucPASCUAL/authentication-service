package com.lpa.authentication_service.model.constants;

import com.lpa.authentication_service.controller.RoleController;

import java.util.Map;

/**
  * Class for entity column names used across the application.<br />
  * This class centralizes the names of database columns to avoid hard-coded
  * strings throughout the codebase, reducing the risk of typos and making
  * refactoring easier.
  * <b>Usage examples:</b> <br />
  * In {@link Role}:
  *<pre><code>
  * Column(name = EntityColumn.Role.NAME)
  * private String name;
  *</code></pre>
  *
  * In {@link RoleController#updateRole(Map, Long)} method to prevent sending empty JSON
  * which could result in unnecessary queries to database.
  *<pre><code>
  * if (body.containsKey(EntityColumn.Role.DESCRIPTION)) { ... }
  * </code></pre>
  *
  * This class is not meant to be instantiated or extended.
  *
  */
public final class EntityColumn {

    private EntityColumn() {}

    public static final class Common {
        public static final String CREATED_AT = "created_at";
        public static final String UPDATED_AT = "updated_at";
    }

    public static final class User {
        public static final String USERNAME = "username";
        public static final String PASSWORD = "password";
    }

    public static final class Role {
        public static final String NAME = "name";
        public static final String DESCRIPTION = "description";
    }

    public static final class Privilege {
        public static final String NAME = "name";
        public static final String DESCRIPTION = "description";
    }
}
