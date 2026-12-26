package com.example.projetmobile.model;

import java.io.Serializable;

public class SafetyEvent implements Serializable {
    private String eventId;
    private String triggerType;
    private String severity; // Low, Medium, High, Critical
    private String actionTaken;
    private String status;   // Open, In progress, Resolved, Closed
    private String flaggedAt;

    public SafetyEvent() {
    }

    public SafetyEvent(String eventId, String triggerType, String severity, String actionTaken, String status, String flaggedAt) {
        this.eventId = eventId;
        this.triggerType = triggerType;
        this.severity = severity;
        this.actionTaken = actionTaken;
        this.status = status;
        this.flaggedAt = flaggedAt;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getTriggerType() {
        return triggerType;
    }

    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFlaggedAt() {
        return flaggedAt;
    }

    public void setFlaggedAt(String flaggedAt) {
        this.flaggedAt = flaggedAt;
    }
}
