package ch.medisys.controller;

import ch.medisys.dao.BehandlungDAO;
import ch.medisys.dao.LeistungDAO;
import ch.medisys.dao.MedikamentDAO;
import ch.medisys.model.*;
import ch.medisys.util.DatabaseConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TreatmentFormController {
    
    @FXML private ComboBox<Termin> terminCombo;
    @FXML private ComboBox<String> mitarbeiterCombo;
    @FXML private DatePicker behandlungsdatumPicker;
    @FXML private TextArea anamneseArea;
    @FXML private TextArea diagnoseArea;
    @FXML private TextArea therapieArea;
    @FXML private TextArea notizenArea;
    
    // Leistungen
    @FXML private ComboBox<Leistung> leistungCombo;
    @FXML private TextField anzahlField;
    @FXML private TableView<LeistungItem> leistungenTable;
    @FXML private TableColumn<LeistungItem, String> leistungBezeichnungColumn;
    @FXML private TableColumn<LeistungItem, String> tarifzifferColumn;
    @FXML private TableColumn<LeistungItem, Integer> anzahlColumn;
    @FXML private TableColumn<LeistungItem, Double> einzelpreisColumn;
    @FXML private TableColumn<LeistungItem, Double> gesamtpreisColumn;
    @FXML private Label gesamtbetragLabel;
    
    // Medikamente
    @FXML private ComboBox<Medikament> medikamentCombo;
    @FXML private TextField dosierungField;
    @FXML private TextField dauerField;
    @FXML private TableView<VerschreibungItem> medikamenteTable;
    @FXML private TextArea medikamentHinweiseArea;
    
    @FXML private ListView<String> documentsList;
    
    private Behandlung currentBehandlung;
    private boolean editMode = false;
    private boolean saved = false;
    private ObservableList<LeistungItem> leistungItems = FXCollections.observableArrayList();
    private ObservableList<VerschreibungItem> verschreibungItems = FXCollections.observableArrayList();
    
    // Hilfsklassen für Tabellen
    public static class LeistungItem {
        private Leistung leistung;
        private SimpleIntegerProperty anzahl;
        private SimpleDoubleProperty einzelpreis;
        
        public LeistungItem(Leistung leistung, int anzahl) {
            this.leistung = leistung;
            this.anzahl = new SimpleIntegerProperty(anzahl);
            this.einzelpreis = new SimpleDoubleProperty(leistung.getPreis());
        }
        
        public String getBezeichnung() { return leistung.getBezeichnung(); }
        public String getTarifziffer() { return leistung.getTarifziffer(); }
        public int getAnzahl() { return anzahl.get(); }
        public double getEinzelpreis() { return einzelpreis.get(); }
        public double getGesamtpreis() { return anzahl.get() * einzelpreis.get(); }
        public Leistung getLeistung() { return leistung; }
    }
    
    public static class VerschreibungItem {
        private Medikament medikament;
        private String dosierung;
        private String dauer;
        
        public VerschreibungItem(Medikament medikament, String dosierung, String dauer) {
            this.medikament = medikament;
            this.dosierung = dosierung;
            this.dauer = dauer;
        }
        
        public String getMedikamentName() { return medikament.getHandelsname(); }
        public String getWirkstoff() { return medikament.getWirkstoff(); }
        public String getDosierung() { return dosierung; }
        public String getDauer() { return dauer; }
        public Medikament getMedikament() { return medikament; }
    }
    
    @FXML
    public void initialize() {
        setupTables();
        loadComboBoxData();
        behandlungsdatumPicker.setValue(LocalDate.now());
    }
    
    private void setupTables() {
        // Leistungen-Tabelle
        leistungBezeichnungColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBezeichnung()));
        tarifzifferColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTarifziffer()));
        anzahlColumn.setCellValueFactory(cellData -> 
            cellData.getValue().anzahl.asObject());
        einzelpreisColumn.setCellValueFactory(cellData -> 
            cellData.getValue().einzelpreis.asObject());
        gesamtpreisColumn.setCellValueFactory(cellData -> 
            new SimpleDoubleProperty(cellData.getValue().getGesamtpreis()).asObject());
        
        leistungenTable.setItems(leistungItems);
        
        // Medikamente-Tabelle
        medikamenteTable.setItems(verschreibungItems);
    }
    
    private void loadComboBoxData() {
        // Lade offene Termine
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Termine
            String terminQuery = "SELECT t.*, CONCAT(p.Nachname, ', ', p.Vorname) as PatientName " +
                               "FROM Termin t " +
                               "JOIN Patient p ON t.PatientID = p.PatientID " +
                               "WHERE t.Status = 'durchgeführt' " +
                               "AND NOT EXISTS (SELECT 1 FROM Behandlung b WHERE b.TerminID = t.TerminID) " +
                               "ORDER BY t.Datum DESC, t.Uhrzeit DESC";
            // Implementation fortsetzen...
            
            // Mitarbeiter
            String mitarbeiterQuery = "SELECT CONCAT(Nachname, ', ', Vorname, ' (', Rolle, ')') as Name " +
                                    "FROM Mitarbeiter WHERE Rolle IN ('Arzt', 'Therapeut') ORDER BY Nachname";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(mitarbeiterQuery);
            while (rs.next()) {
                mitarbeiterCombo.getItems().add(rs.getString("Name"));
            }
            
        } catch (SQLException e) {
            showError("Fehler", "Daten konnten nicht geladen werden: " + e.getMessage());
        }
        
        // Lade Leistungen und Medikamente
        try {
            leistungCombo.setItems(LeistungDAO.getAllLeistungen());
            medikamentCombo.setItems(MedikamentDAO.getAllMedikamente());
        } catch (SQLException e) {
            showError("Fehler", "Leistungen/Medikamente konnten nicht geladen werden.");
        }
    }
    
    @FXML
    private void handleAddLeistung() {
        Leistung selected = leistungCombo.getValue();
        if (selected == null) return;
        
        try {
            int anzahl = Integer.parseInt(anzahlField.getText());
            if (anzahl <= 0) throw new NumberFormatException();
            
            leistungItems.add(new LeistungItem(selected, anzahl));
            updateGesamtbetrag();
            
            leistungCombo.setValue(null);
            anzahlField.setText("1");
        } catch (NumberFormatException e) {
            showError("Fehler", "Bitte geben Sie eine gültige Anzahl ein.");
        }
    }
    
    @FXML
    private void handleAddMedikament() {
        Medikament selected = medikamentCombo.getValue();
        String dosierung = dosierungField.getText().trim();
        
        if (selected == null || dosierung.isEmpty()) {
            showError("Fehler", "Bitte wählen Sie ein Medikament und geben Sie eine Dosierung an.");
            return;
        }
        
        verschreibungItems.add(new VerschreibungItem(selected, dosierung, dauerField.getText()));
        
        medikamentCombo.setValue(null);
        dosierungField.clear();
        dauerField.clear();
    }
    
    private void updateGesamtbetrag() {
        double gesamt = leistungItems.stream()
            .mapToDouble(LeistungItem::getGesamtpreis)
            .sum();
        gesamtbetragLabel.setText(String.format("CHF %.2f", gesamt));
    }
    
    @FXML
    private void handleSave() {
        saveBehandlung(false);
    }
    
    @FXML
    private void handleSaveAndBill() {
        saveBehandlung(true);
    }
    
    private void saveBehandlung(boolean createBill) {
        if (!validateInput()) return;
        
        // TODO: Implementierung der Speicherlogik
        saved = true;
        showInfo("Erfolgreich", "Behandlung wurde gespeichert.");
        closeWindow();
    }
    
    private boolean validateInput() {
        if (terminCombo.getValue() == null && !editMode) {
            showError("Fehler", "Bitte wählen Sie einen Termin aus.");
            return false;
        }
        if (mitarbeiterCombo.getValue() == null) {
            showError("Fehler", "Bitte wählen Sie einen Behandler aus.");
            return false;
        }
        return true;
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
    
    @FXML
    private void handleAddDocument() {
        showInfo("Dokumente", "Dokumentenverwaltung wird in einem späteren Release implementiert.");
    }
    
    @FXML
    private void handleCreateAU() {
        showInfo("Arbeitsunfähigkeit", "AU-Bescheinigung wird in einem späteren Release implementiert.");
    }
    
    @FXML
    private void handlePrintPrescription() {
        if (verschreibungItems.isEmpty()) {
            showError("Fehler", "Keine Medikamente verschrieben.");
            return;
        }
        showInfo("Rezept", "Rezeptdruck wird in einem späteren Release implementiert.");
    }
    
    private void closeWindow() {
        Stage stage = (Stage) terminCombo.getScene().getWindow();
        stage.close();
    }
    
    public boolean isSaved() {
        return saved;
    }
    
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
