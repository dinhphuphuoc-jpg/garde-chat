package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Rules implements IRasaBaseModel {
    private static String version = "version: \"3.0\"";
    private List<Rule> rules;

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append(version);

        if (this.getRules().size() > 0) {
            sb.append("\n");
            sb.append("rules:");
            for (Rule rule: getRules()) {
                sb.append(rule.toYaml());
            }
        }

        return sb.toString();
    }

    public List<Rule> getRules() {
        if (rules == null)
            rules = new LinkedList<>();
        return rules;
    }

}
