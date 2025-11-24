package com.matsuzaka.gs_backend.model.repository;

import com.matsuzaka.gs_backend.model.entity.PointAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointAccountRepository extends JpaRepository<PointAccount, Long> {


}
