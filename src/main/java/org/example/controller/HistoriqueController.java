package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.Historique;
import org.example.service.HistoriqueService;
import org.example.service.IHistoriqueService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoriqueController {

    private IHistoriqueService historiqueService;

    public HistoriqueController() {
        historiqueService = new HistoriqueService();
    }

    @FXML private TextField txtUserId;
    @FXML private TextField txtType;
    @FXML private TextField txtResultat;
    @FXML private DatePicker datePicker;

    @FXML private TableView<Historique> tableHistorique;
    @FXML private TableColumn<Historique, Integer> colId;
    @FXML private TableColumn<Historique, Integer> colUserId;
    @FXML private TableColumn<Historique, String> colType;
    @FXML private TableColumn<Historique, String> colResultat;
    @FXML private TableColumn<Historique, String> colDate;

    private ObservableList<Historique> historiqueList;
    private Historique selectedHistorique; // for modification

    @FXML
    public void initialize() {
        // Configure table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeActivite"));
        colResultat.setCellValueFactory(new PropertyValueFactory<>("resultat"));
        colDate.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getDate();
            String formatted = date != null ? date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });

        // Load data
        loadHistorique();

        // Listen for table selection to populate fields for modification
        tableHistorique.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedHistorique = newSel;
                txtUserId.setText(String.valueOf(newSel.getUserId()));
                txtType.setText(newSel.getTypeActivite());
                txtResultat.setText(newSel.getResultat());
                if (newSel.getDate() != null) {
                    datePicker.setValue(newSel.getDate().toLocalDate());
                } else {
                    datePicker.setValue(null);
                }
            }
        });
    }

    private void loadHistorique() {
        List<Historique> all = historiqueService.getAllHistorique();
        historiqueList = FXCollections.observableArrayList(all);
        tableHistorique.setItems(historiqueList);
    }

    private void clearFields() {
        txtUserId.clear();
        txtType.clear();
        txtResultat.clear();
        datePicker.setValue(null);
        selectedHistorique = null;
        tableHistorique.getSelectionModel().clearSelection();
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
        if (!validateInputs()) return;

        try {
            int userId = Integer.parseInt(txtUserId.getText().trim());
            String type = txtType.getText().trim();
            String resultat = txtResultat.getText().trim();
            LocalDateTime date = (datePicker.getValue() != null) ? datePicker.getValue().atStartOfDay() : LocalDateTime.now();

            Historique h = new Historique(0, userId, type, resultat, date);
            historiqueService.ajouterHistorique(h);
            loadHistorique();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Historique ajouté avec succès.");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "L'ID utilisateur doit être un nombre.");
        }
    }

    @FXML
    private void handleModifier() {
        if (selectedHistorique == null) {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner un historique à modifier.");
            return;
        }
        if (!validateInputs()) return;

        try {
            selectedHistorique.setUserId(Integer.parseInt(txtUserId.getText().trim()));
            selectedHistorique.setTypeActivite(txtType.getText().trim());
            selectedHistorique.setResultat(txtResultat.getText().trim());
            if (datePicker.getValue() != null) {
                selectedHistorique.setDate(datePicker.getValue().atStartOfDay());
            }

            historiqueService.modifierHistorique(selectedHistorique);
            loadHistorique();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Historique modifié avec succès.");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "L'ID utilisateur doit être un nombre.");
        }
    }

    @FXML
    private void handleSupprimer() {
        Historique selected = tableHistorique.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Avertissement", "Veuillez sélectionner un historique à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer cet historique ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                historiqueService.supprimerHistorique(selected.getId());
                loadHistorique();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Historique supprimé.");
            }
        });
    }

    @FXML
    private void handleAnnuler() {
        clearFields();
    }

    private boolean validateInputs() {
        if (txtUserId.getText().trim().isEmpty() ||
                txtType.getText().trim().isEmpty() ||
                txtResultat.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Tous les champs (UserId, Type, Résultat) sont requis.");
            return false;
        }
        return true;
    }

    // Public methods for external use (e.g., from Main)
    public void ajouterHistorique(int userId, String type, String resultat) {
        Historique h = new Historique(0, userId, type, resultat, LocalDateTime.now());
        historiqueService.ajouterHistorique(h);
        loadHistorique();
    }

    public List<Historique> afficherHistorique() {
        return historiqueService.getAllHistorique();
    }
}