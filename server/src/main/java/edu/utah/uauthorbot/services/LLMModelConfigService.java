package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.model.entities.LLMModelConfig;
import edu.utah.uauthorbot.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class LLMModelConfigService {
    private final LLMModelConfigRepository llmModelConfigRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserService userService;

    public LLMModelConfigService(
            LLMModelConfigRepository llmModelConfigRepository, UserService userService) {
        this.llmModelConfigRepository = llmModelConfigRepository;
        this.userService = userService;
    }


    /**
     * Creates a new LLM model config. Only administratror users can create a LLM model config.
     * @param llmModelConfigDescriptor
     * @return
     * @throws ChatbotException
     */
    @Transactional
    public boolean create(LLMModelConfigDescriptor llmModelConfigDescriptor) throws ChatbotException {
        verifyLoggedUserAdmin();

        if (llmModelConfigDescriptor == null)  {
            return false;
        }

        LLMModelConfig llmModelConfig = new LLMModelConfig();
        llmModelConfig.setId(UUID.randomUUID().toString());
        llmModelConfig.setConfigName(llmModelConfigDescriptor.getConfigName());
        llmModelConfig.setModelName(llmModelConfigDescriptor.getModelName());
        llmModelConfig.setApiKey(llmModelConfigDescriptor.getApiKey());
        llmModelConfig.setHipaaCompliant(llmModelConfigDescriptor.isHipaaCompliant());
        llmModelConfig.setProvider(llmModelConfigDescriptor.getProvider());
        llmModelConfig.setBaseUrl(llmModelConfigDescriptor.getBaseUrl());

        llmModelConfigRepository.save(llmModelConfig);
        return true;
    }

    public void verifyLoggedUserAdmin() throws ChatbotException {
        if (userService.isLoggedUserAdmin())
            return;
        logger.info("Logged User not an Admin Role.");

        throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_CREATE_CHATBOT);
    }



    public boolean delete(String id) throws ChatbotException {
        verifyLoggedUserAdmin();
        llmModelConfigRepository.findById(id).ifPresent(llmModelConfig -> llmModelConfigRepository.delete(llmModelConfig));
        return true;
    }

    public boolean deleteByConfigName(String configName) throws ChatbotException {
        verifyLoggedUserAdmin();
        llmModelConfigRepository.findByConfigName(configName).ifPresent(llmModelConfig -> llmModelConfigRepository.delete(llmModelConfig));
        return true;
    }



    public LLMModelConfigDescriptor getById(String id, boolean discloseApiKey) throws ChatbotException {
        LLMModelConfig llmModelConfig = llmModelConfigRepository.findById(id).orElse(null);
        if (llmModelConfig == null) {return null;}
        return toDescriptor(llmModelConfig, discloseApiKey);
    }

    public LLMModelConfigDescriptor getByConfigName(String configName, boolean discloseApiKey) throws ChatbotException {
        LLMModelConfig llmModelConfig = llmModelConfigRepository.findByConfigName(configName).orElse(null);
        if (llmModelConfig == null) {return null;}
        return toDescriptor(llmModelConfig, discloseApiKey);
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


    /**
     * Retrieves a list of all LLM model configuration descriptors.
     *
     * @return a list of {@code LLMModelConfigDescriptor} objects representing all
     *         existing LLM model configurations. If no configurations are found,
     *         returns an empty list.
     * @throws ChatbotException if an error occurs while accessing the database
     *         or retrieving the configurations.
     */
    public List<LLMModelConfigDescriptor> getAll() throws ChatbotException {
        List<LLMModelConfig> llmModelConfigs = llmModelConfigRepository.findAll();
        List<LLMModelConfigDescriptor> llmModelConfigDescriptors = new ArrayList<>();
        llmModelConfigs.forEach( llmModelConfig -> {
            llmModelConfigDescriptors.add(toDescriptor(llmModelConfig, false));
        });
        return llmModelConfigDescriptors;
    }


    /**
     * Updates an existing LLM model configuration with the specified configuration details.
     * This method requires the logged-in user to have administrator privileges.
     *
     * @param llmModelConfigDescriptor an {@code LLMModelConfigDescriptor} object containing the
     *        updated configuration details, including the ID of the configuration to update.
     *        Must not be {@code null}.
     * @throws ChatbotException if the logged-in user is not an administrator or if an error occurs
     *         while accessing the data repository.
     */
    public void update(LLMModelConfigDescriptor llmModelConfigDescriptor) throws ChatbotException {
        verifyLoggedUserAdmin();

        llmModelConfigRepository.findById(llmModelConfigDescriptor.getId()).ifPresent(llmModelConfig -> {
            llmModelConfig.setModelName(llmModelConfigDescriptor.getModelName());
            llmModelConfig.setApiKey(llmModelConfigDescriptor.getApiKey());
            llmModelConfig.setHipaaCompliant(llmModelConfigDescriptor.isHipaaCompliant());
            llmModelConfig.setProvider(llmModelConfigDescriptor.getProvider());
            llmModelConfig.setBaseUrl(llmModelConfigDescriptor.getBaseUrl());
        });
    }


}
