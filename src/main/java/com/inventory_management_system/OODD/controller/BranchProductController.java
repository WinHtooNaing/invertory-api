package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Branch;
import com.inventory_management_system.OODD.model.Product;
import com.inventory_management_system.OODD.model.BranchProduct;
import com.inventory_management_system.OODD.repository.BranchRepository;
import com.inventory_management_system.OODD.repository.ProductRepository;
import com.inventory_management_system.OODD.repository.BranchProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/branch-products")
@CrossOrigin("http://localhost:3000")
public class BranchProductController {

    @Autowired
    private BranchProductRepository branchProductRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private ProductRepository productRepository;


    // =====================
    // TRANSFER STOCK (MAIN → BRANCH)
    // =====================
    @PostMapping("/transfer")
    public Map<String,Object> transfer(@RequestBody Map<String,Object> req){

        Long productId = Long.valueOf(req.get("productId").toString());
        Long branchId = Long.valueOf(req.get("branchId").toString());
        Integer qty = Integer.valueOf(req.get("quantity").toString());

        Optional<Product> productOpt = productRepository.findById(productId);
        if(productOpt.isEmpty()){
            return Map.of("success", false, "message", "Product Not Found");
        }

        Optional<Branch> branchOpt = branchRepository.findById(branchId);
        if(branchOpt.isEmpty()){
            return Map.of("success", false, "message", "Branch Not Found");
        }

        Product product = productOpt.get();
        Branch branch = branchOpt.get();

        // ✅ Check main stock
        if(product.getArrivalQty() < qty){
            return Map.of(
                    "success", false,
                    "message", "Main Stock Not Enough"
            );
        }

        // ✅ Reduce main stock
        product.setArrivalQty(product.getArrivalQty() - qty);
        productRepository.save(product);

        // ✅ Find existing branch product
        Optional<BranchProduct> bpOpt =
                branchProductRepository.findByBranchIdAndProductId(branchId, productId);

        BranchProduct bp;

        if(bpOpt.isPresent()){
            bp = bpOpt.get();
            bp.setQuantity(bp.getQuantity() + qty);
        }else{
            bp = new BranchProduct();
            bp.setBranch(branch);
            bp.setProduct(product);
            bp.setQuantity(qty);
        }

        branchProductRepository.save(bp);

        return Map.of(
                "success", true,
                "message", "Stock Transferred Successfully"
        );
    }

    // =====================
// GET PRODUCTS BY BRANCH
// =====================
    @GetMapping("/{branchId}")
    public Object getProductsByBranch(@PathVariable Long branchId){

        Optional<Branch> branchOpt = branchRepository.findById(branchId);

        if(branchOpt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Branch Not Found"
            );
        }

        List<BranchProduct> list =
                branchProductRepository.findByBranchId(branchId);

        List<Map<String,Object>> result = new ArrayList<>();

        for(BranchProduct bp : list){

            Product p = bp.getProduct();

            result.add(Map.of(
                    "branchId", branchId,
                    "productId", p.getId(),
                    "productName", p.getName(),
                    "quantity", bp.getQuantity(),
                    "purchasePrice", p.getPurchasePrice(),
                    "salePrice", p.getSalePrice()
            ));
        }

        return result;
    }

}