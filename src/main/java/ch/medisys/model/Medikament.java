package ch.medisys.model;

public class Medikament {
    private int medikamentID;
    private String handelsname;
    private String wirkstoff;
    private String standarddosierung;
    private String packungsgroesse;
    
    // Getters und Setters
    public int getMedikamentID() { return medikamentID; }
    public void setMedikamentID(int medikamentID) { this.medikamentID = medikamentID; }
    
    public String getHandelsname() { return handelsname; }
    public void setHandelsname(String handelsname) { this.handelsname = handelsname; }
    
    public String getWirkstoff() { return wirkstoff; }
    public void setWirkstoff(String wirkstoff) { this.wirkstoff = wirkstoff; }
    
    public String getStandarddosierung() { return standarddosierung; }
    public void setStandarddosierung(String standarddosierung) { this.standarddosierung = standarddosierung; }
    
    public String getPackungsgroesse() { return packungsgroesse; }
    public void setPackungsgroesse(String packungsgroesse) { this.packungsgroesse = packungsgroesse; }
    
    @Override
    public String toString() {
        return handelsname + " (" + wirkstoff + ")";
    }
}
