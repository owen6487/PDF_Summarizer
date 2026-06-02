package Ai.summarize.Config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DotEnvConfig {
    static {
        // Load .env file if present (local development). On Railway (and other
        // cloud platforms) the file won't exist, so we fall back to the real
        // environment variables that the platform injects at runtime.
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        setIfAbsent("GROQ_API_KEY",  dotenv.get("GROQ_API_KEY",  System.getenv("GROQ_API_KEY")));
        setIfAbsent("GROQ_API_URL",  dotenv.get("GROQ_API_URL",  System.getenv("GROQ_API_URL")));
        setIfAbsent("GROQ_MODEL",    dotenv.get("GROQ_MODEL",    System.getenv("GROQ_MODEL")));
        setIfAbsent("GROQ_MAX_TOKENS", dotenv.get("GROQ_MAX_TOKENS", System.getenv("GROQ_MAX_TOKENS")));
    }

    /**
     * Sets a JVM system property only when it has not already been set and the
     * resolved value is non-null/non-empty. This avoids overwriting values that
     * were supplied via -D flags or a previous configuration step.
     */
    private static void setIfAbsent(String key, String value) {
        if (value != null && !value.isBlank() && System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}

