package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Product;
import com.inventory_management_system.OODD.repository.BranchProductRepository;
import com.inventory_management_system.OODD.repository.ProductRepository;
import com.inventory_management_system.OODD.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/products")
@CrossOrigin("http://localhost:3000")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BranchProductRepository branchProductRepository;

    @Autowired
    private SaleRepository saleRepository;

    // =====================
    // CREATE
    // =====================
    @PostMapping
    public Map<String,Object> create(@RequestBody Product product){

        // default values
        if(product.getArrivalQty() == null){
            product.setArrivalQty(0);
        }

        if(product.getSalePrice() == null){
            product.setSalePrice(product.getPurchasePrice());
        }

        productRepository.save(product);

        return Map.of(
                "success", true,
                "message", "Product Created"
        );
    }

    // =====================
    // GET ALL (WITH CATEGORY NAME)
    // =====================
    @GetMapping
    public List<Map<String,Object>> getAll(){

        List<Product> list = productRepository.findAll();
        List<Map<String,Object>> result = new ArrayList<>();

        for(Product p : list){

            String categoryName = p.getCategory() != null
                    ? p.getCategory().getName()
                    : "Unknown";

            result.add(Map.of(
                    "id", p.getId(),
                    "name", p.getName(),
                    "categoryId", p.getCategoryId(),
                    "categoryName", categoryName,
                    "purchasePrice", p.getPurchasePrice(),
                    "salePrice", p.getSalePrice(),
                    "arrivalQty", p.getArrivalQty(),
                    "createdAt", p.getCreatedAt()
            ));
        }

        return result;
    }

    // =====================
    // GET BY ID
    // =====================
    @GetMapping("/{id}")
    public Object getById(@PathVariable Long id){

        Optional<Product> opt = productRepository.findById(id);

        if(opt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Product Not Found"
            );
        }

        Product p = opt.get();

        String categoryName = p.getCategory() != null
                ? p.getCategory().getName()
                : "Unknown";

        return Map.of(
                "id", p.getId(),
                "name", p.getName(),
                "categoryId", p.getCategoryId(),
                "categoryName", categoryName,
                "purchasePrice", p.getPurchasePrice(),
                "salePrice", p.getSalePrice(),
                "arrivalQty", p.getArrivalQty(),
                "createdAt", p.getCreatedAt()
        );
    }

    // =====================
    // UPDATE
    // =====================
    @PutMapping("/{id}")
    public Map<String,Object> update(
            @PathVariable Long id,
            @RequestBody Product req
    ){

        Optional<Product> opt = productRepository.findById(id);

        if(opt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Product Not Found"
            );
        }

        Product product = opt.get();

        // null safe update
        if(req.getName() != null)
            product.setName(req.getName());

        if(req.getCategoryId() != null)
            product.setCategoryId(req.getCategoryId());

        if(req.getPurchasePrice() != null)
            product.setPurchasePrice(req.getPurchasePrice());

        if(req.getSalePrice() != null)
            product.setSalePrice(req.getSalePrice());

        if(req.getArrivalQty() != null)
            product.setArrivalQty(req.getArrivalQty());

        productRepository.save(product);

        return Map.of(
                "success", true,
                "message", "Product Updated"
        );
    }

    // =====================
    // DELETE
    // =====================
    @DeleteMapping("/{id}")
    public Map<String,Object> delete(@PathVariable Long id){

        if(!productRepository.existsById(id)){
            return Map.of(
                    "success", false,
                    "message", "Product Not Found"
            );
        }

        if(saleRepository.existsByProductId(id)){
            return Map.of(
                    "success", false,
                    "message", "Cannot Delete - Product Has Sales"
            );
        }

        if(branchProductRepository.existsByProductId(id)){
            return Map.of(
                    "success", false,
                    "message", "Cannot Delete - Product Transferred To Branch"
            );
        }

        productRepository.deleteById(id);

        return Map.of(
                "success", true,
                "message", "Product Deleted"
        );
    }
}
