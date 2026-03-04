package com.inventory_management_system.OODD.controller;

import com.inventory_management_system.OODD.model.Branch;
import com.inventory_management_system.OODD.repository.BranchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin("http://localhost:3000")
public class AuthController {

    @Autowired
    private BranchRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Object login(@RequestBody Branch loginRequest){

        Optional<Branch> branchOptional =
                repository.findByUserId(loginRequest.getUserId());

        if(branchOptional.isEmpty()){
            return Map.of(
                    "success" , false,
                    "message" , "User Not Found"
            );
        }

        Branch branch = branchOptional.get();

        if(passwordEncoder.matches(
                loginRequest.getPassword(),
                branch.getPassword()
        )){
            return Map.of(
                    "success" , true,
                    "message" , "login successfully",
                    "id", branch.getId(),
                    "name", branch.getName(),
                    "userId" ,branch.getUserId(),
                    "role", branch.getRole()
            );
        } else {
            return Map.of(
                    "success" , false,
                    "message" , "Wrong Password"
            );
        }
    }
}