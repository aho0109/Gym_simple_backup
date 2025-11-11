package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import com.matsuzaka.gs_backend.model.repository.UserOAuthBindingRepository;
import com.matsuzaka.gs_backend.service.UserOAuthBindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserOAuthBindingServiceImpl implements UserOAuthBindingService {

    @Autowired
    private UserOAuthBindingRepository userOAuthBindingRepository;

    @Override
    public List<UserOAuthBinding> findAll() {
        return userOAuthBindingRepository.findAll();
    }

    @Override
    public Optional<UserOAuthBinding> findById(Long id) {
        return userOAuthBindingRepository.findById(id);
    }

    @Override
    public UserOAuthBinding save(UserOAuthBinding userOAuthBinding) {
        return userOAuthBindingRepository.save(userOAuthBinding);
    }

    @Override
    public void deleteById(Long id) {
        userOAuthBindingRepository.deleteById(id);
    }
}
