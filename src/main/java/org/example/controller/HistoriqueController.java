package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.model.Historique;
import org.example.service.HistoriqueService;
import org.example.service.IHistoriqueService;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoriqueController {

    private IHistoriqueService historiqueService;

    public HistoriqueController() {
        historiqueService = new HistoriqueService();
    }

    @FXML private TextField txtType;
    @FXML private TextField txtResultat;

    @FXML private TableView<Historique> tableHistorique;
    @FXML private TableColumn<Historique, Integer> colId;
    @FXML private TableColumn<Historique, String> colType;
    @FXML private TableColumn<Historique, String> colResultat;
    @FXML private TableColumn<Historique, String> colDate;

    private ObservableList<Historique> historiqueList;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colType.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTypeActivite()));
        colResultat.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getResultat()));
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        ));

        loadHistorique();
    }

    private void loadHistorique() {
        List<Historique> all = historiqueService.getAllHistorique();
        historiqueList = FXCollections.observableArrayList(all);
        if (tableHistorique != null) {
            tableHistorique.setItems(historiqueList);
        }
    }

    private void clearFields() {
        txtType.clear();
        txtResultat.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAjouter() {
        String type = txtType.getText();
        String resultat = txtResultat.getText();

        if (type.isEmpty() || resultat.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Type et Résultat sont requis !");
            return;
        }

        ajouterHistorique(1, type, resultat);
        clearFields();
    }

    @FXML
    private void handleSupprimer() {
        Historique selected = tableHistorique.getSelectionModel().getSelectedItem();
        if (selected != null) {
            historiqueService.supprimerHistorique(selected.getId());
            loadHistorique();
        } else {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner un historique !");
        }
    }

    // =========================
    // PUBLIC METHODS for Main.java
    // =========================
    public void ajouterHistorique(int userId, String type, String resultat) {
        Historique h = new Historique(0, userId, type, resultat, null);
        historiqueService.ajouterHistorique(h);
        loadHistorique();
    }

    public List<Historique> afficherHistorique() {
        return historiqueService.getAllHistorique();
    }
}
