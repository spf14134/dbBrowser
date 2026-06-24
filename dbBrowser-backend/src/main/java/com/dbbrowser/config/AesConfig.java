package com.dbbrowser.config;



import com.dbbrowser.util.AesUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AesConfig {

    @Value("${aes.secret-key}")
    private String secretKey;

    @Bean
    public AesUtil aesUtil() {
        return new AesUtil(secretKey);
    }
}
