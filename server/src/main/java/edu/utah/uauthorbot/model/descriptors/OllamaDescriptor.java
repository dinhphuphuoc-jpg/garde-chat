package edu.utah.uauthorbot.model.descriptors;

import edu.utah.uauthorbot.model.OllamaLlmModel;

import java.util.ArrayList;
import java.util.List;

public class OllamaDescriptor {
    private String ollamaServerUrl;
    private List<OllamaLlmModel> models;
    private List<String> modelsAvailableToInstall;

    public OllamaDescriptor() {
    }

    public String getOllamaServerUrl() {
        return ollamaServerUrl;
    }

    public void setOllamaServerUrl(String ollamaServerUrl) {
        this.ollamaServerUrl = ollamaServerUrl;
    }

    public List<OllamaLlmModel> getModels() {
        if (this.models == null) {
            this.models = new ArrayList<>();
        }
        return models;
    }

    public void setModels(List<OllamaLlmModel> models) {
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
