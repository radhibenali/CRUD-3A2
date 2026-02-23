package org.example.service;

import org.example.model.Notification;

import java.util.List;

public interface INotificationService {

    void ajouterNotification(Notification notification);

    void marquerCommeLue(int id);

    void supprimerNotification(int id);

    List<Notification> getAllNotifications();

    Notification getNotificationById(int id);
}
