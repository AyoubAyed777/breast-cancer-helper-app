package com.example.projetmobile.model;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private String messageId;
    private String senderRole; // "User", "AI"
    private String messageText;
    private String timestamp;
    private boolean distressFlag;
    private int userFeedback; // 1-5

    public ChatMessage() {
    }

    public ChatMessage(String messageId, String senderRole, String messageText, String timestamp, boolean distressFlag) {
        this.messageId = messageId;
        this.senderRole = senderRole;
        this.messageText = messageText;
        this.timestamp = timestamp;
        this.distressFlag = distressFlag;
        this.userFeedback = 0;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isDistressFlag() {
        return distressFlag;
    }

    public void setDistressFlag(boolean distressFlag) {
        this.distressFlag = distressFlag;
    }

    public int getUserFeedback() {
        return userFeedback;
    }

    public void setUserFeedback(int userFeedback) {
        this.userFeedback = userFeedback;
    }
}
