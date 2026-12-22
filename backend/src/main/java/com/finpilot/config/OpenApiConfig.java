package com.finpilot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.finpilot.onboarding.config.RiskQuestionConfig;

@Configuration
@EnableConfigurationProperties(RiskQuestionConfig.class)
public class OpenApiConfig {
    @Bean
    OpenAPI finpilotOpenApi() {
        return new OpenAPI().info(new Info().title("FinPilot AI API").version("v1").description("Personal finance and onboarding API"));
    }
}
