package com.lpa.authentication_service.service;

import com.lpa.authentication_service.exception.ResponseBodyIsEmptyException;
import com.lpa.authentication_service.exception.privilege.PrivilegeIsNotUniqueException;
import com.lpa.authentication_service.exception.privilege.PrivilegeNotFoundException;
import com.lpa.authentication_service.model.dto.SuccessRemovalDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeForUpdatingDto;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeToCreateDto;
import com.lpa.authentication_service.model.entity.Privilege;
import com.lpa.authentication_service.model.mapper.PrivilegeMapper;
import com.lpa.authentication_service.repository.PrivilegeRepository;
import com.lpa.authentication_service.utils.JsonUtils;
import com.lpa.authentication_service.utils.RepositoryUtils;
import com.lpa.authentication_service.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Supplier;

/**
  * Service layer responsible for managing {@link Privilege} entities. <br />
  * This service provides operations to:
  * <ul>
  *     <li>Retrieve a privilege by id or name</li>
  *     <li>Create a new privilege</li>
  *     <li>Update an existing privilege</li>
  *     <li>Delete an existing privilege</li>
  * </ul>
  * It handles business rules and maps entities to DTOs.
  *
  */
@RequiredArgsConstructor
@Service
public class PrivilegeService {

    private final PrivilegeRepository privilegeRepository;
    private final PrivilegeMapper privilegeMapper;

    /**
      * Retrieves a privilege by its identifier or its name.
      *
      * @param id   the privilege id (optional, must be positive)
      * @param name the privilege name (optional, must not be blank)
      * @return the privilege found as a {@link PrivilegeDto}
      * @throws IllegalArgumentException   if neither id nor name is provided
      * @throws PrivilegeNotFoundException if no privilege matches the given criteria
      */
    public PrivilegeDto getPrivilege(Long id, String name) throws PrivilegeNotFoundException {
        boolean isIdValid = ServiceUtils.Common.isIdValid(id);
        boolean isNameValid = ServiceUtils.Common.isNameValid(name);
        if (!isIdValid && !isNameValid)
            throw new IllegalArgumentException("either id or name must be provided");
        Privilege privilegeTargetted = getPrivilegeByParam(id, name, isIdValid);
        return privilegeMapper.toDto(privilegeTargetted);
    }

    /**
      * Creates a new privilege.
      *
      * @param privilegeToCreateDto DTO containing the data needed to create a new privilege
      * @return the created privilege as a {@link PrivilegeDto}
      * @throws PrivilegeIsNotUniqueException if a privilege with the same name already exists
      */
    public PrivilegeDto createPrivilege(PrivilegeToCreateDto privilegeToCreateDto)
            throws PrivilegeIsNotUniqueException {

        Privilege privilege;
        try {
            privilege = privilegeMapper.toEntity(privilegeToCreateDto);
            ServiceUtils.PrivilegeService.normalizePrivilegeName(privilege);
            privilegeRepository.save(privilege);

        } catch (DataIntegrityViolationException _) {
            throw new PrivilegeIsNotUniqueException(privilegeToCreateDto.name());
        }
        return privilegeMapper.toDto(privilege);
    }

    /**
     * Updates an existing privilege partially. <br />
     * Only the fields present in the request body will be updated.
     *
     * @param privilegeForUpdatingDto a {@link PrivilegeForUpdatingDto} used for the update
     * @param id   the id of the {@link Privilege} entity to update partially
     * @return the updated privilege as a {@link PrivilegeDto}
     * @throws PrivilegeNotFoundException   if the privilege doesn't exist
     */
    public PrivilegeDto updatePrivilege(PrivilegeForUpdatingDto privilegeForUpdatingDto, Long id) throws PrivilegeNotFoundException {
        Privilege privilegeTargetted = privilegeRepository.findById(id)
                .orElseThrow(() -> new PrivilegeNotFoundException(id));
        privilegeMapper.updateEntity(privilegeTargetted, privilegeForUpdatingDto);
        ServiceUtils.PrivilegeService.normalizePrivilegeName(privilegeTargetted);
        privilegeRepository.save(privilegeTargetted);
        return privilegeMapper.toDto(privilegeTargetted);
    }

    /**
      * Updates an existing privilege partially. <br />
      * Only the fields present in the request body will be updated.
      *
      * @param body a map representing the JSON request body
      * @param id   the id of the {@link Privilege} entity to update
      * @return the updated privilege as a {@link PrivilegeDto}
      * @throws ResponseBodyIsEmptyException if the request body is empty
      * @throws PrivilegeNotFoundException   if the privilege doesn't exist
      */
    public PrivilegeDto updatePrivilegePartially(Map<String, Object> body, Long id)
            throws ResponseBodyIsEmptyException, PrivilegeNotFoundException {
        if (body.isEmpty())
            throw new ResponseBodyIsEmptyException();
        Privilege privilegeTargetted = privilegeRepository.findById(id)
                .orElseThrow(() -> new PrivilegeNotFoundException(id));
        PrivilegeForUpdatingDto privilegeForUpdatingDto = JsonUtils.convertBodyToObject(body, PrivilegeForUpdatingDto.class);
        privilegeMapper.updateEntity(privilegeTargetted, privilegeForUpdatingDto);
        ServiceUtils.PrivilegeService.normalizePrivilegeName(privilegeTargetted);
        privilegeRepository.save(privilegeTargetted);
        return privilegeMapper.toDto(privilegeTargetted);
    }

    /**
      * Deletes an existing privilege. <br />
      *
      * @param id   the id of the privilege to be deleted
      * @return the removal confirmation body through {@link SuccessRemovalDto}
      * @throws PrivilegeNotFoundException   if the privilege doesn't exist
      */
    public SuccessRemovalDto deletePrivilege(Long id) throws PrivilegeNotFoundException {
        Privilege privilegeTargetted = privilegeRepository.findById(id)
                .orElseThrow(() -> new PrivilegeNotFoundException(id));
        privilegeRepository.delete(privilegeTargetted);
        return SuccessRemovalDto.of(id);
    }

    /**
      * Retrieves a {@link Privilege} entity by its ID or name.
      * This method delegates the lookup to {@link RepositoryUtils.Common#findByParam(Supplier, Supplier, boolean)}
      * and throws a {@link PrivilegeNotFoundException} if the entity isn't found.<br />
      * <b>Example usage:</b>
      * <pre>{@code
      * Privilege privilege = getPrivilegeByParam(id, name, isIdValid);
      * }</pre>
      *
      * @param id the ID of the privilege to retrieve; can be {@code null} if searching by name
      * @param name the name of the privilege to retrieve; can be {@code null} if searching by ID
      * @param isIdValid flag indicating whether the lookup should be performed by ID ({@code true}) or by name ({@code false})
      * @return the {@link Privilege} entity found
      * @throws PrivilegeNotFoundException if no privilege matching the given ID or name exists
      */
    private Privilege getPrivilegeByParam(Long id, String name, boolean isIdValid) throws PrivilegeNotFoundException {
        return RepositoryUtils.Common.findByParam(
                () -> privilegeRepository.findById(id),
                () -> privilegeRepository.findByNameIgnoreCase(name),
                isIdValid
        ).orElseThrow(() -> isIdValid
                ? new PrivilegeNotFoundException(id)
                : new PrivilegeNotFoundException(name)
        );
    }
}
