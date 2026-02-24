package org.example.service;

import org.example.model.Historique;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueService implements IHistoriqueService {

    // Database connection details (same as in EmotionController)
    private final String url = "jdbc:mysql://localhost:3306/suivi_mental";
    private final String user = "root";
    private final String password = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public void ajouterHistorique(Historique h) {
        String sql = "INSERT INTO historique (user_id, type_activite, resultat, date) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, h.getUserId());
            pstmt.setString(2, h.getTypeActivite());
            pstmt.setString(3, h.getResultat());
            // Use provided date or current time
            LocalDateTime date = h.getDate() != null ? h.getDate() : LocalDateTime.now();
            pstmt.setTimestamp(4, Timestamp.valueOf(date));

            pstmt.executeUpdate();

            // Set the generated ID back to the object (optional)
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    h.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'ajout de l'historique", e);
        }
    }

    @Override
    public void modifierHistorique(Historique historique) {
        String sql = "UPDATE historique SET user_id = ?, type_activite = ?, resultat = ?, date = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, historique.getUserId());
            pstmt.setString(2, historique.getTypeActivite());
            pstmt.setString(3, historique.getResultat());
            pstmt.setTimestamp(4, Timestamp.valueOf(historique.getDate()));
            pstmt.setInt(5, historique.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la modification de l'historique", e);
        }
    }

    @Override
    public void supprimerHistorique(int id) {
        String sql = "DELETE FROM historique WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la suppression de l'historique", e);
        }
    }

    @Override
    public Historique getHistoriqueById(int id) {
        String sql = "SELECT * FROM historique WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToHistorique(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Historique> getAllHistorique() {
        List<Historique> list = new ArrayList<>();
        String sql = "SELECT * FROM historique ORDER BY date DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToHistorique(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Historique mapResultSetToHistorique(ResultSet rs) throws SQLException {
        Historique h = new Historique();
        h.setId(rs.getInt("id"));
        h.setUserId(rs.getInt("user_id"));
        h.setTypeActivite(rs.getString("type_activite"));
        h.setResultat(rs.getString("resultat"));
        Timestamp ts = rs.getTimestamp("date");
        if (ts != null) {
            h.setDate(ts.toLocalDateTime());
        }
        return h;
    }
}