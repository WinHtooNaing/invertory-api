package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.repository.BranchRepository;
import com.inventory_management_system.OODD.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/branch-report")
@CrossOrigin("http://localhost:3000")
public class BranchReportController {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private SaleRepository saleRepository;

    @GetMapping("/{branchId}/daily-products")
    public Object getDailySoldProducts(
            @PathVariable Long branchId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (!branchRepository.existsById(branchId)) {
            return Map.of(
                    "success", false,
                    "message", "Branch Not Found"
            );
        }

        LocalDate reportDate = (date == null) ? LocalDate.now() : date;
        LocalDateTime startDateTime = reportDate.atStartOfDay();
        LocalDateTime endDateTime = reportDate.plusDays(1).atStartOfDay();

        List<SaleRepository.BranchDailyProductRow> rows =
                saleRepository.findBranchDailyProductSales(branchId, startDateTime, endDateTime);

        List<Map<String, Object>> items = new ArrayList<>();
        for (SaleRepository.BranchDailyProductRow row : rows) {
            items.add(Map.of(
                    "productId", row.getProductId(),
                    "productName", row.getProductName(),
                    "salePrice", row.getSalePrice(),
                    "totalQty", row.getTotalQty(),
                    "totalValue", row.getTotalValue()
            ));
        }

        return Map.of(
                "success", true,
                "branchId", branchId,
                "date", reportDate,
                "items", items
        );
    }
}
