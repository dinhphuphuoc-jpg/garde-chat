package edu.utah.uauthorbot.model.descriptors;


public class ChatbotEditLockDescriptor {
    private String id;
    private String username;
    private Long lockedTs;

    public ChatbotEditLockDescriptor(String id, String username, Long lockedTs) {
        this.id = id;
        this.username = username;
        this.lockedTs = lockedTs;
    }

    public ChatbotEditLockDescriptor() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getLockedTs() {
        return lockedTs;
    }

    public void setLockedTs(Long lockedTs) {
        this.lockedTs = lockedTs;
    }
}
