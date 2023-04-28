package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.List;

public class MediaContent {
    private String defaultContent;
    private List<AlternateLanguageMediaContent> alternateLanguageMediaContentList;

    public MediaContent() {
    }

    public String getDefaultContent() {
        return defaultContent;
    }

    public void setDefaultContent(String defaultContent) {
        this.defaultContent = defaultContent;
    }

    public List<AlternateLanguageMediaContent> getAlternateLanguageMediaContentList() {
        if (this.alternateLanguageMediaContentList == null) {
            this.alternateLanguageMediaContentList = new ArrayList<>();
        }
        return alternateLanguageMediaContentList;
    }

    public void setAlternateLanguageMediaContentList(List<AlternateLanguageMediaContent> alternateLanguageMediaContentList) {
        this.alternateLanguageMediaContentList = alternateLanguageMediaContentList;
    }
}
