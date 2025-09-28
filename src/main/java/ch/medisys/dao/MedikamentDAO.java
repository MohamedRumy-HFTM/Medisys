package ch.medisys.dao;

import ch.medisys.model.Medikament;
import ch.medisys.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class MedikamentDAO {
    
    public static ObservableList<Medikament> getAllMedikamente() throws SQLException {
        ObservableList<Medikament> medikamente = FXCollections.observableArrayList();
        String query = "SELECT * FROM Medikament ORDER BY Handelsname";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Medikament med = new Medikament();
                med.setMedikamentID(rs.getInt("MedikamentID"));
                med.setHandelsname(rs.getString("Handelsname"));
                med.setWirkstoff(rs.getString("Wirkstoff"));
                med.setStandarddosierung(rs.getString("Standarddosierung"));
                med.setPackungsgroesse(rs.getString("Packungsgroesse"));
                medikamente.add(med);
            }
        }
        return medikamente;
    }
}
