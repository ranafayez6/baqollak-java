package com.baqollak.services.impl;

import com.baqollak.models.Notification;
import com.baqollak.models.Post;
import com.baqollak.models.User;
import com.baqollak.models.enums.NotificationType;
import com.baqollak.repositories.BlockRepository;
import com.baqollak.repositories.MuteRepository;
import com.baqollak.repositories.NotificationRepository;
import com.baqollak.services.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final BlockRepository blockRepository;
    private final MuteRepository muteRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository, BlockRepository blockRepository,
                                   MuteRepository muteRepository) {
        this.notificationRepository = notificationRepository;
        this.blockRepository = blockRepository;
        this.muteRepository = muteRepository;
    }

    @Override
    public void notify(User recipient, User actor, NotificationType type, Post post) {
        if (recipient == null || actor == null || recipient.isSameAs(actor)) return;
        notificationRepository.save(new Notification(recipient, actor, type, post));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> forUser(User user) {
        return notificationRepository.findTop100ByRecipientOrderByCreatedAtDesc(user).stream()
                .filter(n -> !blockRepository.existsByUserAndTarget(user, n.getActor()))
                .filter(n -> !muteRepository.existsByUserAndTarget(user, n.getActor()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(User user) {
        return user == null ? 0 : notificationRepository.countByRecipientAndReadFalse(user);
    }

    @Override
    public void markAllRead(User user) {
        notificationRepository.markAllRead(user);
    }
}
