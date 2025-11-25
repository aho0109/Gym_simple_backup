package com.matsuzaka.gs_backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class HelloController {

    // This is a simple hello world controller
    @RequestMapping("/001")
    public String index() {
        return "001 簡單測試";
    }


}
