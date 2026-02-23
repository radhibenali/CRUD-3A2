package org.example.service;

import org.example.model.Emotion;

import java.util.List;

public interface IEmotionService {

    void ajouterEmotion(Emotion emotion);

    void modifierEmotion(Emotion emotion);

    void supprimerEmotion(int id);

    List<Emotion> getAllEmotions();

    Emotion getEmotionById(int id);

    double calculerScoreMental();
}
