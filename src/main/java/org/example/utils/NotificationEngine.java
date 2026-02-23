package org.example.utils;

import org.example.model.Emotion;
import org.example.service.EmotionService;
import org.example.service.NotificationService;

import java.util.List;

public class NotificationEngine {

    public static void analyser(EmotionService emotionService,
                                NotificationService notificationService) {


        List<Emotion> emotions = emotionService.getAllEmotions();


        for (Emotion e : emotions) {

            if (e.getStress() > 8) {
                notificationService.ajouterNotification("Stress élevé détecté !");
            }

            if (e.getSommeil() < 5) {
                notificationService.ajouterNotification("Manque de sommeil !");
            }

            if (e.getHumeur() < 4) {
                notificationService.ajouterNotification("Humeur basse détectée.");
            }
        }


        double score = emotionService.calculerScoreMental();

        if (score > 5) {
            notificationService.ajouterNotification("État mental global positif.");
        } else {
            notificationService.ajouterNotification("État mental à surveiller.");
        }
    }
}
