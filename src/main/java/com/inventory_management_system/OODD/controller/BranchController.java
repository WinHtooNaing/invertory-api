package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Branch;
import com.inventory_management_system.OODD.repository.BranchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/branches")
@CrossOrigin("http://localhost:3000")
public class BranchController {

    @Autowired
    private BranchRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;



    // =========================
    // CREATE BRANCH
    // =========================
    @PostMapping
    public Map<String,Object> createBranch(@RequestBody Branch branch){

        if(repository.findByUserId(branch.getUserId()).isPresent()){
            return Map.of(
                    "success", false,
                    "message", "User already exists"
            );
        }

        branch.setPassword(passwordEncoder.encode(branch.getPassword()));
        branch.setRole("BRANCH");

        repository.save(branch);

        return Map.of(
                "success", true,
                "message", "Branch Created"
        );
    }

    // =========================
    // GET ALL BRANCHES
    // =========================
    @GetMapping
    public List<Branch> getAllBranches(){
        return repository.findAllByRole("BRANCH");
    }

    // =========================
    // GET BRANCH BY ID
    // =========================
    @GetMapping("/{id}")
    public Object getBranchById(@PathVariable Long id){

        Optional<Branch> branch = repository.findById(id);

        if(branch.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Branch Not Found"
            );
        }

        return branch.get();
    }

    // =========================
    // UPDATE BRANCH
    // =========================
    @PutMapping("/{id}")
    public Object updateBranch(
            @PathVariable Long id,
            @RequestBody Branch updatedBranch
    ){

        Optional<Branch> branchOpt = repository.findById(id);

        if(branchOpt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Branch Not Found"
            );
        }

        Branch branch = branchOpt.get();

        branch.setName(updatedBranch.getName());
        branch.setUserId(updatedBranch.getUserId());

        // If password send → update
        if(updatedBranch.getPassword() != null){
            branch.setPassword(
                    passwordEncoder.encode(updatedBranch.getPassword())
            );
        }

        repository.save(branch);

        return Map.of(
                "success", true,
                "message", "Branch Updated"
        );
    }

    // =========================
    // DELETE BRANCH
    // =========================
    @DeleteMapping("/{id}")
    public Map<String,Object> deleteBranch(@PathVariable Long id){

        if(!repository.existsById(id)){
            return Map.of(
                    "success", false,
                    "message", "Branch Not Found"
            );
        }

        repository.deleteById(id);

        return Map.of(
                "success", true,
                "message", "Branch Deleted"
        );
    }
}