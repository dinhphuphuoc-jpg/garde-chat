package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.actions.ActionRequest;

public interface TranscriptService {
    Transcript generateTranscript(ActionRequest actionRequest);
}
