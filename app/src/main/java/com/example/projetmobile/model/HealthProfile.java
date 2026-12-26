package com.example.projetmobile.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HealthProfile implements Serializable {
    private String cancerType;
    private String carePhase;
    private String diagnosisPeriodBand;
    private int diagnosisYear;
    private String facilityType;
    private boolean fertilityInfoInterest;
    private List<String> treatmentTypes;

    public HealthProfile() {
        this.treatmentTypes = new ArrayList<>();
    }

    public HealthProfile(String cancerType, String carePhase, String diagnosisPeriodBand, int diagnosisYear, String facilityType, boolean fertilityInfoInterest, List<String> treatmentTypes) {
        this.cancerType = cancerType;
        this.carePhase = carePhase;
        this.diagnosisPeriodBand = diagnosisPeriodBand;
        this.diagnosisYear = diagnosisYear;
        this.facilityType = facilityType;
        this.fertilityInfoInterest = fertilityInfoInterest;
        this.treatmentTypes = treatmentTypes != null ? treatmentTypes : new ArrayList<>();
    }

    public String getCancerType() {
        return cancerType;
    }

    public void setCancerType(String cancerType) {
        this.cancerType = cancerType;
    }

    public String getCarePhase() {
        return carePhase;
    }

    public void setCarePhase(String carePhase) {
        this.carePhase = carePhase;
    }

    public String getDiagnosisPeriodBand() {
        return diagnosisPeriodBand;
    }

    public void setDiagnosisPeriodBand(String diagnosisPeriodBand) {
        this.diagnosisPeriodBand = diagnosisPeriodBand;
    }

    public int getDiagnosisYear() {
        return diagnosisYear;
    }

    public void setDiagnosisYear(int diagnosisYear) {
        this.diagnosisYear = diagnosisYear;
    }

    public String getFacilityType() {
        return facilityType;
    }

    public void setFacilityType(String facilityType) {
        this.facilityType = facilityType;
    }

    public boolean isFertilityInfoInterest() {
        return fertilityInfoInterest;
    }

    public void setFertilityInfoInterest(boolean fertilityInfoInterest) {
        this.fertilityInfoInterest = fertilityInfoInterest;
    }

    public List<String> getTreatmentTypes() {
        return treatmentTypes;
    }

    public void setTreatmentTypes(List<String> treatmentTypes) {
        this.treatmentTypes = treatmentTypes;
    }
}
