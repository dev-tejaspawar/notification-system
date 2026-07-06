package com.notificationsystem.service.channel;

import com.notificationsystem.enums.ChannelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class InAppChannelStrategy implements ChannelStrategy {

    private static final Logger log = LoggerFactory.getLogger(InAppChannelStrategy.class);

    @Override
    public boolean send(Long userId, String title, String body) {
        log.info("IN-APP SENT to User {} | Title: {} | Body: {}", userId, title, body);
        return true;
    }

    @Override
    public ChannelType getChannelType() {
        return ChannelType.IN_APP;
    }
}
