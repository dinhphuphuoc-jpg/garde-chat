package edu.utah.uauthorbot.model;

public class CustomProfileText {
    private ProfileText profileText;

    public CustomProfileText() {
    }

    public CustomProfileText(ProfileText profileText) {
        this.profileText = profileText;
    }

    public ProfileText getProfileText() {
        return profileText;
    }

    public void setProfileText(ProfileText profileText) {
        this.profileText = profileText;
    }
}
