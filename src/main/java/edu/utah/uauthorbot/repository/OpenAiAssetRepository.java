package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.Chatbot;
import edu.utah.uauthorbot.model.entities.OpenAiAsset;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OpenAiAssetRepository extends CrudRepository<OpenAiAsset, String> {
    List<OpenAiAsset> findAllByChatbot(Chatbot chatbot);
    void deleteAllByChatbot(Chatbot chatbot);

}

