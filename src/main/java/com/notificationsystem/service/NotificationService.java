package com.notificationsystem.service;

import com.notificationsystem.dto.request.NotificationRequest;
import com.notificationsystem.dto.response.ChannelResult;
import com.notificationsystem.dto.response.NotificationResponse;
import com.notificationsystem.entity.UserPreference;
import com.notificationsystem.enums.ChannelType;
import com.notificationsystem.enums.DeliveryStatus;
import com.notificationsystem.exception.UserNotFoundException;
import com.notificationsystem.repository.UserPreferenceRepository;
import com.notificationsystem.repository.UserRepository;
import com.notificationsystem.service.channel.ChannelStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NotificationService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final NotificationHistoryService historyService;
    private final Map<ChannelType, ChannelStrategy> channelStrategies;

    public NotificationService(UserRepository userRepository,
                               UserPreferenceRepository preferenceRepository,
                               NotificationHistoryService historyService,
                               List<ChannelStrategy> strategies) {
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.historyService = historyService;
        this.channelStrategies = strategies.stream()
                .collect(Collectors.toMap(ChannelStrategy::getChannelType, Function.identity()));
    }

    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        Long userId = request.getUserId();

        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        List<ChannelResult> results = new ArrayList<>();

        for (ChannelType channel : request.getChannels()) {
            ChannelResult result = processChannel(userId, channel, request.getTitle(), request.getBody());
            results.add(result);
        }

        return NotificationResponse.builder()
                .userId(userId)
                .title(request.getTitle())
                .results(results)
                .build();
    }

    private ChannelResult processChannel(Long userId, ChannelType channel, String title, String body) {
        // Check user preference
        Optional<UserPreference> preference = preferenceRepository.findByUserIdAndChannel(userId, channel);

        if (preference.isPresent() && !preference.get().getOptedIn()) {
            // User opted out — SKIP
            String reason = "User opted out of " + channel;
            log.info("SKIPPED {} for User {} — {}", channel, userId, reason);

            historyService.saveHistory(userId, channel, title, body, DeliveryStatus.SKIPPED, reason);

            return ChannelResult.builder()
                    .channel(channel)
                    .status(DeliveryStatus.SKIPPED)
                    .reason(reason)
                    .build();
        }

        // Attempt dispatch via strategy
        ChannelStrategy strategy = channelStrategies.get(channel);
        if (strategy == null) {
            String reason = "No strategy found for channel: " + channel;
            historyService.saveHistory(userId, channel, title, body, DeliveryStatus.FAILED, reason);

            return ChannelResult.builder()
                    .channel(channel)
                    .status(DeliveryStatus.FAILED)
                    .reason(reason)
                    .build();
        }

        try {
            boolean success = strategy.send(userId, title, body);
            DeliveryStatus status = success ? DeliveryStatus.SUCCESS : DeliveryStatus.FAILED;
            String reason = success ? null : "Channel dispatch returned failure";

            historyService.saveHistory(userId, channel, title, body, status, reason);

            return ChannelResult.builder()
                    .channel(channel)
                    .status(status)
                    .reason(reason)
                    .build();
        } catch (Exception e) {
            String reason = "Exception during dispatch: " + e.getMessage();
            log.error("FAILED {} for User {} — {}", channel, userId, reason);

            historyService.saveHistory(userId, channel, title, body, DeliveryStatus.FAILED, reason);

            return ChannelResult.builder()
                    .channel(channel)
                    .status(DeliveryStatus.FAILED)
                    .reason(reason)
                    .build();
        }
    }
}
