package com.example.rezeptapp;

public class Like {
    private String rezeptID;
    private String userID;

    public Like() {}

    public Like(String rezeptID, String userID) {
        this.rezeptID = rezeptID;
        this.userID = userID;
    }

    public String getRezeptID() {
        return rezeptID;
    }

    public void setRezeptID(String rezeptID) {
        this.rezeptID = rezeptID;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }
}