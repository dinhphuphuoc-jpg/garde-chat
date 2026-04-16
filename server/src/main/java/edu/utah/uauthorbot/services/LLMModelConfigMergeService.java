package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.LLMModelConfig;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import edu.utah.uauthorbot.repository.LLMModelConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LLMModelConfigMergeService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ChatbotRepository chatbotRepository;
    private final LLMModelConfigRepository lLMModelConfigRepository;

    public LLMModelConfigMergeService(ChatbotRepository chatbotRepository, LLMModelConfigRepository lLMModelConfigRepository)
    {
        this.chatbotRepository = chatbotRepository;
        this.lLMModelConfigRepository = lLMModelConfigRepository;
    }


    public Map<String, LLMModelConfigDescriptor> getMergedLLMModelConfigs(String chatbotId, boolean discloseAPIKeyOfGlobalModels) {
        List<LLMModelConfigDescriptor> local = getLocalLLMConfigsPerChatbot(chatbotId);
        List<LLMModelConfigDescriptor> global = getGlobalLLMConfigModels(discloseAPIKeyOfGlobalModels);
        return combineLLMConfigs(local, global);
    }


    private List<LLMModelConfigDescriptor> getGlobalLLMConfigModels(boolean discloseAPIKeyOfGlobalModels) {
        List<LLMModelConfig> llmModelConfigs = lLMModelConfigRepository.findAll();
        List<LLMModelConfigDescriptor> llmModelConfigDescriptors = new ArrayList<>();
        llmModelConfigs.forEach( llmModelConfig -> {
            llmModelConfigDescriptors.add(toDescriptor(llmModelConfig, discloseAPIKeyOfGlobalModels));
        });
        return llmModelConfigDescriptors;
    }

    private List<LLMModelConfigDescriptor> getLocalLLMConfigsPerChatbot(String chatbotId) {
        Chatbot chatbot = chatbotRepository.findById(chatbotId).orElse(null);
        if (chatbot == null) {
            return new ArrayList<>();
        }
        return chatbot.getLocalLlmModelConfig();
    }


    private LLMModelConfigDescriptor toDescriptor(LLMModelConfig config, boolean discloseApiKey) {
        LLMModelConfigDescriptor d = new LLMModelConfigDescriptor();
        d.setId(config.getId());
        d.setConfigName(config.getConfigName());
        d.setModelName(config.getModelName());
        if (discloseApiKey) {
            d.setApiKey(config.getApiKey());
        }
        d.setProvider(config.getProvider());
        d.setBaseUrl(config.getBaseUrl());
        d.setHipaaCompliant(config.isHipaaCompliant());
        return d;
    }


    private Map<String, LLMModelConfigDescriptor> combineLLMConfigs(List<LLMModelConfigDescriptor> local, List<LLMModelConfigDescriptor> global) {
        Map<String, LLMModelConfigDescriptor> combinedLLMConfigs = new HashMap<>();
        //getting the global models first.
        if (global != null) {
            for (LLMModelConfigDescriptor llmModelConfig : global) {
                llmModelConfig.setLocal(false);
                combinedLLMConfigs.put(llmModelConfig.getConfigName(), llmModelConfig);
            }
        }

        //getting the local models
        if (local != null) {
            for (Object llmModelConfig : local) {
                LLMModelConfigDescriptor llmModelConfigDescriptor = (LLMModelConfigDescriptor) llmModelConfig;
                llmModelConfigDescriptor.setLocal(true);
                combinedLLMConfigs.put(llmModelConfigDescriptor.getConfigName(), llmModelConfigDescriptor);
            }
        }
        return combinedLLMConfigs;
    }


}
