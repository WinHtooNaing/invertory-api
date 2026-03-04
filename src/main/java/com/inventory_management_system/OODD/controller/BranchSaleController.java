package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.dto.CheckoutRequest;
import com.inventory_management_system.OODD.model.*;
import com.inventory_management_system.OODD.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/branch-sale")
@CrossOrigin("http://localhost:3000")
public class BranchSaleController {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BranchProductRepository branchProductRepository;

    @Autowired
    private SaleRepository saleRepository;

    @PostMapping("/checkout")
    @Transactional
    public Map<String, Object> checkout(@RequestBody CheckoutRequest request) {

        Optional<Branch> branchOpt = branchRepository.findById(request.getBranchId());
        if (branchOpt.isEmpty()) {
            return Map.of("success", false, "message", "Branch Not Found");
        }

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (CheckoutRequest.Item item : request.getItems()) {

            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isEmpty()) {
                throw new RuntimeException("Product Not Found");
            }

            Optional<BranchProduct> bpOpt =
                    branchProductRepository.findByBranchIdAndProductId(
                            request.getBranchId(),
                            item.getProductId()
                    );

            if (bpOpt.isEmpty()) {
                throw new RuntimeException("No Stock In Branch");
            }

            BranchProduct bp = bpOpt.get();

            if (bp.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Stock Not Enough");
            }

            // Reduce stock
            bp.setQuantity(bp.getQuantity() - item.getQuantity());
            branchProductRepository.save(bp);

            Product product = productOpt.get();
            BigDecimal salePrice = product.getSalePrice();
            BigDecimal total = salePrice.multiply(BigDecimal.valueOf(item.getQuantity()));

            grandTotal = grandTotal.add(total);

            // Save Sale
            Sale sale = Sale.builder()
                    .branch(branchOpt.get())
                    .product(product)
                    .quantity(item.getQuantity())
                    .salePrice(salePrice)
                    .totalPrice(total)
                    .build();

            saleRepository.save(sale);
        }

        return Map.of(
                "success", true,
                "message", "Checkout Completed",
                "grandTotal", grandTotal
        );
    }
}