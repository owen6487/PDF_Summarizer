package Ai.summarize.Config;



import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component

@ConfigurationProperties(prefix = "groq.summarize")


public class GroqProperties {
    private String apiurl;
    private String apikey;
    private String model;
    private int maxTokens;

   public GroqProperties() {
    }
    public GroqProperties(String apiurl, String apikey, String model, int maxTokens) {
        this.apiurl = apiurl;
        this.apikey = apikey;
        this.model = model;
        this.maxTokens = maxTokens;
    }

    public String getApiurl() {
        return apiurl;
    }
    public String getApikey() {
        return apikey;
    }
    public String getModel() {
        return model;
    }
    public int getMaxTokens() {
        return maxTokens;
    }

    public void setApiurl(String apiurl) {
        this.apiurl = apiurl;
    }
    public void setApikey(String apikey) {
        this.apikey = apikey;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

}

