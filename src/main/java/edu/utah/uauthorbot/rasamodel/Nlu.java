package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Nlu implements IRasaBaseModel{
    private static String version = "version: \"3.1\"";
    private List<Intent> intents;

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append(version);
        sb.append("\nnlu:");
        for (Intent intent : intents) {
            sb.append(intent.toYaml());
        }
        return sb.toString();
    }

    public static String getVersion() {
        return version;
    }

    public static void setVersion(String version) {
        Nlu.version = version;
    }

    public List<Intent> getIntents() {
        if (intents == null)
            intents = new LinkedList<>();
        return intents;
    }

    public void setIntents(List<Intent> intents) {
        this.intents = intents;
    }
}
