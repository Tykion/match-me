CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);
CREATE INDEX IF NOT EXISTS idx_users_profile_completed ON users (profile_completed);

CREATE INDEX IF NOT EXISTS idx_bio_gender ON bio_data (gender);
CREATE INDEX IF NOT EXISTS idx_bio_gender_pref ON bio_data (gender_preference);
CREATE INDEX IF NOT EXISTS idx_bio_relationship ON bio_data (relationship_preference);
CREATE INDEX IF NOT EXISTS idx_bio_age ON bio_data (age);
CREATE INDEX IF NOT EXISTS idx_bio_age_prefs ON bio_data (min_age_preference, max_age_preference);
CREATE INDEX IF NOT EXISTS idx_bio_filters ON bio_data (gender, gender_preference, relationship_preference, age);
CREATE INDEX IF NOT EXISTS idx_user_interests ON user_interests(interest);

CREATE INDEX IF NOT EXISTS idx_locations_user_id ON locations (user_id);
CREATE INDEX IF NOT EXISTS idx_locations_coordinates ON locations USING GIST (coordinates);

CREATE INDEX IF NOT EXISTS idx_dismissed_relationships ON dismissed_relationships (user_id, dismissed_user_id);

CREATE INDEX IF NOT EXISTS idx_connections_status ON connections (requester_id, receiver_id, status);