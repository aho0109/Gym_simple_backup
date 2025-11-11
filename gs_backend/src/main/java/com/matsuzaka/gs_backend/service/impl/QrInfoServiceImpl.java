package com.matsuzaka.gs_backend.service.impl;

import com.matsuzaka.gs_backend.model.entity.QrInfo;
import com.matsuzaka.gs_backend.model.repository.QrInfoRepository;
import com.matsuzaka.gs_backend.service.QrInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QrInfoServiceImpl implements QrInfoService {

    @Autowired
    private QrInfoRepository qrInfoRepository;

    @Override
    public List<QrInfo> findAll() {
        return qrInfoRepository.findAll();
    }

    @Override
    public Optional<QrInfo> findById(Long id) {
        return qrInfoRepository.findById(id);
    }

    @Override
    public QrInfo save(QrInfo qrInfo) {
        return qrInfoRepository.save(qrInfo);
    }

    @Override
    public void deleteById(Long id) {
        qrInfoRepository.deleteById(id);
    }
}
