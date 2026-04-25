-- BookNest Database Initialization
-- Creates separate databases for each microservice

CREATE DATABASE IF NOT EXISTS booknest_auth;
CREATE DATABASE IF NOT EXISTS booknest_books;
CREATE DATABASE IF NOT EXISTS booknest_cart;
CREATE DATABASE IF NOT EXISTS booknest_orders;
CREATE DATABASE IF NOT EXISTS booknest_wallet;
CREATE DATABASE IF NOT EXISTS booknest_reviews;
CREATE DATABASE IF NOT EXISTS booknest_notifications;
CREATE DATABASE IF NOT EXISTS booknest_wishlist;

-- Grant privileges
GRANT ALL PRIVILEGES ON booknest_auth.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_books.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_cart.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_orders.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_wallet.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_reviews.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_notifications.* TO 'booknest'@'%';
GRANT ALL PRIVILEGES ON booknest_wishlist.* TO 'booknest'@'%';

FLUSH PRIVILEGES;
