package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.StorySummaryMap;
import edu.utah.uauthorbot.model.actions.ActionRequest;
import edu.utah.uauthorbot.model.actions.ActionResponse;

public interface ActionService {
    ActionResponse runAction(ActionRequest actionRequest);
}
