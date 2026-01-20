package com.lpa.authentication_service.repository;

import com.lpa.authentication_service.model.entity.Privilege;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PrivilegeRepository extends JpaRepository<Privilege, Long> {

    Optional<Privilege> findByNameIgnoreCase(String name);

}
