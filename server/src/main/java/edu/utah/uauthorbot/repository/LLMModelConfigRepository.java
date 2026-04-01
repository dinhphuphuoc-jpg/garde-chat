package edu.utah.uauthorbot.repository;

import edu.utah.uauthorbot.model.entities.AccessToken;
import edu.utah.uauthorbot.model.entities.LLMModelConfig;
import edu.utah.uauthorbot.model.enums.LLMProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LLMModelConfigRepository extends JpaRepository<LLMModelConfig, String> {
    Optional<LLMModelConfig> findByModelName(String modelName);
    Optional<LLMModelConfig> findByConfigName(String configName);

    List<LLMModelConfig> findAllByProvider(LLMProvider llmProvider);
}

