package com.inventory_management_system.OODD.repository;

import com.inventory_management_system.OODD.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    Optional<Branch> findByUserId(String userId);
    Optional<Branch> findByRole(String role);
    List<Branch> findAllByRole(String role);
    long countByRole(String role);
}
