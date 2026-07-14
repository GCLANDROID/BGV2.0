package com.geniusbgv.bgv.model;

public class ClientModel {
    String clientName,clientId;



    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public ClientModel(String clientName, String clientId) {
        this.clientName = clientName;
        this.clientId = clientId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
