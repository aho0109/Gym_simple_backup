package com.matsuzaka.gs_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // 啟用排程功能
public class GsBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(GsBackendApplication.class, args);
    }

}
