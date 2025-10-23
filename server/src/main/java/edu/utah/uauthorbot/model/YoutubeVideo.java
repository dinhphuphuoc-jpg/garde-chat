package edu.utah.uauthorbot.model;

public class YoutubeVideo {
    private String videoId;
    private boolean allowFastForward;
    private boolean mustWatchUntilEnd;


    public YoutubeVideo() {
    }

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public boolean isAllowFastForward() {
        return allowFastForward;
    }

    public void setAllowFastForward(boolean allowFastForward) {
        this.allowFastForward = allowFastForward;
    }

    public boolean isMustWatchUntilEnd() {
        return mustWatchUntilEnd;
    }

    public void setMustWatchUntilEnd(boolean mustWatchUntilEnd) {
        this.mustWatchUntilEnd = mustWatchUntilEnd;
    }
}
