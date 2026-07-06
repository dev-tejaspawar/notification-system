package com.notificationsystem.service.channel;

import com.notificationsystem.enums.ChannelType;

/**
 * Strategy interface for notification channel dispatchers.
 * Each channel (EMAIL, SMS, PUSH, IN_APP) implements this interface.
 */
public interface ChannelStrategy {

    /**
     * Send a notification through this channel.
     *
     * @param userId the recipient user ID
     * @param title  the notification title
     * @param body   the notification body
     * @return true if dispatch was successful, false otherwise
     */
    boolean send(Long userId, String title, String body);

    /**
     * @return the channel type this strategy handles
     */
    ChannelType getChannelType();
}
