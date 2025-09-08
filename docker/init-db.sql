-- Create additional databases for different services if needed
CREATE DATABASE user_service_db;
CREATE DATABASE post_service_db;
CREATE DATABASE chat_service_db;
CREATE DATABASE feed_service_db;

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE user_service_db TO lambrk_user;
GRANT ALL PRIVILEGES ON DATABASE post_service_db TO lambrk_user;
GRANT ALL PRIVILEGES ON DATABASE chat_service_db TO lambrk_user;
GRANT ALL PRIVILEGES ON DATABASE feed_service_db TO lambrk_user;