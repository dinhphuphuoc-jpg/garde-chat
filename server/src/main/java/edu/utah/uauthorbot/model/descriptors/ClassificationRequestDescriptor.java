package edu.utah.uauthorbot.model.descriptors;

import java.util.List;
import java.util.Map;

public class ClassificationRequestDescriptor {
    private String text;
    private Map<String, List<String>> categories;

    public ClassificationRequestDescriptor() {
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Map<String, List<String>> getCategories() {
        return categories;
    }

    public void setCategories(Map<String, List<String>> categories) {
        this.categories = categories;
    }
}
