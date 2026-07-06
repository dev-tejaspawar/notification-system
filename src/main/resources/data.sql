-- Seed Users (MySQL compatible with explicit IDs)
INSERT IGNORE INTO users (id, name, email, phone) VALUES (1, 'Rahul Sharma', 'rahul@example.com', '+919876543210');
INSERT IGNORE INTO users (id, name, email, phone) VALUES (2, 'Priya Verma', 'priya@example.com', '+919123456789');
INSERT IGNORE INTO users (id, name, email, phone) VALUES (3, 'Amit Patel', 'amit@example.com', '+918765432100');

-- User 1 Preferences: Email=ON, SMS=OFF, Push=ON, InApp=ON
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (1, 1, 'EMAIL', true);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (2, 1, 'SMS', false);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (3, 1, 'PUSH', true);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (4, 1, 'IN_APP', true);

-- User 2 Preferences: Email=ON, SMS=ON, Push=OFF, InApp=ON
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (5, 2, 'EMAIL', true);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (6, 2, 'SMS', true);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (7, 2, 'PUSH', false);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (8, 2, 'IN_APP', true);

-- User 3 Preferences: All OFF
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (9, 3, 'EMAIL', false);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (10, 3, 'SMS', false);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (11, 3, 'PUSH', false);
INSERT IGNORE INTO user_preference (id, user_id, channel, opted_in) VALUES (12, 3, 'IN_APP', false);
