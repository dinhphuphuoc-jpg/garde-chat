package edu.utah.uauthorbot.model.actions;

public class RegisteredAction {
    private String name;

    public RegisteredAction() {
    }

    public RegisteredAction(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
