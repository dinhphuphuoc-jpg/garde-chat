package edu.utah.uauthorbot.model.entities;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.utah.uauthorbot.config.ApplicationContextProvider;
import edu.utah.uauthorbot.model.Transcript;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatus;
import edu.utah.uauthorbot.model.enums.ChatbotSessionStatusReason;
import edu.utah.uauthorbot.services.Serialization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.*;

@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "chatbot_session")
public class ChatbotSession {
    @Id
    private String id; //UUID that identifies the session id

    @ManyToOne(optional = false)
    @JoinColumn(name="chatbot_id",
            foreignKey = @ForeignKey(name = "FK_session_chatbot", foreignKeyDefinition=""))
    Chatbot chatbot;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ChatbotSessionStatus status;
    @Column(name = "status_reason")
    @Enumerated(EnumType.STRING)
    private ChatbotSessionStatusReason statusReason;

    // The mapped transition input means that buttons, if offered,
    // will be offered in a sequence and the chatbot will accept values, 1 for the first button, 2 for the second and so on.
    @Column(name="allow_mapped_transition_input")
    private Boolean allowMappedTransitionInput;

    // If this flag is set, the chatbot will place an extra utterance, on the selected language, to inform the users about the options.
    @Column(name="offer_mapped_transitions_input_utterance")
    private Boolean offerMappedTransitionsInputUtterance;

    @Column(name = "is_anonymous", nullable = false)
    private boolean anonymous;
    @Column(name = "create_ts", nullable = false)
    private Date createTs;
    @Column(name = "start_ts")
    private Date startTs;
    @Column(name = "last_iteraction_ts")
    private Date lastInteractionTs;
    @Column(name = "finish_ts")
    private Date finishTs;

    @Column(name = "start_by")
    private Date startBy;
    @Column(name = "finish_by")
    private Date finishBy;

    @Column(name = "label")
    private String label;

    @Column(name = "profile")
    private String profile;

    @Column(name = "redcap_record_id")
    private String redcapRecordId;

    @Column(name = "initial_intent")
    private String initialIntent;

    @Column(name = "callback")
    private String callbackUrl;

    @Column(name = "persist_sftp_when_closed", nullable = false)
    private boolean persistViaSftpWhenClosed;

    @Column(name = "user_display_name")
    private String userDisplayName;

    @Column(name = "chatbot_display_name")
    private String chatbotDisplayName;

    @Column(name = "launch_ip_address")
    private String launchIpAddress;

    @Column(name = "user_display_avatar", columnDefinition="TEXT")
    private String userDisplayAvatar;

    @Column(name = "chatbot_display_avatar", columnDefinition="TEXT")
    private String chatbotDisplayAvatar;

    @Column(name = "data_slots_json", columnDefinition="TEXT")
    private String dataSlots;

    //@Lob
    @Column(name = "transcript_json", columnDefinition="TEXT")
    private String transcript;

    @Column(name = "previous_session_ids", columnDefinition="TEXT")
    private String previousSessionIds;

    public ChatbotSession() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Chatbot getChatbot() {
        return chatbot;
    }

    public void setChatbot(Chatbot chatbot) {
        this.chatbot = chatbot;
    }

    public ChatbotSessionStatus getStatus() {
        return status;
    }

    public void setStatus(ChatbotSessionStatus status) {
        this.status = status;
    }

    public ChatbotSessionStatusReason getStatusReason() {
        return statusReason;
    }

    public void setStatusReason(ChatbotSessionStatusReason statusReason) {
        this.statusReason = statusReason;
    }

    public Boolean getAllowMappedTransitionInput() {
        if (this.allowMappedTransitionInput == null)
            return false;
        return allowMappedTransitionInput;
    }

    public void setAllowMappedTransitionInput(Boolean allowMappedTransitionInput) {
        this.allowMappedTransitionInput = allowMappedTransitionInput;
    }

    public Boolean getOfferMappedTransitionsInputUtterance() {
        if (this.offerMappedTransitionsInputUtterance == null)
            return false;
        return offerMappedTransitionsInputUtterance;
    }

    public void setOfferMappedTransitionsInputUtterance(Boolean offerMappedTransitionsInputUtterance) {
        this.offerMappedTransitionsInputUtterance = offerMappedTransitionsInputUtterance;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.anonymous = anonymous;
    }

    public Date getCreateTs() {
        return createTs;
    }

    public void setCreateTs(Date createTs) {
        this.createTs = createTs;
    }

    public Date getStartTs() {
        return startTs;
    }

    public void setStartTs(Date startTs) {
        this.startTs = startTs;
    }

    public Date getLastInteractionTs() {
        return lastInteractionTs;
    }

    public void setLastInteractionTs(Date lastInteractionTs) {
        this.lastInteractionTs = lastInteractionTs;
    }

    public Date getFinishTs() {
        return finishTs;
    }

    public void setFinishTs(Date finishTs) {
        this.finishTs = finishTs;
    }

    public Date getStartBy() {
        return startBy;
    }

    public void setStartBy(Date startBy) {
        this.startBy = startBy;
    }

    public Date getFinishBy() {
        return finishBy;
    }

    public void setFinishBy(Date finishBy) {
        this.finishBy = finishBy;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getRedcapRecordId() {
        return redcapRecordId;
    }

    public void setRedcapRecordId(String redcapRecordId) {
        this.redcapRecordId = redcapRecordId;
    }

    public String getInitialIntent() {
        return initialIntent;
    }

    public void setInitialIntent(String initialIntent) {
        this.initialIntent = initialIntent;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callback) {
        this.callbackUrl = callback;
    }

    public boolean isPersistViaSftpWhenClosed() {
        return persistViaSftpWhenClosed;
    }

    public void setPersistViaSftpWhenClosed(boolean persistViaSftpWhenClosed) {
        this.persistViaSftpWhenClosed = persistViaSftpWhenClosed;
    }

    public String getUserDisplayName() {
        return userDisplayName;
    }

    public void setUserDisplayName(String userDisplayName) {
        this.userDisplayName = userDisplayName;
    }

    public String getChatbotDisplayName() {
        return chatbotDisplayName;
    }

    public void setChatbotDisplayName(String chatbotDisplayName) {
        this.chatbotDisplayName = chatbotDisplayName;
    }

    public String getLaunchIpAddress() {
        return launchIpAddress;
    }

    public void setLaunchIpAddress(String launchIpAddress) {
        this.launchIpAddress = launchIpAddress;
    }

    public String getUserDisplayAvatar() {
        return userDisplayAvatar;
    }

    public void setUserDisplayAvatar(String userDisplayAvatar) {
        this.userDisplayAvatar = userDisplayAvatar;
    }

    public String getChatbotDisplayAvatar() {
        return chatbotDisplayAvatar;
    }

    public List<String> getPreviousSessionIds() {
        if (this.previousSessionIds == null || this.previousSessionIds.isBlank() || this.previousSessionIds.isEmpty()) {
            return new ArrayList<String>();
        }
        return Arrays.asList(this.previousSessionIds.split(","));
    }

    public void setPreviousSessionIds(List<String> previousSessionIds) {
        if (previousSessionIds == null || previousSessionIds.isEmpty()) {
            this.previousSessionIds = null;
            return;
        }
        this.previousSessionIds = String.join(",", previousSessionIds);
    }

    public void setChatbotDisplayAvatar(String chatbotDisplayAvatar) {
        this.chatbotDisplayAvatar = chatbotDisplayAvatar;
    }

    public Transcript getTranscript() {
        if (this.transcript == null )
            return null;
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        return serialization.deserializeFromJson(this.transcript, Transcript.class);
    }

    public void setTranscript(Transcript transcript) {
        Serialization serialization = ApplicationContextProvider.getApplicationContext().getBean(Serialization.class);
        this.transcript = serialization.serializePojo(transcript);
    }

    public Map<String, Object> getDataSlots() {
        if (this.dataSlots == null || this.dataSlots.isBlank() )
            return null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(this.dataSlots, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

    public void setDataSlots(Map<String, Object> dataSlots) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            this.dataSlots = objectMapper.writeValueAsString(dataSlots);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing JSON", e);
        }
    }

}
