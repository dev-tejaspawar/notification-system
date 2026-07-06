package com.notificationsystem.service;

import com.notificationsystem.dto.request.NotificationRequest;
import com.notificationsystem.dto.response.ChannelResult;
import com.notificationsystem.dto.response.NotificationResponse;
import com.notificationsystem.entity.User;
import com.notificationsystem.entity.UserPreference;
import com.notificationsystem.enums.ChannelType;
import com.notificationsystem.enums.DeliveryStatus;
import com.notificationsystem.exception.UserNotFoundException;
import com.notificationsystem.repository.UserPreferenceRepository;
import com.notificationsystem.repository.UserRepository;
import com.notificationsystem.service.channel.ChannelStrategy;
import com.notificationsystem.service.channel.EmailChannelStrategy;
import com.notificationsystem.service.channel.PushChannelStrategy;
import com.notificationsystem.service.channel.SmsChannelStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserPreferenceRepository preferenceRepository;

    @Mock
    private NotificationHistoryService historyService;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        List<ChannelStrategy> strategies = Arrays.asList(
                new EmailChannelStrategy(),
                new SmsChannelStrategy(),
                new PushChannelStrategy()
        );
        notificationService = new NotificationService(
                userRepository, preferenceRepository, historyService, strategies);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user does not exist")
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        NotificationRequest request = NotificationRequest.builder()
                .userId(99L)
                .title("Test")
                .body("Body")
                .channels(List.of(ChannelType.EMAIL))
                .build();

        assertThatThrownBy(() -> notificationService.sendNotification(request))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Should send notification successfully when user has opted in")
    void shouldSendWhenOptedIn() {
        User user = User.builder().id(1L).name("Test User").email("test@test.com").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserPreference pref = UserPreference.builder()
                .channel(ChannelType.EMAIL).optedIn(true).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.EMAIL))
                .thenReturn(Optional.of(pref));

        NotificationRequest request = NotificationRequest.builder()
                .userId(1L)
                .title("Hello")
                .body("World")
                .channels(List.of(ChannelType.EMAIL))
                .build();

        NotificationResponse response = notificationService.sendNotification(request);

        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getResults()).hasSize(1);
        assertThat(response.getResults().get(0).getStatus()).isEqualTo(DeliveryStatus.SUCCESS);
        assertThat(response.getResults().get(0).getChannel()).isEqualTo(ChannelType.EMAIL);
    }

    @Test
    @DisplayName("Should skip notification when user has opted out of channel")
    void shouldSkipWhenOptedOut() {
        User user = User.builder().id(1L).name("Test User").email("test@test.com").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserPreference pref = UserPreference.builder()
                .channel(ChannelType.SMS).optedIn(false).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.SMS))
                .thenReturn(Optional.of(pref));

        NotificationRequest request = NotificationRequest.builder()
                .userId(1L)
                .title("Promo")
                .body("Discount")
                .channels(List.of(ChannelType.SMS))
                .build();

        NotificationResponse response = notificationService.sendNotification(request);

        assertThat(response.getResults()).hasSize(1);
        ChannelResult result = response.getResults().get(0);
        assertThat(result.getStatus()).isEqualTo(DeliveryStatus.SKIPPED);
        assertThat(result.getReason()).contains("opted out");
    }

    @Test
    @DisplayName("Should handle multiple channels with mixed preferences")
    void shouldHandleMixedPreferences() {
        User user = User.builder().id(1L).name("Test User").email("test@test.com").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // EMAIL opted in
        UserPreference emailPref = UserPreference.builder()
                .channel(ChannelType.EMAIL).optedIn(true).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.EMAIL))
                .thenReturn(Optional.of(emailPref));

        // SMS opted out
        UserPreference smsPref = UserPreference.builder()
                .channel(ChannelType.SMS).optedIn(false).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.SMS))
                .thenReturn(Optional.of(smsPref));

        // PUSH opted in
        UserPreference pushPref = UserPreference.builder()
                .channel(ChannelType.PUSH).optedIn(true).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.PUSH))
                .thenReturn(Optional.of(pushPref));

        NotificationRequest request = NotificationRequest.builder()
                .userId(1L)
                .title("Order")
                .body("Confirmed")
                .channels(List.of(ChannelType.EMAIL, ChannelType.SMS, ChannelType.PUSH))
                .build();

        NotificationResponse response = notificationService.sendNotification(request);

        assertThat(response.getResults()).hasSize(3);

        // EMAIL = SUCCESS
        assertThat(response.getResults().get(0).getChannel()).isEqualTo(ChannelType.EMAIL);
        assertThat(response.getResults().get(0).getStatus()).isEqualTo(DeliveryStatus.SUCCESS);

        // SMS = SKIPPED
        assertThat(response.getResults().get(1).getChannel()).isEqualTo(ChannelType.SMS);
        assertThat(response.getResults().get(1).getStatus()).isEqualTo(DeliveryStatus.SKIPPED);

        // PUSH = SUCCESS
        assertThat(response.getResults().get(2).getChannel()).isEqualTo(ChannelType.PUSH);
        assertThat(response.getResults().get(2).getStatus()).isEqualTo(DeliveryStatus.SUCCESS);
    }

    @Test
    @DisplayName("Should send notification when no preference record exists (default allow)")
    void shouldSendWhenNoPreferenceExists() {
        User user = User.builder().id(1L).name("Test User").email("test@test.com").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // No preference record — defaults to allowing
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.EMAIL))
                .thenReturn(Optional.empty());

        NotificationRequest request = NotificationRequest.builder()
                .userId(1L)
                .title("Welcome")
                .body("Hello!")
                .channels(List.of(ChannelType.EMAIL))
                .build();

        NotificationResponse response = notificationService.sendNotification(request);

        assertThat(response.getResults().get(0).getStatus()).isEqualTo(DeliveryStatus.SUCCESS);
    }

    @Test
    @DisplayName("Should log history for every dispatch attempt")
    void shouldLogHistoryForEveryDispatch() {
        User user = User.builder().id(1L).name("Test User").email("test@test.com").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserPreference pref = UserPreference.builder()
                .channel(ChannelType.EMAIL).optedIn(true).build();
        when(preferenceRepository.findByUserIdAndChannel(1L, ChannelType.EMAIL))
                .thenReturn(Optional.of(pref));

        NotificationRequest request = NotificationRequest.builder()
                .userId(1L)
                .title("Test")
                .body("Body")
                .channels(List.of(ChannelType.EMAIL))
                .build();

        notificationService.sendNotification(request);

        verify(historyService, times(1)).saveHistory(
                eq(1L), eq(ChannelType.EMAIL), eq("Test"), eq("Body"),
                eq(DeliveryStatus.SUCCESS), isNull());
    }
}
