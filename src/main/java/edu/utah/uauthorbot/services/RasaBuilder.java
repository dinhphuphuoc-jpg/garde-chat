package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.ChatNode;
import edu.utah.uauthorbot.model.NodeTransition;

import java.util.List;

public interface RasaBuilder {
    void buildRasaFiles(List<ChatNode> chatNodeList, List<NodeTransition> nodeTransitionList);
}
