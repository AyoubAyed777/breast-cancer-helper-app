package com.example.projetmobile.model;

import java.io.Serializable;

public class User implements Serializable {
    private String userPid;
    private String ageBand;
    private String governorate;
    private String preferredLanguage;
    private boolean ageConfirmed18Plus;
    private String registrationDate;

    public User() {
    }

    public User(String userPid, String ageBand, String governorate, String preferredLanguage, boolean ageConfirmed18Plus, String registrationDate) {
        this.userPid = userPid;
        this.ageBand = ageBand;
        this.governorate = governorate;
        this.preferredLanguage = preferredLanguage;
        this.ageConfirmed18Plus = ageConfirmed18Plus;
        this.registrationDate = registrationDate;
    }

    public String getUserPid() {
        return userPid;
    }

    public void setUserPid(String userPid) {
        this.userPid = userPid;
    }

    public String getAgeBand() {
        return ageBand;
    }

    public void setAgeBand(String ageBand) {
        this.ageBand = ageBand;
    }

    public String getGovernorate() {
        return governorate;
    }

    public void setGovernorate(String governorate) {
        this.governorate = governorate;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public boolean isAgeConfirmed18Plus() {
        return ageConfirmed18Plus;
    }

    public void setAgeConfirmed18Plus(boolean ageConfirmed18Plus) {
        this.ageConfirmed18Plus = ageConfirmed18Plus;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
}
