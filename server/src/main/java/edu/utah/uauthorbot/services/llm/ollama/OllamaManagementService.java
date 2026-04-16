package edu.utah.uauthorbot.services.llm.ollama;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.OllamaLlmModel;
import edu.utah.uauthorbot.model.descriptors.OllamaDescriptor;
import edu.utah.uauthorbot.services.Serialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class OllamaManagementService {

    private final RestTemplate restTemplate;
    private final Serialization serialization;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Value("${uauthorbot.llmserver.ollama.url}")
    private String ollamaServerUrl;
    @Value("${uauthorbot.llmserver.ollama.embed-text-model}")
    private String embedTextModel; // Embed text model
    @Value("${uauthorbot.llmserver.ollama.supported-models}")
    private String supportedModels; // Comma-separated string from the property file


    public OllamaManagementService(RestTemplate restTemplate, Serialization serialization) {
        this.restTemplate = restTemplate;
        this.serialization = serialization;
    }

    /**
     * Adds to the {@code modelsAvailableToInstall} list of the provided {@code LlmModelsDescriptor}
     * any supported models not already present in the {@code models} list of the descriptor.
     *
     * @param ollamaDescriptor the descriptor containing the lists of models and the models available to install
     */
    private void decorateDescriptorWithModelsAvailableToInstall(OllamaDescriptor ollamaDescriptor) {
        List<String> supportedModelsList = new ArrayList<>(Arrays.asList(this.supportedModels.split(",")));
        supportedModelsList.add(this.embedTextModel);

        supportedModelsList.forEach(supportedModelItem -> {
            if (ollamaDescriptor.getModels().stream().noneMatch(llmModel -> llmModel.getName().equals(supportedModelItem) )) {
                ollamaDescriptor.getModelsAvailableToInstall().add(supportedModelItem);
            }
        });
    }

    /**
     * Retrieves the list of available LLM models from the configured Ollama server.
     * The method fetches models by making a GET request to the Ollama server's API,
     * parses the response, and constructs an {@link OllamaDescriptor} containing
     * details of the models and their attributes.
     *
     * @return an {@link OllamaDescriptor} containing details of available LLM models
     *         and a list of models that are supported but not yet installed.
     * @throws ChatbotException if an error occurs while communicating with the Ollama server
     *         or processing the response.
     */
    public OllamaDescriptor getLlmModels() throws ChatbotException {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(ollamaServerUrl + "/api/tags",
                            HttpMethod.GET,
                            entity,
                            String.class);

            String responseBody = response.getBody();
            Map<String, List<Map<String,Object>>> modelListMap = serialization.deserializeFromJson(responseBody, Map.class);
            List<Map<String,Object>> objectList = modelListMap.get("models");

            OllamaDescriptor ollamaDescriptor = new OllamaDescriptor();
            ollamaDescriptor.setOllamaServerUrl(ollamaServerUrl);
            for (Map<String, Object> objectMap : objectList) {
                OllamaLlmModel llmModel = new OllamaLlmModel();
                llmModel.setName(objectMap.get("name").toString());
                llmModel.setModel(objectMap.get("model").toString());
                llmModel.setModifiedAt(objectMap.get("modified_at").toString());
                llmModel.setSize(Double.parseDouble( objectMap.get("size").toString()) );
                ollamaDescriptor.getModels().add(llmModel);
            }

            decorateDescriptorWithModelsAvailableToInstall(ollamaDescriptor);
            return ollamaDescriptor;
        } catch (Exception exception) {
            logger.error("Error retrieving the list of models from a Ollama server." + exception.getMessage(), exception);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_ERROR);
        }
    }

    public void installModel(String modelName) throws ChatbotException {
        try {
            // Set the headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json"); // Specify the content type

            String requestBody = String.format("""
            {
                "model": "%s"
            }
            """, modelName);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(ollamaServerUrl + "/api/pull",
                            HttpMethod.POST,
                            entity,
                            String.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                logger.error("Error when pulling model " + modelName + " to install in Ollama server.");
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_ERROR);
            }

        } catch (Exception exception) {
            logger.error("Error when pulling model "+modelName+" to install in Ollama server." + exception.getMessage(), exception);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_ERROR);
        }
    }

    public void uninstallModel(String modelName) throws ChatbotException {
        try {

            if (modelName.equalsIgnoreCase(this.embedTextModel)) {
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_UNABLE_TO_REMOVE_TEXT_EMBED_MODEL);
            }

            // Set the headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json"); // Specify the content type

            String requestBody = String.format("""
            {
                "model": "%s"
            }
            """, modelName);


            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(ollamaServerUrl + "/api/delete",
                            HttpMethod.DELETE,
                            entity,
                            String.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                logger.error("Error removing model " + modelName + " from Ollama server.");
                throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_ERROR);
            }

        } catch (ChatbotException exception) {
            throw exception;
        } catch (Exception exception) {
            logger.error("Error removing model "+modelName+" from a Ollama server." + exception.getMessage(), exception);
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_LLM_OLLAMA_SERVER_ERROR);
        }
    }


}
