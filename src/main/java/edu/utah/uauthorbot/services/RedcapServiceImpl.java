package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.RedcapAccount;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotSession;
import edu.utah.uauthorbot.repository.ChatbotSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RedcapServiceImpl implements RedcapService{

    private final ChatbotSessionRepository chatbotSessionRepository;
    private final RestTemplate restTemplate;
    private final Serialization serialization;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public RedcapServiceImpl(ChatbotSessionRepository chatbotSessionRepository, RestTemplate restTemplate, Serialization serialization) {
        this.chatbotSessionRepository = chatbotSessionRepository;
        this.restTemplate = restTemplate;
        this.serialization = serialization;
    }

    @Override
    public Map<String, Object> getRedcapRecord(String serverApiUrl, String apiToken, String recordId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("token", apiToken);
            params.add("content", "record");
            params.add("action", "export");
            params.add("format", "json");
            params.add("type", "flat");
            params.add("csvDelimiter", "");
            List<String> recordList = new ArrayList<>();
            recordList.add(recordId);
            params.addAll("records", recordList);
            params.add("rawOrLabel", "label");
            params.add("rawOrLabelHeaders", "raw");
            params.add("exportCheckboxLabel", "false");
            params.add("exportSurveyFields", "false");
            params.add("exportDataAccessGroups", "false");
            params.add("returnFormat", "json");


            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(serverApiUrl,
                            HttpMethod.POST,
                            entity,
                            String.class);

            String responseBody = response.getBody();

            List<Map> contentMap = serialization.deserializeListFromJson(responseBody, Map.class);

            return contentMap.get(0); //here we assume we have only one element in the Array. This may not be true for other types of REDCap forms.
        } catch (Exception exception) {
            logger.error("Error retrieving Redcap for Record ID: " + recordId + ". REDCap API URL: "+ serverApiUrl);
            return null;
        }
    }

    @Override
    public void setRedcapRecord(String serverApiUrl, String apiToken, String recordId, Map<String, Object> record) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("token", apiToken);
            params.add("content", "record");
            params.add("action", "import");
            params.add("format", "json");
            params.add("type", "flat");
            params.add("overwriteBehavior", "normal");
            params.add("forceAutoNumber", "false");
            params.add("returnContent", "count");
            params.add("returnFormat", "json");
            List<Map<String, Object>> recordList = new ArrayList<>();
            recordList.add(record);
            params.add("data", serialization.serializePojo(recordList));


            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(serverApiUrl,
                            HttpMethod.POST,
                            entity,
                            String.class);

            String responseBody = response.getBody();

            List<Map> contentMap = serialization.deserializeListFromJson(responseBody, Map.class);

//            return contentMap.get(0); //here we assume we have only one element in the Array. This may not be true for other types of REDCap forms.
        } catch (Exception exception) {
            logger.error("Error saving record in REDCap. Record ID: " + recordId + ". REDCap API URL: "+ serverApiUrl);
//            return null;
        }
    }



}
