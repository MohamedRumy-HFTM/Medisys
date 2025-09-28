package ch.medisys.dao;

import ch.medisys.model.Behandlung;
import ch.medisys.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class BehandlungDAO {
    
    public static int insertBehandlung(Behandlung behandlung) throws SQLException {
        String query = "INSERT INTO Behandlung (TerminID, MitarbeiterID, Behandlungsdatum, " +
                      "Anamnese, Diagnose, Therapie, Notizen) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, behandlung.getTerminID());
            stmt.setInt(2, behandlung.getMitarbeiterID());
            stmt.setDate(3, Date.valueOf(behandlung.getBehandlungsdatum()));
            stmt.setString(4, behandlung.getAnamnese());
            stmt.setString(5, behandlung.getDiagnose());
            stmt.setString(6, behandlung.getTherapie());
            stmt.setString(7, behandlung.getNotizen());
            
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    public static boolean updateBehandlung(Behandlung behandlung) throws SQLException {
        String query = "UPDATE Behandlung SET MitarbeiterID = ?, Behandlungsdatum = ?, " +
                      "Anamnese = ?, Diagnose = ?, Therapie = ?, Notizen = ? WHERE BehandlungID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, behandlung.getMitarbeiterID());
            stmt.setDate(2, Date.valueOf(behandlung.getBehandlungsdatum()));
            stmt.setString(3, behandlung.getAnamnese());
            stmt.setString(4, behandlung.getDiagnose());
            stmt.setString(5, behandlung.getTherapie());
            stmt.setString(6, behandlung.getNotizen());
            stmt.setInt(7, behandlung.getBehandlungID());
            
            return stmt.executeUpdate() > 0;
        }
    }
}
