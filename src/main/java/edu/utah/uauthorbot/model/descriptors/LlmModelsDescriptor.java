package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.LlmModel;

import java.util.ArrayList;
import java.util.List;

public class LlmModelsDescriptor {
    private String ollamaServerUrl;
    private List<LlmModel> models;
    private List<String> modelsAvailableToInstall;

    public LlmModelsDescriptor() {
    }

    public String getOllamaServerUrl() {
        return ollamaServerUrl;
    }

    public void setOllamaServerUrl(String ollamaServerUrl) {
        this.ollamaServerUrl = ollamaServerUrl;
    }

    public List<LlmModel> getModels() {
        if (this.models == null) {
            this.models = new ArrayList<>();
        }
        return models;
    }

    public void setModels(List<LlmModel> models) {
        this.models = models;
    }

    public List<String> getModelsAvailableToInstall() {
        if (modelsAvailableToInstall == null) {
            modelsAvailableToInstall = new ArrayList<>();
        }
        return modelsAvailableToInstall;
    }

    public void setModelsAvailableToInstall(List<String> modelsAvailableToInstall) {
        this.modelsAvailableToInstall = modelsAvailableToInstall;
    }
}
