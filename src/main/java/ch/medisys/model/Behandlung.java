package ch.medisys.model;

import java.time.LocalDate;

public class Behandlung {
    private int behandlungID;
    private int terminID;
    private int mitarbeiterID;
    private LocalDate behandlungsdatum;
    private String anamnese;
    private String diagnose;
    private String therapie;
    private String notizen;
    
    // Getters und Setters
    public int getBehandlungID() { return behandlungID; }
    public void setBehandlungID(int behandlungID) { this.behandlungID = behandlungID; }
    
    public int getTerminID() { return terminID; }
    public void setTerminID(int terminID) { this.terminID = terminID; }
    
    public int getMitarbeiterID() { return mitarbeiterID; }
    public void setMitarbeiterID(int mitarbeiterID) { this.mitarbeiterID = mitarbeiterID; }
    
    public LocalDate getBehandlungsdatum() { return behandlungsdatum; }
    public void setBehandlungsdatum(LocalDate behandlungsdatum) { this.behandlungsdatum = behandlungsdatum; }
    
    public String getAnamnese() { return anamnese; }
    public void setAnamnese(String anamnese) { this.anamnese = anamnese; }
    
    public String getDiagnose() { return diagnose; }
    public void setDiagnose(String diagnose) { this.diagnose = diagnose; }
    
    public String getTherapie() { return therapie; }
    public void setTherapie(String therapie) { this.therapie = therapie; }
    
    public String getNotizen() { return notizen; }
    public void setNotizen(String notizen) { this.notizen = notizen; }
}
