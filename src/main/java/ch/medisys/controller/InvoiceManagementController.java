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
import java.time.temporal.ChronoUnit;

public class InvoiceManagementController {
    
    @FXML private TableView<RechnungRow> invoiceTable;
    @FXML private TableColumn<RechnungRow, Integer> rechnungIdColumn;
    @FXML private TableColumn<RechnungRow, String> datumColumn;
    @FXML private TableColumn<RechnungRow, String> patientColumn;
    @FXML private TableColumn<RechnungRow, String> betragColumn;
    @FXML private TableColumn<RechnungRow, String> statusColumn;
    @FXML private TableColumn<RechnungRow, String> fristColumn;
    @FXML private TableColumn<RechnungRow, String> ueberfaelligColumn;
    
    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField patientSearchField;
    @FXML private Button printButton;
    @FXML private Button paidButton;
    @FXML private Label statusLabel;
    @FXML private Label summaryLabel;
    @FXML private Label totalAmountLabel;
    @FXML private Label openAmountLabel;
    
    private ObservableList<RechnungRow> rechnungen = FXCollections.observableArrayList();
    
    public static class RechnungRow {
        private int rechnungID;
        private LocalDate datum;
        private String patient;
        private double betrag;
        private String status;
        private LocalDate zahlungsfrist;
        
        public int getRechnungID() { return rechnungID; }
        public String getDatum() { return datum.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")); }
        public String getPatient() { return patient; }
        public String getBetrag() { return String.format("CHF %.2f", betrag); }
        public String getStatus() { return status; }
        public String getFrist() { return zahlungsfrist.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")); }
        
        public String getUeberfaellig() {
            if (!"offen".equals(status)) return "-";
            long tage = ChronoUnit.DAYS.between(zahlungsfrist, LocalDate.now());
            if (tage > 0) return tage + " Tage";
            return "-";
        }
    }
    
    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadRechnungen();
    }
    
    private void setupTable() {
        rechnungIdColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getRechnungID()).asObject());
        datumColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDatum()));
        patientColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPatient()));
        betragColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBetrag()));
        statusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatus()));
        fristColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getFrist()));
        ueberfaelligColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getUeberfaellig()));
        
        invoiceTable.setItems(rechnungen);
        
        // Selection listener
        invoiceTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            printButton.setDisable(!hasSelection);
            paidButton.setDisable(!hasSelection || !"offen".equals(newSelection.status));
        });
    }
    
    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList("Alle", "offen", "bezahlt", "gemahnt"));
        statusFilter.setValue("Alle");
    }
    
    private void loadRechnungen() {
        rechnungen.clear();
        
        String query = "SELECT r.RechnungID, r.Rechnungsdatum, r.Gesamtbetrag, r.Status, r.Zahlungsfrist, " +
                      "CONCAT(p.Nachname, ', ', p.Vorname) as PatientName " +
                      "FROM Rechnung r " +
                      "JOIN Patient p ON r.PatientID = p.PatientID " +
                      "WHERE 1=1 ";
        
        if (!"Alle".equals(statusFilter.getValue()) && statusFilter.getValue() != null) {
            query += "AND r.Status = '" + statusFilter.getValue() + "' ";
        }
        
        if (!patientSearchField.getText().isEmpty()) {
            query += "AND CONCAT(p.Nachname, ', ', p.Vorname) LIKE '%" + patientSearchField.getText() + "%' ";
        }
        
        query += "ORDER BY r.Rechnungsdatum DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            double gesamtTotal = 0;
            double offenTotal = 0;
            
            while (rs.next()) {
                RechnungRow row = new RechnungRow();
                row.rechnungID = rs.getInt("RechnungID");
                row.datum = rs.getDate("Rechnungsdatum").toLocalDate();
                row.patient = rs.getString("PatientName");
                row.betrag = rs.getDouble("Gesamtbetrag");
                row.status = rs.getString("Status");
                row.zahlungsfrist = rs.getDate("Zahlungsfrist").toLocalDate();
                
                rechnungen.add(row);
                gesamtTotal += row.betrag;
                if ("offen".equals(row.status) || "gemahnt".equals(row.status)) {
                    offenTotal += row.betrag;
                }
            }
            
            summaryLabel.setText(rechnungen.size() + " Rechnungen");
            totalAmountLabel.setText(String.format("Gesamt: CHF %.2f", gesamtTotal));
            openAmountLabel.setText(String.format("Offen: CHF %.2f", offenTotal));
            
        } catch (SQLException e) {
            showError("Fehler", "Rechnungen konnten nicht geladen werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleNewInvoice() {
        // Zeige Dialog zur Auswahl offener Behandlungen
        showInfo("Neue Rechnung", "Auswahl offener Behandlungen zur Abrechnung\n(Wird implementiert)");
    }
    
    @FXML
    private void handlePrintInvoice() {
        RechnungRow selected = invoiceTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Rechnung drucken", "Rechnung Nr. " + selected.getRechnungID() + " wird gedruckt");
        }
    }
    
    @FXML
    private void handleMarkAsPaid() {
        RechnungRow selected = invoiceTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String update = "UPDATE Rechnung SET Status = 'bezahlt' WHERE RechnungID = ?";
                PreparedStatement stmt = conn.prepareStatement(update);
                stmt.setInt(1, selected.getRechnungID());
                stmt.executeUpdate();
                
                showInfo("Erfolgreich", "Rechnung wurde als bezahlt markiert");
                loadRechnungen();
            } catch (SQLException e) {
                showError("Fehler", "Status konnte nicht geändert werden");
            }
        }
    }
    
    @FXML
    private void handleReminders() {
        // Zeige überfällige Rechnungen
        int ueberfaellige = 0;
        for (RechnungRow r : rechnungen) {
            if ("offen".equals(r.status) && r.zahlungsfrist.isBefore(LocalDate.now())) {
                ueberfaellige++;
            }
        }
        showInfo("Mahnungen", ueberfaellige + " überfällige Rechnungen gefunden");
    }
    
    @FXML
    private void handleFilter() {
        loadRechnungen();
    }
    
    @FXML
    private void handleResetFilter() {
        statusFilter.setValue("Alle");
        patientSearchField.clear();
        loadRechnungen();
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
