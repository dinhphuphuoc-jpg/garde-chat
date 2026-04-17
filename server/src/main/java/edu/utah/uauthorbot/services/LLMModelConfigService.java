package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.descriptors.LLMModelConfigDescriptor;
import edu.utah.uauthorbot.model.entities.LLMModelConfig;
import edu.utah.uauthorbot.model.enums.LLMProvider;
import edu.utah.uauthorbot.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class LLMModelConfigService {
    private final LLMModelConfigRepository llmModelConfigRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserService userService;
    private final ChatbotRepository chatbotRepository;

    @Value("${uauthorbot.llmserver.ollama.embed-text-model}")
    private String embedTextModel; // Embed text model
    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerBaseURL;
    @Value("${uauthorbot.llmserver.ollama.supported-models}")
    private String supportedModels; // Comma-separated string from the property file
    @Value("${uauthorbot.llmserver.ollama.entity-detection-default-model}")
    private String entityDetectionDefaultModel; // default model for entity detection
    @Value("#{${uauthorbot.llmserver.openai.supported-models-map}}")
    private Map<String, String> openAiSupportedModelsMap;



    public LLMModelConfigService(
            LLMModelConfigRepository llmModelConfigRepository, UserService userService, ChatbotRepository chatbotRepository) {
        this.llmModelConfigRepository = llmModelConfigRepository;
        this.userService = userService;
        this.chatbotRepository = chatbotRepository;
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

        LLMModelConfig llmModelConfig = LLMModelConfig.builder()
                .id(UUID.randomUUID().toString())
                .configName(llmModelConfigDescriptor.getConfigName())
                .modelName(llmModelConfigDescriptor.getModelName())
                .apiKey(llmModelConfigDescriptor.getApiKey())
                .hipaaCompliant(llmModelConfigDescriptor.isHipaaCompliant())
                .provider(llmModelConfigDescriptor.getProvider())
                .baseUrl(llmModelConfigDescriptor.getBaseUrl())
                .build();

        llmModelConfigRepository.save(llmModelConfig);
        return true;
    }

    public void verifyLoggedUserAdmin() throws ChatbotException {
        if (userService.isLoggedUserAdmin())
            return;
        logger.info("Logged User not an Admin Role.");

        throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_SECURITY_USER_NOT_ADMIN_TO_MANAGE_LLM_CONFIGS);
    }



    public boolean delete(String id) throws ChatbotException {
        verifyLoggedUserAdmin();
        llmModelConfigRepository.findById(id).ifPresent(llmModelConfig -> llmModelConfigRepository.delete(llmModelConfig));
        return true;
    }


//    THE CODE BELOW WAS MEANT TO BE TEMPORARY AND TO BE DELETED.
//    public void importLegacyLocalModelsIfNeeded() {
//        if (!this.llmModelConfigRepository.findAll().isEmpty()) {
//            logger.info("LLM Model Configs found, importing legacy LLM Models is not needed.");
//            return;
//        }
//
//
//        logger.info("Importing legacy local models if needed...");
//        Set<String> supportedModelsSet = new HashSet<>();
//        supportedModelsSet.addAll(Arrays.asList(supportedModels.split(",")));
//        supportedModelsSet.add(embedTextModel);
//        supportedModelsSet.add(entityDetectionDefaultModel);
//
//        List<LLMModelConfig> llmModelConfigs = new ArrayList<>();
//        supportedModelsSet.forEach(supportedModelItem -> {
//            LLMModelConfig llmModelConfig = LLMModelConfig.builder()
//                    .id(UUID.randomUUID().toString())
//                    .configName(supportedModelItem)
//                    .modelName(supportedModelItem)
//                    .apiKey(null)
//                    .hipaaCompliant(false)
//                    .provider(LLMProvider.OLLAMA)
//                    .baseUrl(ollamaServerBaseURL)
//                    .build();
//            llmModelConfigs.add(llmModelConfig);
//        });
//
//        if (!llmModelConfigs.isEmpty()) {
//            logger.info("Imported {} legacy local models.", llmModelConfigs.size());
//            llmModelConfigRepository.saveAll(llmModelConfigs);
//        } else {
//            logger.info("No legacy local models found to import.");
//        }
//
//        //now, import the open ai models for every chatbbot that has an OpenAi api key
//
//        chatbotRepository.findAll().forEach( chatbot -> {
//            List<LLMModelConfigDescriptor> openAiLlmModelConfigs = new ArrayList<>();
//           if (chatbot.getOpenAiApiKey() != null && !chatbot.getOpenAiApiKey().isEmpty() && !chatbot.getOpenAiApiKey().isBlank()) {
//               this.openAiSupportedModelsMap.forEach( (modelKey, modelName) -> {
//                   LLMModelConfigDescriptor llmModelConfigDescriptor = new LLMModelConfigDescriptor(
//                           UUID.randomUUID().toString(),
//                           "openai-"+modelKey,
//                           LLMProvider.OPENAI,
//                           modelKey,
//                           chatbot.getOpenAiApiKey(),
//                           "https://api.openai.com/v1",
//                           false,
//                           false);
//                   openAiLlmModelConfigs.add(llmModelConfigDescriptor);
//               });
//           }
//           chatbot.setLocalLlmModelConfig(openAiLlmModelConfigs);
//           chatbotRepository.save(chatbot);
//        });
//    }




    public LLMModelConfigDescriptor getById(String id, boolean discloseApiKey) throws ChatbotException {
        if (discloseApiKey) {
            verifyLoggedUserAdmin();
        }
        LLMModelConfig llmModelConfig = llmModelConfigRepository.findById(id).orElse(null);
        if (llmModelConfig == null) {return null;}
        return toDescriptor(llmModelConfig, discloseApiKey);
    }

    public LLMModelConfigDescriptor getByConfigName(String configName) throws ChatbotException {
        LLMModelConfig llmModelConfig = llmModelConfigRepository.findByConfigName(configName).orElse(null);
        if (llmModelConfig == null) {return null;}
        return toDescriptor(llmModelConfig, true);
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

//        TODO: THE COMMENTED LINE BELOW WAS MEANT TO BE TEMPORARY AND TO BE DELETED.
//        importLegacyLocalModelsIfNeeded();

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
