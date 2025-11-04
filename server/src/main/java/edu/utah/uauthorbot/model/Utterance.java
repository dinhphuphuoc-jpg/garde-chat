package edu.utah.uauthorbot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Utterance {
    private String id;
    private String utteranceText;
    private List<AlternateLanguageEntry> alternateLanguageArray;
    private String mediaName;
    private String profile;
    private Boolean userPause;

    public Utterance() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUtteranceText() {
        return utteranceText;
    }

    public void setUtteranceText(String utteranceText) {
        this.utteranceText = utteranceText;
    }

    public List<AlternateLanguageEntry> getAlternateLanguageArray() {
        if (this.alternateLanguageArray == null)
            this.alternateLanguageArray = new ArrayList<>();
        return alternateLanguageArray;
    }

    public void setAlternateLanguageArray(List<AlternateLanguageEntry> alternateLanguageArray) {
        this.alternateLanguageArray = alternateLanguageArray;
    }

    public String getMediaName() {
        return mediaName;
    }

    public void setMediaName(String mediaName) {
        this.mediaName = mediaName;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public Boolean getUserPause() {
        if (userPause == null) return false;
        return userPause;
    }

    public void setUserPause(Boolean userPause) {
        if (userPause == null) userPause = false;
        this.userPause = userPause;
    }
}
