package ch.medisys.model;

import java.time.LocalDate;

public class Rechnung {
    private int rechnungID;
    private int patientID;
    private LocalDate rechnungsdatum;
    private double gesamtbetrag;
    private String status;
    private LocalDate zahlungsfrist;
    
    // Getters und Setters
    public int getRechnungID() { return rechnungID; }
    public void setRechnungID(int rechnungID) { this.rechnungID = rechnungID; }
    
    public int getPatientID() { return patientID; }
    public void setPatientID(int patientID) { this.patientID = patientID; }
    
    public LocalDate getRechnungsdatum() { return rechnungsdatum; }
    public void setRechnungsdatum(LocalDate rechnungsdatum) { this.rechnungsdatum = rechnungsdatum; }
    
    public double getGesamtbetrag() { return gesamtbetrag; }
    public void setGesamtbetrag(double gesamtbetrag) { this.gesamtbetrag = gesamtbetrag; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDate getZahlungsfrist() { return zahlungsfrist; }
    public void setZahlungsfrist(LocalDate zahlungsfrist) { this.zahlungsfrist = zahlungsfrist; }
}
