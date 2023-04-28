package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.exceptions.ChatbotException;
import edu.utah.uauthorbot.exceptions.enums.ChatbotExceptionErrorMessagesEnum;
import edu.utah.uauthorbot.model.MediaContent;
import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.ChatbotMedia;
import edu.utah.uauthorbot.repository.ChatbotMediaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatbotMediaServiceImpl implements ChatbotMediaService {

    @Autowired
    ChatbotService chatbotService;
    @Autowired
    ChatbotCustodianService chatbotCustodianService;
    @Autowired
    ChatbotMediaRepository chatbotMediaRepository;


    @Override
    public List<ChatbotMedia> getAll(Long chatbotId) throws ChatbotException {
        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            return null;
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);
        return chatbotMediaRepository.findAllByChatbot(chatbot);

    }


    @Override
    public ChatbotMedia getByUrlId(String id, String chatbotUrlId) {
        Long chatbotId = this.chatbotService.getChatbotIdByUrlId(chatbotUrlId);
        return this.getById(id, chatbotId);
    }

    @Override
    public ChatbotMedia getById(String id, Long chatbotId) {
        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            return null;

        return null;
    }

    @Override
    public void create(ChatbotMedia chatbotMedia, Long chatbotId) throws ChatbotException {
        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);

        chatbotMedia.setChatbot(chatbot);
        chatbotMedia.setId(UUID.randomUUID().toString());
        chatbotMediaRepository.save(chatbotMedia);
    }

    @Override
    public void update(ChatbotMedia chatbotMedia, Long chatbotId) throws ChatbotException {
        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);

        //need to make sure the media is present on the current chatbot.
        Optional<ChatbotMedia> chatbotMediaOptional = chatbotMediaRepository.findById(chatbotMedia.getId());
        ChatbotMedia mediaToUpdate = chatbotMediaOptional.isPresent() ? chatbotMediaOptional.get() : null;
        if (chatbotMedia == null || chatbotMedia.getChatbot().getId() != chatbotId) {
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_MEDIA_DOES_NOT_EXIST);
        }

        mediaToUpdate.setMediaContent( chatbotMedia.getMediaContent() );
        mediaToUpdate.setMediaType( chatbotMedia.getMediaType() );
        mediaToUpdate.setLabel( chatbotMedia.getLabel() );

        chatbotMediaRepository.save(mediaToUpdate);

    }

    @Override
    public void delete(String id, Long chatbotId) throws ChatbotException {
        Chatbot chatbot = chatbotService.getChatbotById(chatbotId);
        if (chatbot == null)
            throw new ChatbotException(ChatbotExceptionErrorMessagesEnum.CHATBOT_DOES_NOT_EXIST);
        chatbotCustodianService.verifyLoggedUserIsCustodianOfChatbot(chatbot);
        chatbotMediaRepository.deleteById(id);
    }
}