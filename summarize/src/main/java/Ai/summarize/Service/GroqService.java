package Ai.summarize.Service;

import Ai.summarize.Config.GroqProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service

public class GroqService {

    private final RestClient restClient;
    private final GroqProperties groqProperties;

    public GroqService(RestClient restClient, GroqProperties groqProperties) {
        this.restClient = restClient;
        this.groqProperties = groqProperties;
    }
    private static final String System_Prompt = """
    You are a helpful assistant that summarizes the content of a given text.
    
    RULES:
    1. Extract the most important information and present it as a numbered or bulleted list.
    2. Each point must be on its own separate line.
    3. Use clear, concise language — one idea per point.
    4. Do NOT write long paragraphs. Do NOT mix multiple ideas into one sentence.
    5. Use markdown formatting: bullet points (-) or numbered list (1., 2., 3.).
    6. Keep each point brief — maximum 1-3 sentences.
    7. Provide a comprehensive overview while keeping it scannable and easy to read.
    """;

    public String summarizeText(String text) {
        String url = groqProperties.getApiurl();
        String apiKey = groqProperties.getApikey();
        String model = groqProperties.getModel();
        int maxTokens = groqProperties.getMaxTokens();

        // ✅ FIXED: Groq/ChatGPT API expects "messages" array, not flat "system"/"user"
        // Each message has a "role" (system, user, assistant) and "content"

        List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", System_Prompt),
                Map.of("role", "user", "content", text));
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "messages", messages,
                "temperature", 0.3);
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(Map.class);
        if (response == null) {
            throw new RuntimeException("Error getting response from Groq API");
        }

        return extractSummaryFromResponse(response);

    }

    @SuppressWarnings("unchecked")
    private String extractSummaryFromResponse(Map<String, Object> response) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                if (message != null) {
                    return (String) message.get("content");
                }
            }
            throw new RuntimeException("Invalid response structure from Groq API");
        } catch (Exception e) {
            throw new RuntimeException("Error extracting summary from Groq API response: " + e.getMessage(), e);
        }
    }
}