package com.radwanalbunni.automation.data.models.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties("description")
public abstract class TestDataModel {

    private String type;
    private Integer caseNumber;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getCaseNumber() {
        return caseNumber;
    }

    public void setCaseNumber(Integer caseNumber) {
        this.caseNumber = caseNumber;
    }

    @Override
    public String toString() {
        return caseNumber == null ? type : type + "-" + caseNumber;
    }

}
