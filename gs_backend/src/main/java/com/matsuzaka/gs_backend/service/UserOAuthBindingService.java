package com.matsuzaka.gs_backend.service;

import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import java.util.List;
import java.util.Optional;

public interface UserOAuthBindingService {
    List<UserOAuthBinding> findAll();
    Optional<UserOAuthBinding> findById(Long id);
    UserOAuthBinding save(UserOAuthBinding userOAuthBinding);
    void deleteById(Long id);
}
