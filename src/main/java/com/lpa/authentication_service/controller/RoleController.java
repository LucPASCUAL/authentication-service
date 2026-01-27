package com.lpa.authentication_service.controller;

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
import com.lpa.authentication_service.service.RoleService;
import com.lpa.authentication_service.utils.ControllerUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

/**
  * REST controller responsible for managing roles in the authentication service.<br />
  * Provides endpoints for retrieving, creating, updating and deleting roles entities.<br />
  * All endpoints are versioned under {@code /api/role}.
  */
@RestController
@RequestMapping(path = "/api/role", version = "1")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
      * Retrieves a role by its ID
      *
      * @param id the unique ID of the role
      * @return {@link ResponseEntity} containing the {@link RoleDto} found
      * @throws RoleNotFoundException if no role exists with the given ID
      */
    @GetMapping("/{id}")
    public ResponseEntity<RoleDto> getRoleById(@PathVariable Long id) throws RoleNotFoundException {
        RoleDto roleDto = roleService.getRole(id, null);
        return ResponseEntity.ok(roleDto);
    }

    /**
      * Retrieves a role using search parameters.<br />
      * Either {@code id} or {@code name} may be provided. If both are present,
      * the service determines the lookup priority.
      *
      * @param id   optional role ID
      * @param name optional role name
      * @return {@link ResponseEntity} containing the {@link RoleDto} found
      * @throws RoleNotFoundException if no matching role is found
      */
    @GetMapping("/search")
    public ResponseEntity<RoleDto> getRoleByParam(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String name) throws RoleNotFoundException {
        RoleDto roleDto = roleService.getRole(id, name);
        return ResponseEntity.ok(roleDto);
    }

    /**
      * Creates a new role.<br />
      * The request body is validated before processing.
      *
      * @param roleToCreateDto DTO containing role creation data
      * @return {@link ResponseEntity} containing the created {@link RoleDto}
      *         and a {@code Location} header pointing to the new resource
      * @throws RoleIsNotUniqueException if a role with the same name already exists
      */
    @PostMapping
    public ResponseEntity<RoleDto> createRole(
            @Valid @RequestBody RoleToCreateDto roleToCreateDto) throws RoleIsNotUniqueException, PrivilegeNotFoundException {
        RoleDto roleDto = roleService.createRole(roleToCreateDto);
        URI location = ControllerUtils.getUriForCreatedResource(roleDto.id());
        return ResponseEntity.created(location).body(roleDto);
    }

    /**
     * Updates an existing role.<br />
     * We use a {@link Map} because we don't want to send a request to the database
     * when the JSON body is empty
     *
     * @param roleForUpdatingDto the {@link RoleForUpdatingDto} used for the update
     * @param id   the ID of the role to be updated
     * @return {@link ResponseEntity} containing the updated {@link RoleDto}
     * @throws RoleNotFoundException  if the role doesn't exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<RoleDto> updateRole(@RequestBody @Valid RoleForUpdatingDto roleForUpdatingDto, @PathVariable Long id)
            throws RoleNotFoundException {
        RoleDto roleDto = roleService.updateRole(roleForUpdatingDto, id);
        return ResponseEntity.ok(roleDto);
    }

    /**
     * Updates an existing role.<br />
     * We use a {@link Map} because we don't want to send a request to the database
     * when the JSON body is empty
     *
     * @param body request body containing fields to use for the update
     * @param id   the ID of the role to be partially updated
     * @return {@link ResponseEntity} containing the updated {@link RoleDto}
     * @throws ResponseBodyIsEmptyException if the request body is empty
     * @throws RoleNotFoundException        if the role doesn't exist
     */
    @PatchMapping("/{id}")
    public ResponseEntity<RoleDto> updateRolePartially(@RequestBody Map<String, Object> body, @PathVariable Long id)
            throws ResponseBodyIsEmptyException, RoleNotFoundException {
        RoleDto roleDto = roleService.updateRolePartially(body, id);
        return ResponseEntity.ok(roleDto);
    }


    /**
      * Deletes an existing role.
      *
      * @param id the ID of the role to be deleted
      * @return {@link ResponseEntity} containing the removal confirmation body with {@link SuccessRemovalDto}
      * @throws RoleNotFoundException if the role doesn't exist
      */
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessRemovalDto> deleteRole(@PathVariable Long id)
            throws RoleNotFoundException {
        SuccessRemovalDto successRemovalDto = roleService.deleteRole(id);
        return ResponseEntity.ok(successRemovalDto);
    }

    @PatchMapping("/{id}/privileges")
    public ResponseEntity<RoleDto> addPrivileges(@PathVariable Long id,
                                                 @RequestBody @Valid PrivilegesToAssociate privilegesToAssociateDto)
            throws RoleNotFoundException, PrivilegeNotFoundException, PrivilegeAlreadyAssociatedException {
        RoleDto roleDto = roleService.addPrivileges(privilegesToAssociateDto, id);
        return ResponseEntity.ok(roleDto);
    }
}
