package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Intent implements IRasaBaseModel{
    private String intent;
    private List<String> examples;

    public Intent() {
    }

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("- intent: " + this.intent);
        if (examples.size() > 0) {
            sb.append("\n  examples: |");
            for (String example: examples) {
                sb.append("\n    - " + example);
            }
        }
        return sb.toString();
    }


    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public List<String> getExamples() {
        if (examples == null)
            examples = new LinkedList<>();
        return examples;
    }

    public void setExamples(List<String> examples) {
        this.examples = examples;
    }
}
