package com.example.projetmobile.model;

import java.io.Serializable;
import java.util.List;

public class Organisation implements Serializable {
    private String orgId;
    private String orgName;
    private String serviceType; // Oncologie, Psychologique, Juridique, Fertilité, Financier, CNAM, etc.
    private String governorate;
    private String contactPhone;
    private String address;
    private String cost;
    private String verifiedDate;
    private List<String> languages;

    public Organisation() {
    }

    public Organisation(String orgId, String orgName, String serviceType, String governorate, String contactPhone, String address, String cost, String verifiedDate, List<String> languages) {
        this.orgId = orgId;
        this.orgName = orgName;
        this.serviceType = serviceType;
        this.governorate = governorate;
        this.contactPhone = contactPhone;
        this.address = address;
        this.cost = cost;
        this.verifiedDate = verifiedDate;
        this.languages = languages;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getGovernorate() {
        return governorate;
    }

    public void setGovernorate(String governorate) {
        this.governorate = governorate;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCost() {
        return cost;
    }

    public void setCost(String cost) {
        this.cost = cost;
    }

    public String getVerifiedDate() {
        return verifiedDate;
    }

    public void setVerifiedDate(String verifiedDate) {
        this.verifiedDate = verifiedDate;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }
}
