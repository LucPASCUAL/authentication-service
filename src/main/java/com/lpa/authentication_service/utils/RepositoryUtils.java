package com.lpa.authentication_service.utils;

import java.util.Optional;
import java.util.function.Supplier;


/**
 * Utility class providing helper methods used across the repository layer.<br />
 * This class is not meant to be instantiated.
 */
public final class RepositoryUtils {

    private RepositoryUtils() {}

    /**
     * Common utility methods.
     */
    public static final class Common {

        private Common() {}

        /**
         * Returns an {@link Optional} of an entity based on a conditional strategy.<br />
         * This method takes two {@link Supplier}s, one for finding by ID and one for finding by name,
         * and executes only the one corresponding to the {@code isIdValid} flag.<br />
         * <b>Example usage with a JPA repository:</b>
         * <pre>{@code
         * Optional<Privilege> privilege = findByParam(
         *     () -> privilegeRepository.findById(id),
         *     () -> privilegeRepository.findByNameIgnoreCase(name),
         *     isIdValid
         * );
         * }</pre>
         *
         * @param <T> the type of the entity to retrieve
         * @param findById   a {@link Supplier} that provides an {@link Optional} when searching by ID
         * @param findByNameIgnoreCase a {@link Supplier} that provides an {@link Optional} when searching by name
         * @param isIdValid  flag indicating whether to use the ID supplier (true) or the name supplier (false)
         * @return an {@link Optional} containing the found entity, or empty if none found
         */
        public static <T> Optional<T> findByParam(
                Supplier<Optional<T>> findById,
                Supplier<Optional<T>> findByNameIgnoreCase,
                boolean isIdValid
        ) {
            return isIdValid ? findById.get() : findByNameIgnoreCase.get();
        }
    }
}
