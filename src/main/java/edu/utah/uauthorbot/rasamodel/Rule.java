package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Rule implements IRasaBaseModel{
    private String rule;
    private List<Step> steps;


    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("- rule: " + rule);
        sb.append("\n");
        sb.append("  steps:");

        for (Step step : getSteps()) {
            sb.append(step.toYaml());
        }

        return sb.toString();
    }

    public String getRule() {
        return rule;
    }

    public void setRule(String rule) {
        this.rule = rule;
    }

    public List<Step> getSteps() {
        if (steps == null)
            steps = new LinkedList<>();
        return steps;
    }


}
