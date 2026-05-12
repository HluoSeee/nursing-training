package com.nursing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("互联网+智慧护理培训系统 API")
                        .version("1.0.0")
                        .description("老年护理专业护士培训管理平台")
                        .contact(new Contact().name("护理培训系统")));
    }
}
