# Feedback on your `GroqService.java`

You are very close! You have the right idea for the API request structure, but there are a few compilation errors and runtime issues that will break the app. 

Here is what is currently wrong:

1. **Wrong `@Value` Import:**
   On line 3, you imported `lombok.Value`. This is a Lombok annotation used for making classes immutable. You want the Spring Boot `@Value` annotation to read the `GROQ_API_KEY` from your environment.
   *Fix:* Replace `import lombok.Value;` with `import org.springframework.beans.factory.annotation.Value;`.

2. **A Stray `@` Symbol:**
   On line 10, there is an extra `@` right above `@Service`. This will cause a Java syntax error.
   *Fix:* Delete line 10.

3. **Uninitialized `model` and `maxTokens`:**
   You have `private String model;` and `private int maxTokens;`, but you never assigned them any values! When your code runs, `model` will be `null` and `maxTokens` will be `0`. The Groq API will reject the request because it requires a valid model string.
   *Fix:* Either assign them directly or add `@Value` annotations if they are in your `application.yaml`. A simple fix is:
   ```java
   private String model = "llama3-8b-8192";
   private int maxTokens = 1000;
   ```

4. **Spring Boot `RestClient` Error:**
   Your constructor is trying to ask Spring Boot for a `RestClient` object:
   ```java
   public GroqService(RestClient restClient){
       this.restClient = restClient;
   }
   ```
   Spring Boot doesn't create a `RestClient` bean by default to give you. If you leave it like this, Spring will throw an error on startup saying it can't find a `RestClient` bean. You can easily fix this by creating it yourself inside the constructor!
   *Fix:* Change your constructor to:
   ```java
   public GroqService() {
       this.restClient = RestClient.create();
   }
   ```

5. **Capitalization in Method Name:**
   You named your method `SummarizeText` (with a capital S). In Java, method names should almost always start with a lowercase letter (`summarizeText`).

---

## How your file should look:

```java
package Ai.summarize.Service;

import org.springframework.beans.factory.annotation.Value; // ✅ Correct import
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service // ✅ Removed the extra @
public class GroqService {

    @Value("${GROQ_API_KEY}")
    private String apiKey;
    
    // ✅ Gave these default values!
    private String model = "llama3-8b-8192"; 
    private int maxTokens = 1000;

    private final RestClient restClient;

    // ✅ Create the RestClient directly
    public GroqService(){
        this.restClient = RestClient.create();
    }
    
    private static final String System_Prompt = """
                  You are a helpful assistant that summarizes the content of a given text.
              Your task is to extract the most important information and present it in a concise and clear manner.
              The summary should capture the main points and key details while maintaining the overall meaning of the original text.
              Please ensure that the summary is coherent and easy to understand, providing a comprehensive overview of the content.
              """;

    // ✅ Lowercase method name
    public String summarizeText(String text) {
        String url="https://api.groq.com/openai/v1/chat/completions";

        List<Map<String ,String>> messages = List.of(
                Map.of("role", "system", "content", System_Prompt),
                Map.of("role", "user", "content", text)
        );
        
        Map<String,Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "messages", messages,
                "temperature", 0.3
        );
        
        Map<String,Object> response = restClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(Map.class);
                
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
```
