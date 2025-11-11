package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.UserOAuthBinding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOAuthBindingRepository extends JpaRepository<UserOAuthBinding, Long> {

}

