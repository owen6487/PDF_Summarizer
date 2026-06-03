package Ai.summarize.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DotEnvConfig {

    // Environment variables are bootstrapped as JVM system properties in
    // SummarizeApplication.main() — before Spring loads application.properties —
    // so no static initialiser is needed here.

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}

