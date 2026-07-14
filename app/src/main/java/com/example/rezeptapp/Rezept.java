package com.example.rezeptapp;

public class Rezept {
    private String rezeptID;
    private String titel;
    private String zutaten;
    private String autorID;
    private long timestamp;

    // wichtig für Firebase anscheinend
    public Rezept() {}

    public Rezept(String rezeptID, String titel, String zutaten, String autorID, long timestamp) {
        this.rezeptID = rezeptID;
        this.titel = titel;
        this.zutaten = zutaten;
        this.autorID = autorID;
        this.timestamp = timestamp;
    }


    public String getRezeptID() {return rezeptID;}
    public String getTitel() {return titel;}
    public String getZutaten() {return zutaten;}
    public String getAutorID() {return autorID;}
    public long getTimestamp() {return timestamp;}

    public void setRezeptID(String rezeptID) {this.rezeptID = rezeptID;}
    public void setTitel(String titel) {this.titel = titel;}
    public void setZutaten(String zutaten) {this.zutaten = zutaten;}
    public void setAutorID(String autorID) {this.autorID = autorID;}
    public void setTimestamp(long timestamp) {this.timestamp = timestamp;}
}
