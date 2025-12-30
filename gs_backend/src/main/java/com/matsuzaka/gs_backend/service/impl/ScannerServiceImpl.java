package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.Scanner;
import com.matsuzaka.gs_backend.model.repository.ScannerRepository;
import com.matsuzaka.gs_backend.service.ScannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ScannerServiceImpl implements ScannerService {

    private final ScannerRepository scannerRepository;

    @Override
    public List<Scanner> findAll() {
        return scannerRepository.findAll();
    }

    @Override
    public Optional<Scanner> findById(String id) {
        return scannerRepository.findById(id);
    }

    @Override
    public Scanner save(Scanner scanner) {
        return scannerRepository.save(scanner);
    }

    @Override
    public void deleteById(String id) {
        scannerRepository.deleteById(id);
    }

}
