package com.lpa.authentication_service.service;

import com.lpa.authentication_service.exception.ResponseBodyIsEmptyException;
import com.lpa.authentication_service.exception.privilege.PrivilegeAlreadyAssociatedException;
import com.lpa.authentication_service.exception.privilege.PrivilegeNotFoundException;
import com.lpa.authentication_service.exception.role.RoleIsNotUniqueException;
import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.model.dto.SuccessRemovalDto;
import com.lpa.authentication_service.model.dto.role.PrivilegesToAssociate;
import com.lpa.authentication_service.model.dto.role.RoleDto;
import com.lpa.authentication_service.model.dto.role.RoleForUpdatingDto;
import com.lpa.authentication_service.model.dto.role.RoleToCreateDto;
import com.lpa.authentication_service.model.entity.Privilege;
import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.mapper.RoleMapper;
import com.lpa.authentication_service.repository.PrivilegeRepository;
import com.lpa.authentication_service.repository.RoleRepository;
import com.lpa.authentication_service.utils.JsonUtils;
import com.lpa.authentication_service.utils.RepositoryUtils;
import com.lpa.authentication_service.utils.ServiceUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
  * Service layer responsible for managing {@link Role} entities. <br />
  * This service provides operations to:
  * <ul>
  *     <li>Retrieve a role by id or name</li>
  *     <li>Create a new role</li>
  *     <li>Update an existing role</li>
  *     <li>Delete an existing role</li>
  * </ul>
  * It handles business rules and maps entities to DTOs.
  *
  */
@RequiredArgsConstructor
@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final RoleMapper roleMapper;

    /**
      * Retrieves a role by its identifier or its name.
      *
      * @param id   the role id (optional, must be positive)
      * @param name the privilege name (optional, must not be blank)
      * @return the role found as a {@link RoleDto}
      * @throws IllegalArgumentException   if neither id nor name is provided
      * @throws RoleNotFoundException if no privilege matches the given criteria
      */
    public RoleDto getRole(Long id, String name) throws RoleNotFoundException {
        boolean isIdValid = ServiceUtils.Common.isIdValid(id);
        boolean isNameValid = ServiceUtils.Common.isNameValid(name);
        if (!isIdValid && !isNameValid)
            throw new IllegalArgumentException("Either id or name must be provided");
        Role roleTargetted = getRoleByParam(id, name, isIdValid);
        return roleMapper.toDto(roleTargetted);
    }

    /**
      * Creates a new role
      *
      * @param roleToCreateDto DTO containing the date needed to create a new role
      * @return the created role as {@link RoleDto}
      * @throws RoleIsNotUniqueException if a role with the same name already exists
      */
    public RoleDto createRole(RoleToCreateDto roleToCreateDto) throws RoleIsNotUniqueException, PrivilegeNotFoundException {
        Role role;
        Set<Privilege> privilegesToAssociate = getPrivileges(roleToCreateDto.privileges());
        try {
            role = roleMapper.toEntity(roleToCreateDto);
            ServiceUtils.RoleService.normalizeRoleName(role);
            privilegesToAssociate.forEach(role::addPrivilege);
            roleRepository.save(role);

        } catch (DataIntegrityViolationException _) {
            throw new RoleIsNotUniqueException(roleToCreateDto.name());
        }
        return roleMapper.toDto(role);
    }


    /**
      * Updates an existing role. <br />
      * Only the fields present in the request body will be updated.
      *
      * @param roleForUpdatingDto the {@link RoleForUpdatingDto} used for the update
      * @param id   the id of the {@link Role} entity to update
      * @return the updated role as a {@link RoleDto}
      * @throws RoleNotFoundException   if the role doesn't exist
      */
    public RoleDto updateRole(RoleForUpdatingDto roleForUpdatingDto, Long id) throws RoleNotFoundException {
        Role roleTargetted = roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
        roleMapper.updateEntity(roleTargetted, roleForUpdatingDto);
        ServiceUtils.RoleService.normalizeRoleName(roleTargetted);
        roleRepository.save(roleTargetted);
        return roleMapper.toDto(roleTargetted);
    }

    /**
     * Updates an existing role partially. <br />
     * Only the fields present in the request body will be updated.
     *
     * @param body a map representing the JSON request body
     * @param id   the id of the {@link Role} entity to update
     * @return the updated role as a {@link RoleDto}
     * @throws ResponseBodyIsEmptyException if the request body is empty
     * @throws RoleNotFoundException   if the role doesn't exist
     */
    public RoleDto updateRolePartially(Map<String, Object> body, Long id) throws ResponseBodyIsEmptyException, RoleNotFoundException {
        if (body.isEmpty())
            throw new ResponseBodyIsEmptyException();
        Role roleTargetted = roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
        RoleForUpdatingDto roleForUpdatingDto = JsonUtils.convertBodyToObject(body, RoleForUpdatingDto.class);
        roleMapper.updateEntity(roleTargetted, roleForUpdatingDto);
        ServiceUtils.RoleService.normalizeRoleName(roleTargetted);
        roleRepository.save(roleTargetted);
        return roleMapper.toDto(roleTargetted);
    }

    /**
      * Deletes an existing role. <br />
      *
      * @param id   the id of the role to be deleted
      * @return removal confirmation body with {@link SuccessRemovalDto}
      * @throws RoleNotFoundException   if the role doesn't exist
      */
    public SuccessRemovalDto deleteRole(Long id) throws RoleNotFoundException {
        Role roleTargetted = roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id));
        roleRepository.delete(roleTargetted);
        return SuccessRemovalDto.of(id);
    }

    @Transactional
    public RoleDto addPrivileges(PrivilegesToAssociate privilegesToAssociate, Long id) throws RoleNotFoundException,
            PrivilegeNotFoundException, PrivilegeAlreadyAssociatedException {
        Role roleTargetted = getRoleByParam(id, null, true);
        Set<Privilege> privileges = getPrivileges(privilegesToAssociate.privileges());
        privileges.removeIf(privilegeToAssociate -> roleTargetted.getPrivileges().stream()
                .anyMatch(privilege -> privilege.getName().equals(privilegeToAssociate.getName()))
        );
        if (privileges.isEmpty())
            throw new PrivilegeAlreadyAssociatedException();
        privileges.forEach(roleTargetted::addPrivilege);
        return roleMapper.toDto(roleTargetted);
    }

    /**
      * Retrieves a {@link Role} entity by its ID or name.
      * This method delegates the lookup to {@link RepositoryUtils.Common#findByParam(Supplier, Supplier, boolean)}
      * and throws a {@link RoleNotFoundException} if the entity isn't found.<br />
      * <b>Example usage:</b>
      * <pre>{@code
      * Role role = getRoleByParam(id, name, isIdValid);
      * }</pre>
      *
      * @param id the ID of the role to retrieve; can be {@code null} if searching by name
      * @param name the name of the role to retrieve; can be {@code null} if searching by ID
      * @param isIdValid flag indicating whether the lookup should be performed by ID ({@code true}) or by name ({@code false})
      * @return the {@link Role} entity found
      * @throws RoleNotFoundException if no role matching the given ID or name exists
      */
    private Role getRoleByParam(Long id, String name, boolean isIdValid) throws RoleNotFoundException {
        return RepositoryUtils.Common.findByParam(
                () -> roleRepository.findById(id),
                () -> roleRepository.findByNameIgnoreCase(name),
                isIdValid
        ).orElseThrow(() -> isIdValid
                ? new RoleNotFoundException(id)
                : new RoleNotFoundException(name)
        );
    }

    /**
      * Find {@link Privilege} entities to associate with the {@link Role} entity
      *
      * @param privilegeNames a {@link Set} of privilege names to find
      * @return a {@link Set} of {@link Privilege} entities found, an empty {@link Set} otherwise
      */
    private Set<Privilege> getPrivileges(Set<String> privilegeNames) throws PrivilegeNotFoundException {
        if (privilegeNames == null || privilegeNames.isEmpty())
            return Set.of();
        Set<String> privilegesNamesNormalized = privilegeNames.stream()
                .map(ServiceUtils.PrivilegeService::normalizeName)
                .collect(Collectors.toSet());
        Set<Privilege> privilegesFound = privilegeRepository.findAllByNameIn(privilegesNamesNormalized);
        privilegesNamesNormalized.removeIf(privilege -> privilegesFound.stream()
                .anyMatch(privilegeFound -> privilegeFound.getName().equals(privilege))
        );
        if (!privilegesNamesNormalized.isEmpty())
            throw new PrivilegeNotFoundException(privilegesNamesNormalized);
        return privilegesFound;
    }
}
