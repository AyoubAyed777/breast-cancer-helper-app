package com.example.projetmobile.model;

import java.io.Serializable;

public class KbItem implements Serializable {
    private String contentId;
    private String title;
    private String topic;
    private String contentText;
    private String language;
    private String sourceType;
    private String sourceReference;
    private String evidenceLevel;
    private String approvalStatus;
    private String reviewDate;

    public KbItem() {
    }

    public KbItem(String contentId, String title, String topic, String contentText, String language, String sourceType, String sourceReference, String evidenceLevel, String approvalStatus, String reviewDate) {
        this.contentId = contentId;
        this.title = title;
        this.topic = topic;
        this.contentText = contentText;
        this.language = language;
        this.sourceType = sourceType;
        this.sourceReference = sourceReference;
        this.evidenceLevel = evidenceLevel;
        this.approvalStatus = approvalStatus;
        this.reviewDate = reviewDate;
    }

    public String getContentId() {
        return contentId;
    }

    public void setContentId(String contentId) {
        this.contentId = contentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceReference() {
        return sourceReference;
    }

    public void setSourceReference(String sourceReference) {
        this.sourceReference = sourceReference;
    }

    public String getEvidenceLevel() {
        return evidenceLevel;
    }

    public void setEvidenceLevel(String evidenceLevel) {
        this.evidenceLevel = evidenceLevel;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
        this.reviewDate = reviewDate;
    }
}
