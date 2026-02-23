package org.example.service;

import org.example.model.Notification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NotificationService implements INotificationService {

    private List<Notification> notifications = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public void ajouterNotification(Notification notification) {

        notification.setId(idCounter++);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setStatus(false);

        notifications.add(notification);
    }

    @Override
    public void marquerCommeLue(int id) {

        Notification n = getNotificationById(id);
        if (n != null) {
            n.setStatus(true);
        }
    }

    @Override
    public void supprimerNotification(int id) {
        notifications.removeIf(n -> n.getId() == id);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notifications;
    }

    @Override
    public Notification getNotificationById(int id) {

        Optional<Notification> notification =
                notifications.stream().filter(n -> n.getId() == id).findFirst();

        return notification.orElse(null);
    }

    public void ajouterNotification(String s) {
    }
}
