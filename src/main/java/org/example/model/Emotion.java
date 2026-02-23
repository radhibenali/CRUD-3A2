package org.example.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Emotion {

    private IntegerProperty id = new SimpleIntegerProperty();
    private IntegerProperty humeur = new SimpleIntegerProperty();
    private IntegerProperty stress = new SimpleIntegerProperty();
    private IntegerProperty sommeil = new SimpleIntegerProperty();
    private StringProperty notes = new SimpleStringProperty();
    private ObjectProperty<LocalDate> date = new SimpleObjectProperty<>();

    public Emotion() {}

    public Emotion(int humeur, int stress, int sommeil, String notes) {
        this.humeur.set(humeur);
        this.stress.set(stress);
        this.sommeil.set(sommeil);
        this.notes.set(notes);
        this.date.set(LocalDate.now());
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // humeur
    public int getHumeur() { return humeur.get(); }
    public void setHumeur(int humeur) { this.humeur.set(humeur); }
    public IntegerProperty humeurProperty() { return humeur; }

    // stress
    public int getStress() { return stress.get(); }
    public void setStress(int stress) { this.stress.set(stress); }
    public IntegerProperty stressProperty() { return stress; }

    // sommeil
    public int getSommeil() { return sommeil.get(); }
    public void setSommeil(int sommeil) { this.sommeil.set(sommeil); }
    public IntegerProperty sommeilProperty() { return sommeil; }

    // notes
    public String getNotes() { return notes.get(); }
    public void setNotes(String notes) { this.notes.set(notes); }
    public StringProperty notesProperty() { return notes; }

    // date
    public LocalDate getDate() { return date.get(); }
    public void setDate(LocalDate date) { this.date.set(date); }
    public ObjectProperty<LocalDate> dateProperty() { return date; }
}
