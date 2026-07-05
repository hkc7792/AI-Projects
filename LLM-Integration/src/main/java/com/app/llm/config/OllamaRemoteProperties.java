package com.app.llm.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai.llm.remote")
@Getter
@Setter
public class OllamaRemoteProperties {

    private String baseUrl;
    private String modelName;
    private String apiKey;
}
