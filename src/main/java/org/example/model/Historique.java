package org.example.model;

import java.time.LocalDateTime;

public class Historique {

    private int id;
    private int userId;
    private String typeActivite;
    private String resultat;
    private LocalDateTime date;

    public Historique() {}

    public Historique(int id, int userId, String typeActivite, String resultat, LocalDateTime date) {
        this.id = id;
        this.userId = userId;
        this.typeActivite = typeActivite;
        this.resultat = resultat;
        this.date = date;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTypeActivite() { return typeActivite; }
    public void setTypeActivite(String typeActivite) { this.typeActivite = typeActivite; }

    public String getResultat() { return resultat; }
    public void setResultat(String resultat) { this.resultat = resultat; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
}