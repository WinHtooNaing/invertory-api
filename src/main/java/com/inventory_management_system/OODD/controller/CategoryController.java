package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Category;
import com.inventory_management_system.OODD.repository.CategoryRepository;
import com.inventory_management_system.OODD.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/categories")
@CrossOrigin("http://localhost:3000")
public class CategoryController {

    @Autowired
    private CategoryRepository repository;

    @Autowired
    private ProductRepository productRepository;

    // ======================
    // CREATE CATEGORY
    // ======================
    @PostMapping
    public Map<String,Object> createCategory(@RequestBody Category category){

        if(repository.findByName(category.getName()).isPresent()){
            return Map.of(
                    "success", false,
                    "message", "Category Already Exists"
            );
        }

        repository.save(category);

        return Map.of(
                "success", true,
                "message", "Category Created"
        );
    }

    // ======================
    // GET ALL CATEGORY
    // ======================
    @GetMapping
    public List<Category> getAll(){
        return repository.findAll();
    }

    // ======================
    // GET CATEGORY BY ID
    // ======================
    @GetMapping("/{id}")
    public Object getById(@PathVariable Long id){

        Optional<Category> category = repository.findById(id);

        if(category.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Category Not Found"
            );
        }

        return category.get();
    }

    // ======================
    // UPDATE CATEGORY
    // ======================
    @PutMapping("/{id}")
    public Map<String,Object> updateCategory(
            @PathVariable Long id,
            @RequestBody Category newCategory
    ){

        Optional<Category> categoryOpt = repository.findById(id);

        if(categoryOpt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Category Not Found"
            );
        }

        Category category = categoryOpt.get();
        category.setName(newCategory.getName());

        repository.save(category);

        return Map.of(
                "success", true,
                "message", "Category Updated"
        );
    }

    // ======================
    // DELETE CATEGORY
    // ======================

    @DeleteMapping("/{id}")
    public Map<String,Object> deleteCategory(@PathVariable Long id){

        if(!repository.existsById(id)){
            return Map.of(
                    "success", false,
                    "message", "Category Not Found"
            );
        }

        // 🔥 CHECK PRODUCTS EXIST
        if(!productRepository.findByCategoryId(id).isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Cannot Delete - Category Has Products"
            );
        }

        repository.deleteById(id);

        return Map.of(
                "success", true,
                "message", "Category Deleted"
        );
    }
}