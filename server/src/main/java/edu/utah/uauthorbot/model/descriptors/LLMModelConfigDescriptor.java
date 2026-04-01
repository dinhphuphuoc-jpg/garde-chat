package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.enums.LLMProvider;

public class LLMModelConfigDescriptor {
    private String id;
    private String configName;      // e.g., "Production-HIPAA-OpenAI"
    private LLMProvider provider;   // e.g., OPENAI
    private String modelName;       // e.g., "gpt-4o"
    private String apiKey;          // Optional for local/BAA models
    private String baseUrl;         // Crucial for HIPAA BAA or Local Ollama
    private boolean hipaaCompliant; // Metadata for audit trails

    public LLMModelConfigDescriptor() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public LLMProvider getProvider() {
        return provider;
    }

    public void setProvider(LLMProvider provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public boolean isHipaaCompliant() {
        return hipaaCompliant;
    }

    public void setHipaaCompliant(boolean hipaaCompliant) {
        this.hipaaCompliant = hipaaCompliant;
    }
}
