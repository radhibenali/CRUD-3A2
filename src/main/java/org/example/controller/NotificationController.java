package org.example.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.model.Notification;
import org.example.service.INotificationService;
import org.example.service.NotificationService;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationController {

    private INotificationService notificationService;

    public NotificationController() {
        notificationService = new NotificationService();
    }

    // FXML Components
    @FXML private TextField txtType;
    @FXML private TextField txtMessage;

    @FXML private TableView<Notification> tableNotifications;
    @FXML private TableColumn<Notification, Integer> colId;
    @FXML private TableColumn<Notification, String> colType;
    @FXML private TableColumn<Notification, String> colMessage;
    @FXML private TableColumn<Notification, String> colStatus;
    @FXML private TableColumn<Notification, String> colCreatedAt;

    private ObservableList<Notification> notificationsList;

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Called automatically after FXML loads
    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()).asObject());
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        colMessage.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isStatus() ? "Lue" : "Non lue"));
        colCreatedAt.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCreatedAt() != null ? data.getValue().getCreatedAt().format(dtf) : ""
        ));

        loadNotifications();
    }

    // =========================
    // GUI Helpers
    // =========================
    private void loadNotifications() {
        List<Notification> all = notificationService.getAllNotifications();
        notificationsList = FXCollections.observableArrayList(all);
        tableNotifications.setItems(notificationsList);
    }

    private void clearFields() {
        txtType.clear();
        txtMessage.clear();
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
        String type = txtType.getText();
        String message = txtMessage.getText();

        if (type.isEmpty() || message.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Type et Message sont requis !");
            return;
        }

        notificationService.ajouterNotification(
                new Notification(0, 1, type, message, false, null)
        );

        loadNotifications();
        clearFields();
    }

    @FXML
    private void handleSupprimer() {
        Notification selected = tableNotifications.getSelectionModel().getSelectedItem();
        if (selected != null) {
            notificationService.supprimerNotification(selected.getId());
            loadNotifications();
        } else {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner une notification !");
        }
    }

    @FXML
    private void handleMarquerLue() {
        Notification selected = tableNotifications.getSelectionModel().getSelectedItem();
        if (selected != null) {
            notificationService.marquerCommeLue(selected.getId());
            loadNotifications();
        } else {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner une notification !");
        }
    }

    // =========================
    // Methods for Main.java / Programmatic calls
    // =========================
    public void ajouterNotification(int userId, String type, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setMessage(message);

        notificationService.ajouterNotification(notification);
    }

    public List<Notification> afficherNotifications() {
        return notificationService.getAllNotifications();
    }

    public void marquerCommeLue(int id) {
        notificationService.marquerCommeLue(id);
    }

    public void supprimerNotification(int id) {
        notificationService.supprimerNotification(id);
    }
}
