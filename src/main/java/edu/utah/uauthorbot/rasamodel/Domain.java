package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Domain implements IRasaBaseModel{
    private static String version = "version: '3.0'";
    private List<String> intents;
    private List<Response> responses;

    public Domain() {
    }

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();

        sb.append(version);
        sb.append("\n");
        sb.append("session_config:");
        sb.append("\n");
        sb.append("  session_expiration_time: 60");
        sb.append("\n");
        sb.append("  carry_over_slots_to_new_session: true");

        if (this.getIntents().size() > 0) {
            sb.append("\n");
            sb.append("intents:");
            for (String intent : getIntents()) {
                sb.append("\n");
                sb.append("- " + intent);
            }
        }

        if (this.getResponses().size() > 0) {
            sb.append("\n");
            sb.append("responses:");
            for (Response response : getResponses()) {
                sb.append(response.toYaml());
            }
        }
        return sb.toString();
    }

    public List<String> getIntents() {
        if (this.intents == null)
            this.intents = new LinkedList<>();
        return intents;
    }

    public List<Response> getResponses() {
        if (responses == null) {
            this.responses = new LinkedList<>();
        }
        return responses;
    }

}
