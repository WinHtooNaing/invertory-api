package com.inventory_management_system.OODD.repository;

import com.inventory_management_system.OODD.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);

    List<Product> findByArrivalQtyLessThan(Integer threshold);

    @Query(
            value = "SELECT COALESCE(SUM((COALESCE(p.arrival_qty, 0) + COALESCE(bp.total_qty, 0)) " +
                    "* COALESCE(p.purchase_price, 0)), 0) " +
                    "FROM products p " +
                    "LEFT JOIN ( " +
                    "  SELECT product_id, SUM(quantity) AS total_qty " +
                    "  FROM branch_products " +
                    "  GROUP BY product_id " +
                    ") bp ON bp.product_id = p.id",
            nativeQuery = true
    )
    BigDecimal sumMainStockValue();
}
