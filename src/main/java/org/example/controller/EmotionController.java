package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.model.Emotion;
// Add this at the top with other imports
import org.example.model.Notification;
import org.example.service.INotificationService;
import org.example.service.NotificationService;
import java.time.LocalDateTime;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmotionController {
    private INotificationService notificationService = new NotificationService(); // add this line

    // FXML Components
    @FXML private TextField txtHumeur;
    @FXML private TextField txtStress;
    @FXML private TextField txtSommeil;
    @FXML private TextField txtNotes;

    @FXML private TableView<Emotion> tableEmotions;
    @FXML private TableColumn<Emotion, Integer> colId;
    @FXML private TableColumn<Emotion, Integer> colHumeur;
    @FXML private TableColumn<Emotion, Integer> colStress;
    @FXML private TableColumn<Emotion, Integer> colSommeil;
    @FXML private TableColumn<Emotion, String> colNotes;

    @FXML private Label lblScore; // display score

    private ObservableList<Emotion> emotionsList;

    // JDBC Connection
    private final String url = "jdbc:mysql://localhost:3306/suivi_mental";
    private final String user = "root";
    private final String password = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));
        colHumeur.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("humeur"));
        colStress.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("stress"));
        colSommeil.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("sommeil"));
        colNotes.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("notes"));

        loadEmotions();
    }

    private void loadEmotions() {
        emotionsList = FXCollections.observableArrayList(afficherEmotions());
        if (tableEmotions != null) {
            tableEmotions.setItems(emotionsList);
        }
        if (lblScore != null) {
            lblScore.setText(String.format("%.2f", getScoreMental()));
        }
    }

    private void clearFields() {
        txtHumeur.clear();
        txtStress.clear();
        txtSommeil.clear();
        txtNotes.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // =========================
    // FXML Button Handlers
    // =========================
    @FXML
    private void handleAjouter() {
        try {
            int humeur = Integer.parseInt(txtHumeur.getText());
            int stress = Integer.parseInt(txtStress.getText());
            int sommeil = Integer.parseInt(txtSommeil.getText());
            String notes = txtNotes.getText();

            ajouterEmotion(humeur, stress, sommeil, notes);
            clearFields();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Humeur, Stress et Sommeil doivent être des nombres !");
        }
    }
    @FXML
    private void handleAfficherHistorique() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Historique.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Historique");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir l'historique !");
        }
    }

    @FXML
    private void handleSupprimer() {
        Emotion selected = tableEmotions.getSelectionModel().getSelectedItem();
        if (selected != null) {
            supprimerEmotion(selected.getId());
        } else {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner une émotion à supprimer !");
        }
    }

    // =========================
    // Public Service Methods
    // =========================
    public void ajouterEmotion(int humeur, int stress, int sommeil, String notes) {
        String sql = "INSERT INTO emotion (humeur, stress, sommeil, notes, date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, humeur);
            stmt.setInt(2, stress);
            stmt.setInt(3, sommeil);
            stmt.setString(4, notes);
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();

            // Get the generated emotion ID (optional, for reference)
            int emotionId = -1;
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    emotionId = generatedKeys.getInt(1);
                }
            }

            // =========================
            // CREATE NOTIFICATION
            // =========================
            Notification notification = new Notification();
            notification.setUserId(1); // example user ID, replace as needed
            notification.setType("Emotion ajoutée");
            notification.setMessage("Une nouvelle émotion a été ajoutée avec ID : " + emotionId);
            notification.setStatus(false);
            notification.setCreatedAt(LocalDateTime.now());

            notificationService.ajouterNotification(notification);

            // Show popup
            showAlert(Alert.AlertType.INFORMATION, "Notification", "Une notification a été envoyée et enregistrée.");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ajouter l'émotion !");
        }

        loadEmotions();
    }


    public List<Emotion> afficherEmotions() {
        List<Emotion> list = new ArrayList<>();
        String sql = "SELECT * FROM emotion";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Emotion e = new Emotion();
                e.setId(rs.getInt("id"));
                e.setHumeur(rs.getInt("humeur"));
                e.setStress(rs.getInt("stress"));
                e.setSommeil(rs.getInt("sommeil"));
                e.setNotes(rs.getString("notes"));
                e.setDate(LocalDate.from(rs.getTimestamp("date").toLocalDateTime()));
                list.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public double getScoreMental() {
        double score = 0;
        String sql = "SELECT AVG(humeur + sommeil - stress) AS score FROM emotion";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                score = rs.getDouble("score");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return score;
    }

    public void supprimerEmotion(int id) {
        String sql = "DELETE FROM emotion WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        loadEmotions();
    }
}
