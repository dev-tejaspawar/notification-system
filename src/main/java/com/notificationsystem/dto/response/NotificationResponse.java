package com.notificationsystem.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Long userId;
    private String title;
    private List<ChannelResult> results;
}
