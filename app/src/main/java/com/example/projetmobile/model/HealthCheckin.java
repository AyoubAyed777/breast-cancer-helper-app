package com.example.projetmobile.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HealthCheckin implements Serializable {
    private String checkinId;
    private String checkinDate;
    private List<String> sideEffects;

    public HealthCheckin() {
        this.sideEffects = new ArrayList<>();
    }

    public HealthCheckin(String checkinId, String checkinDate, List<String> sideEffects) {
        this.checkinId = checkinId;
        this.checkinDate = checkinDate;
        this.sideEffects = sideEffects != null ? sideEffects : new ArrayList<>();
    }

    public String getCheckinId() {
        return checkinId;
    }

    public void setCheckinId(String checkinId) {
        this.checkinId = checkinId;
    }

    public String getCheckinDate() {
        return checkinDate;
    }

    public void setCheckinDate(String checkinDate) {
        this.checkinDate = checkinDate;
    }

    public List<String> getSideEffects() {
        return sideEffects;
    }

    public void setSideEffects(List<String> sideEffects) {
        this.sideEffects = sideEffects;
    }
}
