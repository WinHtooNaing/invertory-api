package com.inventory_management_system.OODD.repository;

import com.inventory_management_system.OODD.model.BranchProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchProductRepository extends JpaRepository<BranchProduct, Long> {

    Optional<BranchProduct> findByBranchIdAndProductId(Long branchId, Long productId);

    List<BranchProduct> findByBranchId(Long branchId);

    boolean existsByProductId(Long productId);
}
