package com.lpa.authentication_service.model.mapper;

import com.lpa.authentication_service.model.dto.role.RoleDto;
import com.lpa.authentication_service.model.dto.role.RoleForUpdatingDto;
import com.lpa.authentication_service.model.dto.role.RoleToCreateDto;
import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.service.RoleService;
import org.mapstruct.*;

import java.util.Map;

/**
  * MapStruct mapper for {@link Role} entity
  *
  */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleMapper {

    /**
      * Convert a {@link Role} entity to {@link RoleDto}
      *
      * @param role {@link Role} entity
      * @return {@link RoleDto}
      */
    RoleDto toDto(Role role);

    /**
      * Convert a {@link RoleToCreateDto} to {@link Role} entity (used in the {@link RoleService#createRole(RoleToCreateDto)} method)<br />
      * Ignore privileges because when cannot convert from a {@link java.util.Set<String>} privileges to a {@link java.util.Set<com.lpa.authentication_service.model.entity.Privilege>}
      *
      * @param roleToCreateDto {@link RoleToCreateDto}
      * @return {@link Role} entity
      */
    @Mapping(target = "privileges", ignore = true)
    Role toEntity(RoleToCreateDto roleToCreateDto);

    /**
      * The method is used to update a {@link Role} entity with {@link RoleForUpdatingDto} DTO (used in the {@link RoleService#updateRolePartially(Map, Long)} method)<br />
      * <ul>
      *     <li>properties null in DTO will be ignored</li>
      *      <li>{@code name} property will only be updated if it's not {@code null} or {@code blank}, using the {@link #isNameValid(String)} condition</li>
      * </ul>
      * We need the named condition because Java Bean Validation is no longer accessible here
      *
      * @param role the {@link Role} to update
      * @param roleForUpdatingDto the {@link RoleForUpdatingDto} used for the update
      */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(
            source = "name",
            target = "name",
            conditionQualifiedByName = "isNameValid")
    void updateEntity(@MappingTarget Role role, RoleForUpdatingDto roleForUpdatingDto);

    /**
      *
      * @param value name property in DTO
      * @return {@code true} if the field can be mapped, otherwise {@code false}
      */
    @Condition
    @Named("isNameValid")
    default boolean isNameValid(String value) {
        return value != null && !value.isBlank();
    }
}
