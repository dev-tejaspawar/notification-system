package com.notificationsystem.repository;

import com.notificationsystem.entity.UserPreference;
import com.notificationsystem.enums.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {

    Optional<UserPreference> findByUserIdAndChannel(Long userId, ChannelType channel);
}
