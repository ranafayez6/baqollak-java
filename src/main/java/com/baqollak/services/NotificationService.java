package com.baqollak.services;

import com.baqollak.models.Notification;
import com.baqollak.models.Post;
import com.baqollak.models.User;
import com.baqollak.models.enums.NotificationType;

import java.util.List;

public interface NotificationService {

    void notify(User recipient, User actor, NotificationType type, Post post);

    List<Notification> forUser(User user);

    long unreadCount(User user);

    void markAllRead(User user);
}
