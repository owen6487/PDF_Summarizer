package Ai.summarize;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SummarizeApplication {

	public static void main(String[] args) {
		// Bootstrap environment variables as JVM system properties BEFORE Spring
		// loads application.properties so that ${PLACEHOLDER} expressions resolve.
		// Reads from a local .env file when present (development); falls back to
		// real environment variables injected by the platform (production/Railway).
		Dotenv dotenv = Dotenv.configure()
				.ignoreIfMissing()
				.load();

		setSystemProperty("GROQ_API_KEY",    dotenv, "GROQ_API_KEY");
		setSystemProperty("GROQ_API_URL",    dotenv, "GROQ_API_URL");
		setSystemProperty("GROQ_MODEL",      dotenv, "GROQ_MODEL");
		setSystemProperty("GROQ_MAX_TOKENS", dotenv, "GROQ_MAX_TOKENS");

		SpringApplication.run(SummarizeApplication.class, args);
	}

	/**
	 * Resolves {@code key} from the dotenv file first, then from the real
	 * environment, and registers the result as a JVM system property so that
	 * Spring's {@code ${KEY}} placeholders in {@code application.properties}
	 * are satisfied. Skips the property when no value can be found.
	 */
	private static void setSystemProperty(String key, Dotenv dotenv, String envKey) {
		// Honour any value already supplied via -Dkey=value
		if (System.getProperty(key) != null) {
			return;
		}
		String value = dotenv.get(envKey);
		if (value == null || value.isBlank()) {
			value = System.getenv(envKey);
		}
		if (value != null && !value.isBlank()) {
			System.setProperty(key, value);
		}
	}

}
