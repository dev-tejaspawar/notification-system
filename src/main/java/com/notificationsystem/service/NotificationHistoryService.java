package com.notificationsystem.service;

import com.notificationsystem.entity.NotificationHistory;
import com.notificationsystem.enums.ChannelType;
import com.notificationsystem.enums.DeliveryStatus;
import com.notificationsystem.repository.NotificationHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Separate service for persisting notification history records.
 * Uses REQUIRES_NEW propagation so that each history log is committed
 * independently — even if the parent transaction rolls back,
 * the audit trail is preserved.
 */
@Service
@RequiredArgsConstructor
public class NotificationHistoryService {

    private final NotificationHistoryRepository historyRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveHistory(Long userId, ChannelType channel, String title,
                            String body, DeliveryStatus status, String reason) {
        NotificationHistory history = NotificationHistory.builder()
                .userId(userId)
                .channel(channel)
                .title(title)
                .body(body)
                .status(status)
                .reason(reason)
                .build();
        historyRepository.save(history);
    }
}
