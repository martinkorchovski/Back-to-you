ALTER TABLE users RENAME COLUMN profile_picture_url TO profile_picture_file;
ALTER TABLE users ALTER COLUMN profile_picture_file TYPE VARCHAR(100);