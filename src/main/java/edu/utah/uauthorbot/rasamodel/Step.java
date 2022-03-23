package edu.utah.uauthorbot.rasamodel;

public class Step implements IRasaBaseModel {
    private String intent;
    private String action;


    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        if (intent != null) {
            sb.append("  - intent: " + intent);
        } else if (action != null) {
            sb.append("  - action: " + action);
        }
        return sb.toString();
    }

    public String getIntent() { return intent; }

    public String getAction() { return action; }

    public static Step buildIntent(String intent) {
        Step step = new Step();
        step.intent = intent;
        return step;
    }

    public static Step buildAction(String action) {
        Step step = new Step();
        step.action = action;
        return step;
    }

}
