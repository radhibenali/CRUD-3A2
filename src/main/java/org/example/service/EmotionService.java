package org.example.service;

import org.example.model.Emotion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmotionService implements IEmotionService {

    private List<Emotion> emotions = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public void ajouterEmotion(Emotion emotion) {

        emotion.setId(idCounter++);
        emotion.setDate(LocalDate.now());

        emotions.add(emotion);
    }

    @Override
    public void modifierEmotion(Emotion emotion) {

        for (Emotion e : emotions) {
            if (e.getId() == emotion.getId()) {
                e.setHumeur(emotion.getHumeur());
                e.setStress(emotion.getStress());
                e.setSommeil(emotion.getSommeil());
                e.setNotes(emotion.getNotes());
                break;
            }
        }
    }

    @Override
    public void supprimerEmotion(int id) {
        emotions.removeIf(e -> e.getId() == id);
    }

    @Override
    public List<Emotion> getAllEmotions() {
        return emotions;
    }

    @Override
    public Emotion getEmotionById(int id) {
        Optional<Emotion> emotion =
                emotions.stream().filter(e -> e.getId() == id).findFirst();

        return emotion.orElse(null);
    }

    @Override
    public double calculerScoreMental() {

        return emotions.stream()
                .mapToDouble(e ->
                        (e.getHumeur() * 0.5)
                                - (e.getStress() * 0.3)
                                + (e.getSommeil() * 0.2)
                )
                .average()
                .orElse(0);
    }
}
