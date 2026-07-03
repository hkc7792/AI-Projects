package com.app.llm;

import com.app.llm.config.OllamaRemoteProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(OllamaRemoteProperties.class)
public class LlmIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(LlmIntegrationApplication.class, args);
    }

}
