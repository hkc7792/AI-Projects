package com.app.llm.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai.llm.local")
@Getter
@Setter
public class OllamaLocalProperties {

    private String baseUrl;
    private String modelName;

}
