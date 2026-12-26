package com.example.projetmobile.model;

import java.io.Serializable;

public class Consent implements Serializable {
    private String consentId;
    private String consentPurpose; // "Service use", "Health data", "Survey"
    private String consentVersion;
    private String consentStatus;  // "Given", "Withdrawn"
    private String givenAt;

    public Consent() {
    }

    public Consent(String consentId, String consentPurpose, String consentVersion, String consentStatus, String givenAt) {
        this.consentId = consentId;
        this.consentPurpose = consentPurpose;
        this.consentVersion = consentVersion;
        this.consentStatus = consentStatus;
        this.givenAt = givenAt;
    }

    public String getConsentId() {
        return consentId;
    }

    public void setConsentId(String consentId) {
        this.consentId = consentId;
    }

    public String getConsentPurpose() {
        return consentPurpose;
    }

    public void setConsentPurpose(String consentPurpose) {
        this.consentPurpose = consentPurpose;
    }

    public String getConsentVersion() {
        return consentVersion;
    }

    public void setConsentVersion(String consentVersion) {
        this.consentVersion = consentVersion;
    }

    public String getConsentStatus() {
        return consentStatus;
    }

    public void setConsentStatus(String consentStatus) {
        this.consentStatus = consentStatus;
    }

    public String getGivenAt() {
        return givenAt;
    }

    public void setGivenAt(String givenAt) {
        this.givenAt = givenAt;
    }
}
