package com.lpa.authentication_service.controller;

import com.lpa.authentication_service.exception.ResponseBodyIsEmptyException;
import com.lpa.authentication_service.exception.privilege.PrivilegeIsNotUniqueException;
import com.lpa.authentication_service.exception.privilege.PrivilegeNotFoundException;
import com.lpa.authentication_service.model.dto.SuccessRemovalDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeForUpdatingDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeToCreateDto;
import com.lpa.authentication_service.service.PrivilegeService;
import com.lpa.authentication_service.utils.ControllerUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

/**
  * REST controller responsible for managing privilege in the privilege service.<br />
  * Provided endpoints for retrieving, creating, updating and deleting privileges entities.<br />
  * All endpoints are versioned under {@code /api/privilege}.
  */
@RestController
@RequestMapping(path = "/api/privilege", version = "1")
@RequiredArgsConstructor
public class PrivilegeController {

    private final PrivilegeService privilegeService;

    /**
      * Retrieves a privilege by its ID
      *
      * @param id the ID of the privilege
      * @return {@link ResponseEntity} containing the {@link PrivilegeDto} found
      * @throws PrivilegeNotFoundException if no privilege exists with the given ID
      */
    @GetMapping("/{id}")
    public ResponseEntity<PrivilegeDto> getPrivilegeById(@PathVariable Long id) throws PrivilegeNotFoundException {
        PrivilegeDto privilegeDto = privilegeService.getPrivilege(id, null);
        return ResponseEntity.ok(privilegeDto);
    }

    /**
      * Retrieves a privilege using search parameters.<br />
      * Either {@code id} or {@code name} may be provided. If both are present,
      * the service determines the lookup priority
      *
      * @param id optional privilege ID
      * @param name optional privilege name
      * @return {@link ResponseEntity} containing the {@link PrivilegeDto} found
      * @throws PrivilegeNotFoundException if no matching privilege is found
      */
    @GetMapping("/search")
    public ResponseEntity<PrivilegeDto> getPrivilegeByParam(@RequestParam(required = false) Long id,
                                                            @RequestParam(required = false) String name) throws PrivilegeNotFoundException {
        PrivilegeDto privilegeDto = privilegeService.getPrivilege(id, name);
        return ResponseEntity.ok(privilegeDto);
    }

    /**
      * Creates a new privilege.<br />
      * The request body is validated before processing.
      *
      * @param privilegeToCreateDto DTO containing privilege creation data
      * @return {@link ResponseEntity} containing the created {@link PrivilegeDto}
      *         and a {@code Location} header pointing to the new resource
      * @throws PrivilegeIsNotUniqueException if a privilege with the same name already exists
      */
    @PostMapping
    public ResponseEntity<PrivilegeDto> createPrivilege(@Valid @RequestBody PrivilegeToCreateDto privilegeToCreateDto) throws PrivilegeIsNotUniqueException {
        PrivilegeDto privilegeDto = privilegeService.createPrivilege(privilegeToCreateDto);
        URI location = ControllerUtils.getUriForCreatedResource(privilegeDto.id());
        return ResponseEntity.created(location).body(privilegeDto);
    }

    /**
      * Updates an existing privilege.<br />
      *
      * @param privilegeForUpdatingDto the {@link PrivilegeForUpdatingDto} used for the update
      * @param id the ID of the privilege to be updated
      * @return {@link ResponseEntity} containing the updated {@link PrivilegeDto}
      * @throws PrivilegeNotFoundException if the privilege doesn't exist
      */
    @PutMapping("/{id}")
    public ResponseEntity<PrivilegeDto> updatePrivilege(@RequestBody @Valid PrivilegeForUpdatingDto privilegeForUpdatingDto,
                                                        @PathVariable Long id)
            throws PrivilegeNotFoundException  {
        PrivilegeDto privilegeDto = privilegeService.updatePrivilege(privilegeForUpdatingDto, id);
        return ResponseEntity.ok(privilegeDto);
    }

    /**
      * Updates an existing privilege.<br />
      * We use a {@link Map} because we don't want to send a request to the database
      * when the JSON body is empty
      *
      * @param body request body containing fields to use for the update
      * @param id the ID of the privilege to be updated
      * @return {@link ResponseEntity} containing the updated {@link PrivilegeDto}
      * @throws ResponseBodyIsEmptyException if the request body is empty
      * @throws PrivilegeNotFoundException if the privilege doesn't exist
      */
    @PatchMapping("/{id}")
    public ResponseEntity<PrivilegeDto> updatePrivilegePartially(@RequestBody Map<String, Object> body, @PathVariable Long id)
            throws ResponseBodyIsEmptyException, PrivilegeNotFoundException  {
        PrivilegeDto privilegeDto = privilegeService.updatePrivilegePartially(body, id);
        return ResponseEntity.ok(privilegeDto);
    }

    /**
      * Deletes an existing privilege.
      *
      * @param id the ID of the privilege to be deleted
      * @return {@link ResponseEntity} containing the removal confirmation body with {@link SuccessRemovalDto}
      * @throws PrivilegeNotFoundException if the privilege doesn't exist
      */
    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessRemovalDto> deletePrivilege(@PathVariable Long id) throws PrivilegeNotFoundException {
        SuccessRemovalDto successRemovalDto = privilegeService.deletePrivilege(id);
        return ResponseEntity.ok(successRemovalDto);
    }
}
