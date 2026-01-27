package com.lpa.authentication_service.model.mapper;

import com.lpa.authentication_service.controller.PrivilegeController;
import com.lpa.authentication_service.service.PrivilegeService;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeForUpdatingDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeToCreateDto;
import com.lpa.authentication_service.model.entity.Privilege;
import org.mapstruct.*;

import java.util.Map;

/**
  * MapStruct mapper for {@link Privilege} entity
  *
  */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PrivilegeMapper {
    /**
      * Convert a {@link Privilege} entity to {@link PrivilegeDto}
      *
      * @param privilege {@link Privilege} entity
      * @return {@link PrivilegeDto}
      */
    PrivilegeDto toDto(Privilege privilege);

    /**
      * Convert a {@link PrivilegeToCreateDto} to {@link Privilege} entity (used in the {@link PrivilegeController#createPrivilege(PrivilegeToCreateDto)} method)
      *
      * @param privilegeToCreateDto {@link PrivilegeToCreateDto}
      * @return {@link Privilege} entity
      */
    Privilege toEntity(PrivilegeToCreateDto privilegeToCreateDto);

    /**
      * The method is used to update a {@link Privilege} entity with {@link PrivilegeForUpdatingDto} DTO (used in the {@link PrivilegeService#updatePrivilegePartially(Map, Long)} method)<br />
      * <ul>
      *     <li>properties null in DTO will be ignored</li>
      *      <li>{@code name} property will only be updated if it's not {@code null} or {@code blank}, using the {@link #isNameValid(String)} condition</li>
      * </ul>
      * We need the named condition because Java Bean Validation is no longer accessible here
      *
      * @param privilege the {@link Privilege} to update
      * @param privilegeForUpdatingDto the {@link PrivilegeForUpdatingDto} used for the update
      */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(
            source = "name",
            target = "name",
            conditionQualifiedByName = "isNameValid")
    void updateEntity(@MappingTarget Privilege privilege, PrivilegeForUpdatingDto privilegeForUpdatingDto);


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
