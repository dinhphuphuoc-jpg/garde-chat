package edu.utah.uauthorbot.rasamodel;

import java.util.LinkedList;
import java.util.List;

public class Stories implements IRasaBaseModel {
    private static String version = "version: \"3.0\"";
    private List<Story> stories;

    @Override
    public String toYaml() {
        StringBuilder sb = new StringBuilder();
        sb.append(version);

        if (this.getStories().size() > 0) {
            sb.append("\n");
            sb.append("stories:");
            for (Story story: getStories()) {
                sb.append(story.toYaml());
            }
        }

        return sb.toString();
    }

    public List<Story> getStories() {
        if (stories == null)
            stories = new LinkedList<>();
        return stories;
    }

}
