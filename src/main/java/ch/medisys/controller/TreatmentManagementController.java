package ch.medisys.controller;

import ch.medisys.util.DatabaseConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TreatmentManagementController {
    
    @FXML private TableView<BehandlungRow> behandlungTable;
    @FXML private TableColumn<BehandlungRow, Integer> behandlungIdColumn;
    @FXML private TableColumn<BehandlungRow, String> datumColumn;
    @FXML private TableColumn<BehandlungRow, String> patientColumn;
    @FXML private TableColumn<BehandlungRow, String> mitarbeiterColumn;
    @FXML private TableColumn<BehandlungRow, String> diagnoseColumn;
    @FXML private TableColumn<BehandlungRow, String> statusColumn;
    @FXML private TableColumn<BehandlungRow, String> betragColumn;
    
    @FXML private DatePicker vonDatePicker;
    @FXML private DatePicker bisDatePicker;
    @FXML private ComboBox<String> patientFilter;
    @FXML private ComboBox<String> mitarbeiterFilter;
    @FXML private Button detailsButton;
    @FXML private Button billButton;
    @FXML private Label statusLabel;
    @FXML private Label behandlungCountLabel;
    @FXML private Label gesamtbetragLabel;
    
    private ObservableList<BehandlungRow> behandlungen = FXCollections.observableArrayList();
    
    public static class BehandlungRow {
        private int behandlungID;
        private LocalDate datum;
        private String patient;
        private String mitarbeiter;
        private String diagnose;
        private String status;
        private double betrag;
        
        // Getters
        public int getBehandlungID() { return behandlungID; }
        public String getDatum() { return datum.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")); }
        public String getPatient() { return patient; }
        public String getMitarbeiter() { return mitarbeiter; }
        public String getDiagnose() { return diagnose; }
        public String getStatus() { return status; }
        public String getBetrag() { return String.format("CHF %.2f", betrag); }
    }
    
    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadBehandlungen();
    }
    
    private void setupTable() {
        behandlungIdColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getBehandlungID()).asObject());
        datumColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDatum()));
        patientColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPatient()));
        mitarbeiterColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getMitarbeiter()));
        diagnoseColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDiagnose()));
        statusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatus()));
        betragColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBetrag()));
        
        behandlungTable.setItems(behandlungen);
        
        // Selection listener
        behandlungTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            detailsButton.setDisable(!hasSelection);
            billButton.setDisable(!hasSelection);
        });
        
        // Doppelklick
        behandlungTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && behandlungTable.getSelectionModel().getSelectedItem() != null) {
                handleShowDetails();
            }
        });
    }
    
    private void setupFilters() {
        vonDatePicker.setValue(LocalDate.now().minusMonths(1));
        bisDatePicker.setValue(LocalDate.now());
        
        // Lade Patienten und Mitarbeiter für Filter
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Patienten
            String patientQuery = "SELECT DISTINCT CONCAT(p.Nachname, ', ', p.Vorname) as Name " +
                                 "FROM Patient p " +
                                 "JOIN Termin t ON p.PatientID = t.PatientID " +
                                 "JOIN Behandlung b ON t.TerminID = b.TerminID " +
                                 "ORDER BY p.Nachname";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(patientQuery);
            patientFilter.getItems().add("Alle");
            while (rs.next()) {
                patientFilter.getItems().add(rs.getString("Name"));
            }
            patientFilter.setValue("Alle");
            
            // Mitarbeiter
            String mitarbeiterQuery = "SELECT DISTINCT CONCAT(m.Nachname, ', ', m.Vorname) as Name " +
                                    "FROM Mitarbeiter m " +
                                    "JOIN Behandlung b ON m.MitarbeiterID = b.MitarbeiterID " +
                                    "ORDER BY m.Nachname";
            rs = stmt.executeQuery(mitarbeiterQuery);
            mitarbeiterFilter.getItems().add("Alle");
            while (rs.next()) {
                mitarbeiterFilter.getItems().add(rs.getString("Name"));
            }
            mitarbeiterFilter.setValue("Alle");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBehandlungen() {
        behandlungen.clear();

        String query = "SELECT b.BehandlungID, b.Behandlungsdatum, b.Diagnose, " +
                "CONCAT(p.Nachname, ', ', p.Vorname) as PatientName, " +
                "CONCAT(m.Nachname, ', ', m.Vorname) as MitarbeiterName, " +
                "(SELECT COALESCE(SUM(bl2.Anzahl * bl2.Einzelpreis), 0) " +
                " FROM Behandlung_Leistung bl2 WHERE bl2.BehandlungID = b.BehandlungID) as Gesamtbetrag, " +
                "CASE WHEN EXISTS(SELECT 1 FROM Behandlung_Rechnung br WHERE br.BehandlungID = b.BehandlungID) " +
                "THEN 'Abgerechnet' ELSE 'Offen' END as Status " +
                "FROM Behandlung b " +
                "JOIN Termin t ON b.TerminID = t.TerminID " +
                "JOIN Patient p ON t.PatientID = p.PatientID " +
                "JOIN Mitarbeiter m ON b.MitarbeiterID = m.MitarbeiterID " +
                "WHERE b.Behandlungsdatum BETWEEN ? AND ? ";
        
        if (!"Alle".equals(patientFilter.getValue()) && patientFilter.getValue() != null) {
            query += "AND CONCAT(p.Nachname, ', ', p.Vorname) = '" + patientFilter.getValue() + "' ";
        }
        if (!"Alle".equals(mitarbeiterFilter.getValue()) && mitarbeiterFilter.getValue() != null) {
            query += "AND CONCAT(m.Nachname, ', ', m.Vorname) = '" + mitarbeiterFilter.getValue() + "' ";
        }
        
        query += "GROUP BY b.BehandlungID ORDER BY b.Behandlungsdatum DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDate(1, Date.valueOf(vonDatePicker.getValue()));
            stmt.setDate(2, Date.valueOf(bisDatePicker.getValue()));
            
            ResultSet rs = stmt.executeQuery();
            double gesamtSumme = 0;
            
            while (rs.next()) {
                BehandlungRow row = new BehandlungRow();
                row.behandlungID = rs.getInt("BehandlungID");
                row.datum = rs.getDate("Behandlungsdatum").toLocalDate();
                row.patient = rs.getString("PatientName");
                row.mitarbeiter = rs.getString("MitarbeiterName");
                row.diagnose = rs.getString("Diagnose");
                row.status = rs.getString("Status");
                row.betrag = rs.getDouble("Gesamtbetrag");
                
                behandlungen.add(row);
                gesamtSumme += row.betrag;
            }
            
            behandlungCountLabel.setText(behandlungen.size() + " Behandlungen");
            gesamtbetragLabel.setText(String.format("Gesamt: CHF %.2f", gesamtSumme));
            statusLabel.setText("Behandlungen geladen");
            
        } catch (SQLException e) {
            showError("Fehler", "Behandlungen konnten nicht geladen werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleNewTreatment() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/treatment-form.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Neue Behandlung");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            
            loadBehandlungen(); // Refresh
        } catch (IOException e) {
            showError("Fehler", "Formular konnte nicht geladen werden.");
        }
    }
    
    @FXML
    private void handleShowDetails() {
        BehandlungRow selected = behandlungTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Behandlungsdetails", 
                "Behandlung ID: " + selected.getBehandlungID() + "\n" +
                "Patient: " + selected.getPatient() + "\n" +
                "Diagnose: " + selected.getDiagnose());
        }
    }
    
    @FXML
    private void handleCreateBill() {
        BehandlungRow selected = behandlungTable.getSelectionModel().getSelectedItem();
        if (selected != null && "Offen".equals(selected.getStatus())) {
            showInfo("Rechnung erstellen", "Rechnung für Behandlung " + selected.getBehandlungID() + 
                    " wird erstellt.\n(Diese Funktion wird noch implementiert)");
        }
    }
    
    @FXML
    private void handleFilter() {
        loadBehandlungen();
    }
    
    @FXML
    private void handleResetFilter() {
        vonDatePicker.setValue(LocalDate.now().minusMonths(1));
        bisDatePicker.setValue(LocalDate.now());
        patientFilter.setValue("Alle");
        mitarbeiterFilter.setValue("Alle");
        loadBehandlungen();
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
