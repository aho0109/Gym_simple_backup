package com.matsuzaka.gs_backend.controller;

import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import com.matsuzaka.gs_backend.service.UserOAuthBindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/user-oauth-bindings")
public class UserOAuthBindingController {

    @Autowired
    private UserOAuthBindingService userOAuthBindingService;

    @GetMapping
    public List<UserOAuthBinding> getAllUserOAuthBindings() {
        return userOAuthBindingService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserOAuthBinding> getUserOAuthBindingById(@PathVariable Long id) {
        Optional<UserOAuthBinding> userOAuthBinding = userOAuthBindingService.findById(id);
        return userOAuthBinding.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public UserOAuthBinding createUserOAuthBinding(@RequestBody UserOAuthBinding userOAuthBinding) {
        return userOAuthBindingService.save(userOAuthBinding);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserOAuthBinding> updateUserOAuthBinding(@PathVariable Long id, @RequestBody UserOAuthBinding userOAuthBindingDetails) {
        Optional<UserOAuthBinding> userOAuthBindingOptional = userOAuthBindingService.findById(id);
        if (userOAuthBindingOptional.isPresent()) {
            UserOAuthBinding userOAuthBinding = userOAuthBindingOptional.get();
            // Update fields as needed
            return ResponseEntity.ok(userOAuthBindingService.save(userOAuthBinding));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserOAuthBinding(@PathVariable Long id) {
        if (userOAuthBindingService.findById(id).isPresent()) {
            userOAuthBindingService.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
