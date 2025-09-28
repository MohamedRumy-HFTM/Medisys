package ch.medisys.model;

public class Leistung {
    private int leistungID;
    private String bezeichnung;
    private String tarifziffer;
    private double preis;
    private String kategorie;
    
    // Getters und Setters
    public int getLeistungID() { return leistungID; }
    public void setLeistungID(int leistungID) { this.leistungID = leistungID; }
    
    public String getBezeichnung() { return bezeichnung; }
    public void setBezeichnung(String bezeichnung) { this.bezeichnung = bezeichnung; }
    
    public String getTarifziffer() { return tarifziffer; }
    public void setTarifziffer(String tarifziffer) { this.tarifziffer = tarifziffer; }
    
    public double getPreis() { return preis; }
    public void setPreis(double preis) { this.preis = preis; }
    
    public String getKategorie() { return kategorie; }
    public void setKategorie(String kategorie) { this.kategorie = kategorie; }
    
    @Override
    public String toString() {
        return bezeichnung + " (" + tarifziffer + ")";
    }
}
