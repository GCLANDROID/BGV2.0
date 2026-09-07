package com.geniusbgv.bgv.model;

//import com.fasterxml.jackson.annotation.JsonProperty;

public class EmployeeHistoryModel {
    public String $id;
    public String employmentId;
    public String employerName;
    public String postingLocation;
    public String contactNo;
    public String employeeCode;
    public String designation;
    public String department;
    public String position;
    public String dOJ;
    public String dOL;
    public String lastCTC;
    public String managerName;
    public String managerContact;
    public String managerEmail;
    public String hRName;
    public String hREmail;
    public String hRContact;
    public String offerLetter;
    public String paySlip;
    public String releaseLetter;
    public String anyother;
    public String UANNumber;
    public String AnyOtherDocName;
    public int CurrentEmployerConsent;

    public EmployeeHistoryModel(String $id, String employmentId,String employerName, String postingLocation, String contactNo, String employeeCode, String designation, String department, String position, String dOJ, String dOL, String lastCTC, String managerName, String managerContact, String managerEmail, String hRName, String hREmail, String hRContact, String offerLetter, String paySlip, String releaseLetter, String anyother,String UANNumber,String AnyOtherDocName,int CurrentEmployerConsent) {
        this.$id = $id;
        this.employmentId = employmentId;
        this.employerName = employerName;
        this.postingLocation = postingLocation;
        this.contactNo = contactNo;
        this.employeeCode = employeeCode;
        this.designation = designation;
        this.department = department;
        this.position = position;
        this.dOJ = dOJ;
        this.dOL = dOL;
        this.lastCTC = lastCTC;
        this.managerName = managerName;
        this.managerContact = managerContact;
        this.managerEmail = managerEmail;
        this.hRName = hRName;
        this.hREmail = hREmail;
        this.hRContact = hRContact;
        this.offerLetter = offerLetter;
        this.paySlip = paySlip;
        this.releaseLetter = releaseLetter;
        this.anyother = anyother;
        this.UANNumber = UANNumber;
        this.AnyOtherDocName = AnyOtherDocName;
        this.CurrentEmployerConsent = CurrentEmployerConsent;
    }

    public String get$id() {
        return $id;
    }

    public void set$id(String $id) {
        this.$id = $id;
    }

    public String getEmploymentId() {
        return employmentId;
    }

    public void setEmploymentId(String employmentId) {
        this.employmentId = employmentId;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public String getPostingLocation() {
        return postingLocation;
    }

    public void setPostingLocation(String postingLocation) {
        this.postingLocation = postingLocation;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getdOJ() {
        return dOJ;
    }

    public void setdOJ(String dOJ) {
        this.dOJ = dOJ;
    }

    public String getdOL() {
        return dOL;
    }

    public void setdOL(String dOL) {
        this.dOL = dOL;
    }

    public String getLastCTC() {
        return lastCTC;
    }

    public void setLastCTC(String lastCTC) {
        this.lastCTC = lastCTC;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getManagerContact() {
        return managerContact;
    }

    public void setManagerContact(String managerContact) {
        this.managerContact = managerContact;
    }

    public String getManagerEmail() {
        return managerEmail;
    }

    public void setManagerEmail(String managerEmail) {
        this.managerEmail = managerEmail;
    }

    public String gethRName() {
        return hRName;
    }

    public void sethRName(String hRName) {
        this.hRName = hRName;
    }

    public String gethREmail() {
        return hREmail;
    }

    public void sethREmail(String hREmail) {
        this.hREmail = hREmail;
    }

    public String gethRContact() {
        return hRContact;
    }

    public void sethRContact(String hRContact) {
        this.hRContact = hRContact;
    }

    public String getOfferLetter() {
        return offerLetter;
    }

    public void setOfferLetter(String offerLetter) {
        this.offerLetter = offerLetter;
    }

    public String getPaySlip() {
        return paySlip;
    }

    public void setPaySlip(String paySlip) {
        this.paySlip = paySlip;
    }

    public String getReleaseLetter() {
        return releaseLetter;
    }

    public void setReleaseLetter(String releaseLetter) {
        this.releaseLetter = releaseLetter;
    }

    public String getAnyother() {
        return anyother;
    }

    public void setAnyother(String anyother) {
        this.anyother = anyother;
    }


    public String getUANNumber() {
        return UANNumber;
    }

    public void setUANNumber(String UANNumber) {
        this.UANNumber = UANNumber;
    }

    public String getAnyOtherDocName() {
        return AnyOtherDocName;
    }

    public void setAnyOtherDocName(String anyOtherDocName) {
        AnyOtherDocName = anyOtherDocName;
    }

    public int getCurrentEmployerConsent() {
        return CurrentEmployerConsent;
    }

    public void setCurrentEmployerConsent(int CurrentEmployerConsent) {
        this.CurrentEmployerConsent = CurrentEmployerConsent;
    }
}
