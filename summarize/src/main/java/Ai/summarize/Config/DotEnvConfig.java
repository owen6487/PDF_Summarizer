package Ai.summarize.Config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DotEnvConfig {
    static {
        Dotenv dotenv = Dotenv.load();
        System.setProperty("GROQ_API_KEY", dotenv.get("GROQ_API_KEY", ""));
    }
    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}

