package com.matsuzaka.gs_backend.ecpay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Configuration
@ConfigurationProperties(prefix = "ecpay") // 指定配置文件中的前缀
public class EcpayProperties {
    // Getters and Setters for all properties
    private String merchantId;
    private String hashKey;
    private String hashIv;
    private String apiUrl;
    private String returnUrl;
    private String clientBackUrl;

    // ... 省略 Getters and Setters ...
}
