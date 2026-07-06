package com.notificationsystem.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.notificationsystem.enums.ChannelType;
import com.notificationsystem.enums.DeliveryStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChannelResult {

    private ChannelType channel;
    private DeliveryStatus status;
    private String reason;
}
