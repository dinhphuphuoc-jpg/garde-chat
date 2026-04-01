package edu.utah.uauthorbot.model.entities;


import edu.utah.uauthorbot.model.enums.LLMProvider;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Entity
@Table(name = "llm_model_config", uniqueConstraints = {@UniqueConstraint(columnNames = {"configName"}) })
@Audited(targetAuditMode = RelationTargetAuditMode.AUDITED)
public class LLMModelConfig {
    @Id
    private String id;

    @Column
    private String configName;      // e.g., "Production-HIPAA-OpenAI"

    @Column
    @Enumerated(EnumType.STRING)
    private LLMProvider provider;   // e.g., OPENAI
    @Column
    private String modelName;       // e.g., "gpt-4o"
    @Column(columnDefinition="TEXT")
    private String apiKey;          // Optional for local/BAA models
    @Column
    private String baseUrl;         // Crucial for HIPAA BAA or Local Ollama
    @Column
    private boolean hipaaCompliant; // Metadata for audit trails

    public LLMModelConfig() {
    }

    public LLMModelConfig(String configName, LLMProvider provider, String modelName, String apiKey, String baseUrl, boolean hipaaCompliant) {
        this.configName = configName;
        this.provider = provider;
        this.modelName = modelName;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.hipaaCompliant = hipaaCompliant;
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
