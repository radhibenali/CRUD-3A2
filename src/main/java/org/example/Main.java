package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.EmotionController;
import org.example.controller.HistoriqueController;
import org.example.controller.NotificationController;
import org.example.model.Emotion;
import org.example.model.Historique;
import org.example.model.Notification;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // ============================
        // Load Emotion FXML
        // ============================
        FXMLLoader emotionLoader = new FXMLLoader(getClass().getResource("/view/Emotion.fxml"));
        Parent emotionRoot = emotionLoader.load();
        EmotionController emotionController = emotionLoader.getController();

        // ============================
        // Load Historique FXML
        // ============================
        FXMLLoader historiqueLoader = new FXMLLoader(getClass().getResource("/view/Historique.fxml"));
        Parent historiqueRoot = historiqueLoader.load();
        HistoriqueController historiqueController = historiqueLoader.getController();

        // ============================
        // Load Notification FXML
        // ============================
        FXMLLoader notificationLoader = new FXMLLoader(getClass().getResource("/view/Notification.fxml"));
        Parent notificationRoot = notificationLoader.load();
        NotificationController notificationController = notificationLoader.getController();

        // ============================
        // Console Logic / Demo Data
        // ============================
        System.out.println("===== MODULE SUIVI MENTAL INTELLIGENT =====");

        // Add Emotions
        emotionController.ajouterEmotion(8, 3, 7, "Bonne journée productive");
        emotionController.ajouterEmotion(4, 9, 4, "Beaucoup de stress aujourd’hui");

        System.out.println("\n--- Liste des émotions ---");
        for (Emotion e : emotionController.afficherEmotions()) {
            System.out.println(
                    "ID: " + e.getId() +
                            " | Humeur: " + e.getHumeur() +
                            " | Stress: " + e.getStress() +
                            " | Sommeil: " + e.getSommeil() +
                            " | Date: " + e.getDate()
            );
        }
        System.out.println("\nScore Mental Global : " + emotionController.getScoreMental());

        // Add Historique
        historiqueController.ajouterHistorique(1, "Méditation", "Amélioration du stress");
        historiqueController.ajouterHistorique(1, "Sport", "Énergie augmentée");

        System.out.println("\n--- Historique personnel ---");
        for (Historique h : historiqueController.afficherHistorique()) {
            System.out.println(
                    "ID: " + h.getId() +
                            " | Activité: " + h.getTypeActivite() +
                            " | Résultat: " + h.getResultat() +
                            " | Date: " + h.getDate()
            );
        }

        // Add Notifications
        notificationController.ajouterNotification(1, "Alerte", "Stress élevé détecté");
        notificationController.ajouterNotification(1, "Rappel", "N’oubliez pas votre journal quotidien");

        System.out.println("\n--- Notifications ---");
        for (Notification n : notificationController.afficherNotifications()) {
            System.out.println(
                    "ID: " + n.getId() +
                            " | Type: " + n.getType() +
                            " | Message: " + n.getMessage() +
                            " | Status: " + (n.isStatus() ? "Lue" : "Non lue")
            );
        }

        System.out.println("\n===== FIN EXECUTION =====");

        // ============================
        // Show JavaFX GUI (Emotion view for demo)
        // ============================
        primaryStage.setTitle("Suivi Mental Intelligent");
        primaryStage.setScene(new Scene(emotionRoot));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
