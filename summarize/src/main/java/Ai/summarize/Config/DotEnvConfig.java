package Ai.summarize.Config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DotEnvConfig {
    static {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        // For each key, prefer the value from the .env file when present,
        // then fall back to a real environment variable injected by the platform
        // (e.g. Railway).  Either way the value ends up as a system property so
        // Spring's ${...} placeholders and @ConfigurationProperties can resolve it.
        setPropertyFromEnv(dotenv, "GROQ_API_KEY");
        setPropertyFromEnv(dotenv, "SPRING_DATA_MONGODB_URI");
    }

    /**
     * Resolves {@code key} from the dotenv file first, then from
     * {@link System#getenv(String)} as a fallback, and registers the result
     * as a JVM system property so Spring can pick it up via {@code ${KEY}}.
     * No-ops silently when the value cannot be found in either source.
     */
    private static void setPropertyFromEnv(Dotenv dotenv, String key) {
        String value = dotenv.get(key, null);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        if (value != null && !value.isBlank()) {
            System.setProperty(key, value);
        }
    }

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}

