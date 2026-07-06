package com.notificationsystem.entity;

import com.notificationsystem.enums.ChannelType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preference")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChannelType channel;

    @Builder.Default
    @Column(name = "opted_in", nullable = false)
    private Boolean optedIn = true;
}
