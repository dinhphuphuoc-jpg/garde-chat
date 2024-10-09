package edu.utah.uauthorbot.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MediaContent {
    private Object defaultContent;
    private List<AlternateLanguageMediaContent> alternateLanguageMediaContentList;

    public MediaContent() {
    }

    public Object getDefaultContent() {
        return defaultContent;
    }

    public void setDefaultContent(Object defaultContent) {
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
