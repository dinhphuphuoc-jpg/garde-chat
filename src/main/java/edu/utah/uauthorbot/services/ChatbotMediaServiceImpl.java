package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.AlternateLanguageMediaContent;
import edu.utah.uauthorbot.model.descriptors.ChatbotDescriptor;
import edu.utah.uauthorbot.model.descriptors.ChatbotMediaDescriptor;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.model.enums.MediaType;
import edu.utah.uauthorbot.repository.ChatbotMediaRepository;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.apache.tomcat.util.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatbotMediaServiceImpl implements ChatbotMediaService {

    private final ChatbotRepository chatbotRepository;
    private final ChatbotCustodianService chatbotCustodianService;
    private final ChatbotMediaRepository chatbotMediaRepository;
    private final DescriptorService descriptorService;
    
    public ChatbotMediaServiceImpl(
            ChatbotRepository chatbotRepository,
            ChatbotCustodianService chatbotCustodianService,
            ChatbotMediaRepository chatbotMediaRepository,
            DescriptorService descriptorService) {
        this.chatbotRepository = chatbotRepository;
        this.chatbotCustodianService = chatbotCustodianService;
        this.chatbotMediaRepository = chatbotMediaRepository;
        this.descriptorService = descriptorService;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public List<ChatbotMediaDescriptor> getAll(Long chatbotId) throws ChatbotException {
        return this.getAllMediaByChatbot(chatbotId, true);
    }


    private List<ChatbotMediaDescriptor> getAllMediaByChatbot(Long chatbotId, boolean enforceCustodianshipVerification) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        Chatbot chatbot = descriptorService.buildChatbot(chatbotDescriptor);
        if (chatbot == null)
            return null;
        if (enforceCustodianshipVerification)
            chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);

        List<ChatbotMediaDescriptor> chatbotMediaDescriptors = new ArrayList<>();
        chatbotMediaRepository.findAllByChatbot(chatbot).stream().forEach( chatbotMedia -> {
            chatbotMediaDescriptors.add(new ChatbotMediaDescriptor(chatbotMedia));
        } );
        return chatbotMediaDescriptors;
    }




    @Override
    public ChatbotMediaDescriptor getByUrlId(String id, String chatbotUrlId) {
        Long chatbotId = this.chatbotRepository.findChatbotByUrlId(chatbotUrlId).get().getId();
        return this.getById(id, chatbotId);
    }

    @Override
    public ChatbotMediaDescriptor getById(String id, Long chatbotId) {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            return null;
        Optional<ChatbotMedia> optionalChatbotMedia = this.chatbotMediaRepository.findById(id);
        if (optionalChatbotMedia.isEmpty()) {
            return null;
        }
        ChatbotMedia chatbotMedia = optionalChatbotMedia.get();
        if (chatbotMedia.getChatbot().getId() != chatbotId)
            return null;

        return new ChatbotMediaDescriptor(chatbotMedia);
    }

    @Override
    public Object getMediaContentByName(String name, Long chatbotId, String language)  {
        List<ChatbotMediaDescriptor> chatbotMediaList = null;
        try {
            chatbotMediaList = this.getAllMediaByChatbot(chatbotId, false);
        } catch (ChatbotException ex) {
            //should never get here as we are not enforcing custodianship of the bot.
        }
        if (chatbotMediaList == null)
            return null;
        Optional<ChatbotMediaDescriptor> chatbotMediaDescriptorOptional = chatbotMediaList.stream().filter(cm -> cm.getName().equals(name)).findFirst();
        if (!chatbotMediaDescriptorOptional.isPresent())
            return null;

        ChatbotMediaDescriptor chatbotMediaDescriptor = chatbotMediaDescriptorOptional.get();

        String mediaContent = chatbotMediaDescriptor.getMediaContent().getDefaultContent();

        if (language != null && !language.isEmpty() && !language.isBlank()) {
            //check if the media has the content on the languange if not return the default content.
            Optional<AlternateLanguageMediaContent> alternateLanguageMediaContentOptional = chatbotMediaDescriptor.getMediaContent().getAlternateLanguageMediaContentList().stream().filter(md -> md.getLanguage().equals(language)).findFirst();
            if (alternateLanguageMediaContentOptional.isPresent()) {
                mediaContent = alternateLanguageMediaContentOptional.get().getContent();
            }
        }


        if (chatbotMediaDescriptor.getMediaType() == MediaType.IMAGE) {
            mediaContent = mediaContent.substring( mediaContent.indexOf(",") );
            return Base64.decodeBase64( mediaContent );

            //String mediaContent = this.chatbotMediaService.getMediaContentByName(mediaName, chatbotId, language);
            //        mediaContent = mediaContent.replace("data:image/png;base64,", "");
            //        if (mediaContent == null) {
            //            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            //        }
            //        return new ResponseEntity<>(Base64.decodeBase64( mediaContent ), HttpStatus.OK);
        }


        return mediaContent;
    }

    @Override
    public void create(ChatbotMediaDescriptor chatbotMediaDescriptor, Long chatbotId, boolean enforceCustodianshipCheck) throws ChatbotException {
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

    @Override
    public void update(ChatbotMediaDescriptor chatbotMediaDescriptor, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));
        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);

        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);


        //need to make sure the media is present on the current chatbot.
        Optional<ChatbotMedia> chatbotMediaOptional = chatbotMediaRepository.findById(chatbotMediaDescriptor.getId());
        ChatbotMedia mediaToUpdate = chatbotMediaOptional.isPresent() ? chatbotMediaOptional.get() : null;
        if (mediaToUpdate == null || mediaToUpdate.getChatbot().getId() != chatbotId) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DOES_NOT_EXIST);
        }

        mediaToUpdate.setMediaContent( chatbotMediaDescriptor.getMediaContent() );
        mediaToUpdate.setMediaType( chatbotMediaDescriptor.getMediaType() );
        mediaToUpdate.setName( chatbotMediaDescriptor.getName() );

        chatbotMediaRepository.save(mediaToUpdate);
    }

    @Override
    public void delete(String id, Long chatbotId) throws ChatbotException {
        ChatbotDescriptor chatbotDescriptor = descriptorService.buildChatbotDescriptor( chatbotRepository.findById(chatbotId).orElse(null));

        if (chatbotDescriptor == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbotDescriptor);
        chatbotCustodianService.verifyIfChatbotEditingIsCheckedOutByLoggedUser(chatbotDescriptor);

        chatbotMediaRepository.deleteById(id);
    }

    @Override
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