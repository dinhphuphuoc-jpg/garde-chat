package edu.utah.uauthorbot.model.events;

import java.sql.Timestamp;
import java.time.Instant;

public abstract class Event {
    protected final String event;
    protected final Long timestamp;

    public Event(String event, Timestamp timestamp) {
        this.event = event;
        this.timestamp = timestamp != null ? timestamp.getTime() : null;
    }

    public Event(String event) {
        this.event = event;
        this.timestamp = Timestamp.from(Instant.now()).getTime();
    }


    public String getEvent() {
        return this.event;
    }

    public Long getTimestamp() {
        return this.timestamp;
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (!(o instanceof Event)) {
            return false;
        } else {
            Event other = (Event)o;
            if (!other.canEqual(this)) {
                return false;
            } else {
                Object this$event = this.getEvent();
                Object other$event = other.getEvent();
                if (this$event == null) {
                    if (other$event != null) {
                        return false;
                    }
                } else if (!this$event.equals(other$event)) {
                    return false;
                }

                Object this$timestamp = this.getTimestamp();
                Object other$timestamp = other.getTimestamp();
                if (this$timestamp == null) {
                    if (other$timestamp != null) {
                        return false;
                    }
                } else if (!this$timestamp.equals(other$timestamp)) {
                    return false;
                }

                return true;
            }
        }
    }

    protected boolean canEqual(Object other) {
        return other instanceof Event;
    }

    public int hashCode() {
        int result = 1;
        Object $event = this.getEvent();
        result = result * 59 + ($event == null ? 43 : $event.hashCode());
        Object $timestamp = this.getTimestamp();
        result = result * 59 + ($timestamp == null ? 43 : $timestamp.hashCode());
        return result;
    }
}
