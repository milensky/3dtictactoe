-- Google sign-in: users created through Google have no local password.
ALTER TABLE app_user MODIFY COLUMN password VARCHAR(100) NULL;
ALTER TABLE app_user ADD COLUMN google_id VARCHAR(255) NULL;
ALTER TABLE app_user ADD COLUMN email VARCHAR(255) NULL;
ALTER TABLE app_user ADD CONSTRAINT uk_app_user_google_id UNIQUE (google_id);
