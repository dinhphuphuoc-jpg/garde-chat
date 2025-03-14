package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.AlternateLanguageMediaContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.repository.ChatbotMediaRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.apache.tomcat.util.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatbotMediaService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final ChatbotMediaRepository chatbotMediaRepository;
    private final DescriptorService descriptorService;
    private final Serialization serialization;
    
    public ChatbotMediaService(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotMediaRepository chatbotMediaRepository,
            DescriptorService descriptorService, Serialization serialization) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotMediaRepository = chatbotMediaRepository;
        this.descriptorService = descriptorService;
        this.serialization = serialization;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    
    public List<ChatbotMediaDescriptor> getAll(String chatbotId) throws ChatbotException {
        return this.getAllMediaByChatbot(chatbotId);
    }


    private List<ChatbotMediaDescriptor> getAllMediaByChatbot(String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        Chatbot chatbot = descriptorService.buildChatbot(chatbotDescriptor);
        if (chatbot == null)
            return null;
//        if (enforceCustodianshipVerification)
//            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        List<ChatbotMediaDescriptor> chatbotMediaDescriptors = new ArrayList<>();
        chatbotMediaRepository.findAllByChatbot(chatbot).stream().forEach( chatbotMedia -> {
            chatbotMediaDescriptors.add(new ChatbotMediaDescriptor(chatbotMedia));
        } );
        return chatbotMediaDescriptors;
    }




    
    public ChatbotMediaDescriptor getByUrlId(String id, String chatbotUrlId) {
        String chatbotId = this.chatbotRepository.findChatbotByUrlId(chatbotUrlId).get().getId();
        return this.getById(id, chatbotId);
    }

    
    public ChatbotMediaDescriptor getById(String id, String chatbotId) {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            return null;
        Optional<ChatbotMedia> optionalChatbotMedia = this.chatbotMediaRepository.findById(id);
        if (optionalChatbotMedia.isEmpty()) {
            return null;
        }
        ChatbotMedia chatbotMedia = optionalChatbotMedia.get();
        if (!chatbotId.equals( chatbotMedia.getChatbot().getId()))
            return null;

        return new ChatbotMediaDescriptor(chatbotMedia);
    }
    
    public Map<String,Object> getMediaContentByName(String name, String chatbotId, String language) throws ChatbotException {
        List<ChatbotMediaDescriptor> chatbotMediaList = null;
        try {
            chatbotMediaList = this.getAllMediaByChatbot(chatbotId);
        } catch (ChatbotException ex) {
            //should never get here as we are not enforcing custodianship of the bot.
        }
        if (chatbotMediaList == null)
            return null;
        ChatbotMediaDescriptor chatbotMediaDescriptor = chatbotMediaList.stream().filter(cm -> cm.getName().equals(name)).findFirst().orElse(null);
        if (chatbotMediaDescriptor == null)
            return null;

        switch (chatbotMediaDescriptor.getMediaType()) {
            case IMAGE:
                String mediaContentRaw = (String)chatbotMediaDescriptor.getMediaContent().getDefaultContent();
                if (language != null && !language.isEmpty() && !language.isBlank()) {
                    //check if the media has the content on the languange if not return the default content.
                    Optional<AlternateLanguageMediaContent> alternateLanguageMediaContentOptional = chatbotMediaDescriptor.getMediaContent().getAlternateLanguageMediaContentList().stream().filter(md -> md.getLanguage().equals(language)).findFirst();
                    if (alternateLanguageMediaContentOptional.isPresent()) {
                        mediaContentRaw = (String)alternateLanguageMediaContentOptional.get().getContent();
                    }
                }
                String mediaContent = mediaContentRaw.substring( mediaContentRaw.indexOf(",") );
                String mimeType = this.getMimeType(mediaContentRaw);
                Map<String,Object> mediaContentMap = new HashMap<>();
                mediaContentMap.put("mimeType",  mimeType);
                mediaContentMap.put("content", Base64.decodeBase64(mediaContent));
                return mediaContentMap;
//            break;
            case YOUTUBE_VIDEO:
                //do nothing, because we don't provide de video itself, that is streamed straight from youtube
                break;
            case VIMEO_VIDEO:
                //do nothing, because we don't provide de video itself, that is streamed straight from Vimeo
                break;
            default:
                logger.error("Found an unrecognized media type: " + chatbotMediaDescriptor.getMediaType());
                break;
        }
        logger.error("Should never reached this code. when getting media content. ");
        return null;
    }


    /**
     * Determines the MIME type from a given Base64-encoded string. If the Base64 string
     * contains a "data:" prefix, it extracts the MIME type; otherwise, it defaults to
     * "application/octet-stream".
     *
     * @param base64String the Base64-encoded string potentially containing a MIME type
     *                     in the "data:" prefix
     * @return the MIME type extracted from the Base64 string, or "application/octet-stream"
     *         if no valid "data:" prefix is found
     */
    private String getMimeType(String base64String) {
        String mimeType = "application/octet-stream"; //default mime Type
        if (base64String.startsWith("data:")) {
            mimeType = base64String.substring(5, base64String.indexOf(';'));
        }
        return mimeType;
    }



    public void create(ChatbotMediaDescriptor chatbotMediaDescriptor, String chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);

        Chatbot chatbot = descriptorService.buildChatbot(chatbotDescriptor);

        if (enforceCustodianshipCheck) {
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        }
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);

        ChatbotMedia chatbotMedia = new ChatbotMedia(chatbotMediaDescriptor);
        chatbotMedia.setChatbot(chatbot);
        chatbotMedia.setId(UUID.randomUUID().toString());
        try {
            chatbotMediaRepository.save(chatbotMedia);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Error creating chatbot media.", ex.getMessage());
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DUPLICATED_LABEL);
        } catch (Exception ex) {
            logger.error("Error creating chatbot media.", ex.getMessage());
        }


    }

    
    public void update(ChatbotMediaDescriptor chatbotMediaDescriptor, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);

        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);


        //need to make sure the media is present on the current chatbot.
        Optional<ChatbotMedia> chatbotMediaOptional = chatbotMediaRepository.findById(chatbotMediaDescriptor.getId());
        ChatbotMedia mediaToUpdate = chatbotMediaOptional.isPresent() ? chatbotMediaOptional.get() : null;
        if (mediaToUpdate == null || !chatbotId.equals( mediaToUpdate.getChatbot().getId())) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DOES_NOT_EXIST);
        }

        mediaToUpdate.setMediaContent( chatbotMediaDescriptor.getMediaContent() );
        mediaToUpdate.setMediaType( chatbotMediaDescriptor.getMediaType() );
        mediaToUpdate.setName( chatbotMediaDescriptor.getName() );

        chatbotMediaRepository.save(mediaToUpdate);
    }

    
    public void delete(String id, String chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));

        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);

        chatbotMediaRepository.deleteById(id);
    }

    
    public void deleteAll(Chatbot chatbot, boolean enforceCustodianshipCheck) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor(chatbot);
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        if (enforceCustodianshipCheck)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);
        chatbotMediaRepository.deleteAllByChatbot(chatbot);
    }
}