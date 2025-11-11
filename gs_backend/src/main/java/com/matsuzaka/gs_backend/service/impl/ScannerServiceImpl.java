package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.Scanner;
import com.matsuzaka.gs_backend.model.repository.ScannerRepository;
import com.matsuzaka.gs_backend.service.ScannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ScannerServiceImpl implements ScannerService {

    @Autowired
    private ScannerRepository scannerRepository;

    @Override
    public List<Scanner> findAll() {
        return scannerRepository.findAll();
    }

    @Override
    public Optional<Scanner> findById(Long id) {
        return scannerRepository.findById(id);
    }

    @Override
    public Scanner save(Scanner scanner) {
        return scannerRepository.save(scanner);
    }

    @Override
    public void deleteById(Long id) {
        scannerRepository.deleteById(id);
    }
}
