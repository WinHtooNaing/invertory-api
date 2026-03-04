package com.inventory_management_system.OODD.repository;

import com.inventory_management_system.OODD.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    // Branch sales history
    List<Sale> findByBranchId(Long branchId);

    // Product sales history
    List<Sale> findByProductId(Long productId);

    boolean existsByProductId(Long productId);

    @Query(value = "SELECT COALESCE(SUM(total_price), 0) FROM sales", nativeQuery = true)
    BigDecimal sumTotalSoldValue();

    interface DailySalesRow {
        java.time.LocalDate getSaleDate();
        BigDecimal getTotalValue();
    }

    interface BranchDailySalesRow {
        Long getBranchId();
        String getBranchName();
        java.time.LocalDate getSaleDate();
        BigDecimal getTotalValue();
    }

    @Query(
            value = "SELECT DATE(sale_date) AS saleDate, SUM(total_price) AS totalValue " +
                    "FROM sales " +
                    "WHERE sale_date >= :fromDate " +
                    "GROUP BY DATE(sale_date) " +
                    "ORDER BY DATE(sale_date)",
            nativeQuery = true
    )
    List<DailySalesRow> findDailySalesSince(@Param("fromDate") LocalDateTime fromDate);

    @Query(
            value = "SELECT b.id AS branchId, b.name AS branchName, DATE(s.sale_date) AS saleDate, " +
                    "SUM(s.total_price) AS totalValue " +
                    "FROM sales s " +
                    "JOIN branches b ON s.branch_id = b.id " +
                    "WHERE s.sale_date >= :fromDate " +
                    "GROUP BY b.id, b.name, DATE(s.sale_date) " +
                    "ORDER BY DATE(s.sale_date), b.id",
            nativeQuery = true
    )
    List<BranchDailySalesRow> findBranchDailySalesSince(@Param("fromDate") LocalDateTime fromDate);

    @Query(
            value = "SELECT b.id AS branchId, b.name AS branchName, DATE(s.sale_date) AS saleDate, " +
                    "SUM(s.total_price) AS totalValue " +
                    "FROM sales s " +
                    "JOIN branches b ON s.branch_id = b.id " +
                    "WHERE s.sale_date >= :fromDate AND s.branch_id = :branchId " +
                    "GROUP BY b.id, b.name, DATE(s.sale_date) " +
                    "ORDER BY DATE(s.sale_date)",
            nativeQuery = true
    )
    List<BranchDailySalesRow> findBranchDailySalesByBranchIdSince(
            @Param("branchId") Long branchId,
            @Param("fromDate") LocalDateTime fromDate
    );

    interface ShopPerformanceRow {
        Long getBranchId();
        String getBranchName();
        BigDecimal getTotalValue();
    }

    @Query(
            value = "SELECT b.id AS branchId, b.name AS branchName, SUM(s.total_price) AS totalValue " +
                    "FROM sales s " +
                    "JOIN branches b ON s.branch_id = b.id " +
                    "WHERE s.sale_date >= :fromDate " +
                    "GROUP BY b.id, b.name " +
                    "ORDER BY totalValue DESC",
            nativeQuery = true
    )
    List<ShopPerformanceRow> findShopPerformanceSince(@Param("fromDate") LocalDateTime fromDate);

    interface TopProductRow {
        Long getProductId();
        String getProductName();
        Integer getTotalQty();
        BigDecimal getTotalValue();
    }

    interface BranchDailyProductRow {
        Long getProductId();
        String getProductName();
        Integer getTotalQty();
        BigDecimal getTotalValue();
        BigDecimal getSalePrice();
    }

    @Query(
            value = "SELECT p.id AS productId, p.name AS productName, " +
                    "SUM(s.quantity) AS totalQty, SUM(s.total_price) AS totalValue " +
                    "FROM sales s " +
                    "JOIN products p ON s.product_id = p.id " +
                    "WHERE s.sale_date >= :fromDate " +
                    "GROUP BY p.id, p.name " +
                    "ORDER BY totalQty DESC " +
                    "LIMIT :limit",
            nativeQuery = true
    )
    List<TopProductRow> findTopProductsSince(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("limit") int limit
    );

    @Query(
            value = "SELECT p.id AS productId, p.name AS productName, " +
                    "SUM(s.quantity) AS totalQty, SUM(s.total_price) AS totalValue, " +
                    "MAX(s.sale_price) AS salePrice " +
                    "FROM sales s " +
                    "JOIN products p ON s.product_id = p.id " +
                    "WHERE s.branch_id = :branchId " +
                    "AND s.sale_date >= :startDateTime " +
                    "AND s.sale_date < :endDateTime " +
                    "GROUP BY p.id, p.name " +
                    "ORDER BY totalQty DESC",
            nativeQuery = true
    )
    List<BranchDailyProductRow> findBranchDailyProductSales(
            @Param("branchId") Long branchId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
}
