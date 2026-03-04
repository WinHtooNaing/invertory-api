package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Product;
import com.inventory_management_system.OODD.repository.BranchRepository;
import com.inventory_management_system.OODD.repository.ProductRepository;
import com.inventory_management_system.OODD.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin("http://localhost:3000")
public class DashboardController {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SaleRepository saleRepository;

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        long totalShops = branchRepository.countByRole("BRANCH");
        long totalProducts = productRepository.count();
        BigDecimal remainingStockValue = productRepository.sumMainStockValue();
        BigDecimal totalSoldValue = saleRepository.sumTotalSoldValue();

        return Map.of(
                "totalShops", totalShops,
                "totalProducts", totalProducts,
                "remainingStockValue", remainingStockValue,
                "totalSoldValue", totalSoldValue
        );
    }

    @GetMapping("/daily-sales")
    public List<Map<String, Object>> dailySales(
            @RequestParam(defaultValue = "7") int days
    ) {
        int safeDays = Math.max(days, 1);
        LocalDateTime fromDate = LocalDate.now().minusDays(safeDays - 1).atStartOfDay();

        List<SaleRepository.DailySalesRow> rows =
                saleRepository.findDailySalesSince(fromDate);

        List<Map<String, Object>> result = new ArrayList<>();
        for (SaleRepository.DailySalesRow row : rows) {
            result.add(Map.of(
                    "saleDate", row.getSaleDate(),
                    "totalValue", row.getTotalValue()
            ));
        }
        return result;
    }

    @GetMapping("/branch-daily-sales")
    public List<Map<String, Object>> branchDailySales(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(required = false) Long branchId
    ) {
        int safeDays = Math.max(days, 1);
        LocalDateTime fromDate = LocalDate.now().minusDays(safeDays - 1).atStartOfDay();

        List<SaleRepository.BranchDailySalesRow> rows;
        if (branchId == null) {
            rows = saleRepository.findBranchDailySalesSince(fromDate);
        } else {
            rows = saleRepository.findBranchDailySalesByBranchIdSince(branchId, fromDate);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (SaleRepository.BranchDailySalesRow row : rows) {
            result.add(Map.of(
                    "branchId", row.getBranchId(),
                    "branchName", row.getBranchName(),
                    "saleDate", row.getSaleDate(),
                    "totalValue", row.getTotalValue()
            ));
        }
        return result;
    }

    @GetMapping("/shop-performance")
    public List<Map<String, Object>> shopPerformance(
            @RequestParam(defaultValue = "30") int days
    ) {
        int safeDays = Math.max(days, 1);
        LocalDateTime fromDate = LocalDate.now().minusDays(safeDays - 1).atStartOfDay();

        List<SaleRepository.ShopPerformanceRow> rows =
                saleRepository.findShopPerformanceSince(fromDate);

        List<Map<String, Object>> result = new ArrayList<>();
        for (SaleRepository.ShopPerformanceRow row : rows) {
            result.add(Map.of(
                    "branchId", row.getBranchId(),
                    "branchName", row.getBranchName(),
                    "totalValue", row.getTotalValue()
            ));
        }
        return result;
    }

    @GetMapping("/low-stock")
    public List<Map<String, Object>> lowStock(
            @RequestParam(defaultValue = "5") int threshold
    ) {
        int safeThreshold = Math.max(threshold, 0);
        List<Product> products = productRepository.findByArrivalQtyLessThan(safeThreshold);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Product p : products) {
            result.add(Map.of(
                    "productId", p.getId(),
                    "productName", p.getName(),
                    "arrivalQty", p.getArrivalQty(),
                    "purchasePrice", p.getPurchasePrice(),
                    "salePrice", p.getSalePrice()
            ));
        }
        return result;
    }

    @GetMapping("/top-products")
    public List<Map<String, Object>> topProducts(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "5") int limit
    ) {
        int safeDays = Math.max(days, 1);
        int safeLimit = Math.max(limit, 1);
        LocalDateTime fromDate = LocalDate.now().minusDays(safeDays - 1).atStartOfDay();

        List<SaleRepository.TopProductRow> rows =
                saleRepository.findTopProductsSince(fromDate, safeLimit);

        List<Map<String, Object>> result = new ArrayList<>();
        for (SaleRepository.TopProductRow row : rows) {
            result.add(Map.of(
                    "productId", row.getProductId(),
                    "productName", row.getProductName(),
                    "totalQty", row.getTotalQty(),
                    "totalValue", row.getTotalValue()
            ));
        }
        return result;
    }
}
