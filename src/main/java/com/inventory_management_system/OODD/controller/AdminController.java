package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Branch;
import com.inventory_management_system.OODD.repository.BranchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
@CrossOrigin("http://localhost:3000")
public class AdminController {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // =========================
    // UPDATE ADMIN INFO
    // =========================
    @PutMapping("/update-info")
    public Map<String,Object> updateInfo(@RequestBody Map<String,String> req){

        Optional<Branch> adminOpt = branchRepository.findByRole("ADMIN");

        if(adminOpt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Admin Not Found"
            );
        }

        Branch admin = adminOpt.get();

        // 🔥 ROLE CHECK
        if(!"ADMIN".equals(admin.getRole())){
            return Map.of(
                    "success", false,
                    "message", "Access Denied"
            );
        }

        admin.setName(req.get("name"));
        admin.setUserId(req.get("userId"));

        branchRepository.save(admin);

        return Map.of(
                "success", true,
                "message", "Admin Info Updated"
        );
    }

    // =========================
    // CHANGE PASSWORD
    // =========================
    @PutMapping("/change-password")
    public Map<String,Object> changePassword(@RequestBody Map<String,String> req){

        Optional<Branch> adminOpt = branchRepository.findByRole("ADMIN");

        if(adminOpt.isEmpty()){
            return Map.of(
                    "success", false,
                    "message", "Admin Not Found"
            );
        }

        Branch admin = adminOpt.get();

        // 🔥 ROLE CHECK
        if(!"ADMIN".equals(admin.getRole())){
            return Map.of(
                    "success", false,
                    "message", "Access Denied"
            );
        }

        String oldPassword = req.get("oldPassword");
        String newPassword = req.get("newPassword");

        if(!passwordEncoder.matches(oldPassword, admin.getPassword())){
            return Map.of(
                    "success", false,
                    "message", "Old Password Incorrect"
            );
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        branchRepository.save(admin);

        return Map.of(
                "success", true,
                "message", "Password Changed"
        );
    }
}