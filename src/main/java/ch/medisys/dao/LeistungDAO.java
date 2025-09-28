package ch.medisys.dao;

import ch.medisys.model.Leistung;
import ch.medisys.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class LeistungDAO {
    
    public static ObservableList<Leistung> getAllLeistungen() throws SQLException {
        ObservableList<Leistung> leistungen = FXCollections.observableArrayList();
        String query = "SELECT * FROM Leistung ORDER BY Bezeichnung";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Leistung leistung = new Leistung();
                leistung.setLeistungID(rs.getInt("LeistungID"));
                leistung.setBezeichnung(rs.getString("Bezeichnung"));
                leistung.setTarifziffer(rs.getString("Tarifziffer"));
                leistung.setPreis(rs.getDouble("Preis"));
                leistung.setKategorie(rs.getString("Kategorie"));
                leistungen.add(leistung);
            }
        }
        return leistungen;
    }
}
