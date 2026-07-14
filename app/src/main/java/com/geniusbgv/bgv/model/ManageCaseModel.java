package com.geniusbgv.bgv.model;

public class ManageCaseModel {
    String caseId,canName,canMob,canEmail,entryDate,companyId;

    public ManageCaseModel(String caseId, String canName, String canMob, String canEmail, String entryDate,String companyId) {
        this.caseId = caseId;
        this.canName = canName;
        this.canMob = canMob;
        this.canEmail = canEmail;
        this.entryDate = entryDate;
        this.companyId=companyId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCanName() {
        return canName;
    }

    public void setCanName(String canName) {
        this.canName = canName;
    }

    public String getCanMob() {
        return canMob;
    }

    public void setCanMob(String canMob) {
        this.canMob = canMob;
    }

    public String getCanEmail() {
        return canEmail;
    }

    public void setCanEmail(String canEmail) {
        this.canEmail = canEmail;
    }

    public String getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(String entryDate) {
        this.entryDate = entryDate;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }
}
