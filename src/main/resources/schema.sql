CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  role ENUM('ADMIN','EDITOR') NOT NULL DEFAULT 'EDITOR',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  slug VARCHAR(120) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS books (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  subtitle VARCHAR(255) NULL,
  author VARCHAR(255) NOT NULL,
  publisher VARCHAR(255) NULL,
  isbn13 VARCHAR(13) NULL UNIQUE,
  published_date DATE NULL,
  description TEXT NULL,
  cover_image_url VARCHAR(500) NULL,
  page_count INT NULL,
  difficulty_level ENUM('BEGINNER','INTERMEDIATE','ADVANCED') NULL,
  category ENUM('DEVELOPMENT','CS','BIOTECH','ESSAY','OTHER') NOT NULL DEFAULT 'OTHER',
  reading_status ENUM('WANT_TO_READ','READING','COMPLETED','PAUSED') NOT NULL DEFAULT 'WANT_TO_READ',
  rating DECIMAL(2,1) NULL,
  read_start_date DATE NULL,
  read_end_date DATE NULL,
  last_read_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS posts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  category_id BIGINT NULL,
  title VARCHAR(255) NOT NULL,
  slug VARCHAR(260) NOT NULL UNIQUE,
  summary VARCHAR(500) NULL,
  content MEDIUMTEXT NOT NULL,
  post_type ENUM('REVIEW','READING_NOTE','STUDY_NOTE','PROJECT_REVIEW') NOT NULL DEFAULT 'REVIEW',
  status ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
  rating DECIMAL(2,1) NULL,
  view_count INT NOT NULL DEFAULT 0,
  published_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_posts_book FOREIGN KEY (book_id) REFERENCES books(id),
  CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users(id),
  CONSTRAINT fk_posts_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS tags (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  slug VARCHAR(100) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS post_tags (
  post_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (post_id, tag_id),
  CONSTRAINT fk_post_tags_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
  CONSTRAINT fk_post_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS book_tags (
  book_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (book_id, tag_id),
  CONSTRAINT fk_book_tags_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
  CONSTRAINT fk_book_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS comments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  writer_name VARCHAR(100) NOT NULL,
  writer_password_hash VARCHAR(255) NULL,
  content VARCHAR(1000) NOT NULL,
  is_deleted TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_comments_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS book_journals (
  book_id BIGINT PRIMARY KEY,
  selection_reason TEXT NULL,
  key_points TEXT NULL,
  impressive_part TEXT NULL,
  practical_applied TEXT NULL,
  recommended_for TEXT NULL,
  drawbacks TEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_book_journal_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS post_likes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  visitor_fingerprint VARCHAR(128) NOT NULL,
  ip_address VARCHAR(45) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_post_likes UNIQUE (post_id, visitor_fingerprint),
  CONSTRAINT fk_post_likes_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS book_recommendations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  source_book_id BIGINT NOT NULL,
  recommended_book_id BIGINT NOT NULL,
  score DECIMAL(4,2) NOT NULL DEFAULT 1.00,
  reason VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_book_recommendations UNIQUE (source_book_id, recommended_book_id),
  CONSTRAINT fk_book_reco_source FOREIGN KEY (source_book_id) REFERENCES books(id) ON DELETE CASCADE,
  CONSTRAINT fk_book_reco_target FOREIGN KEY (recommended_book_id) REFERENCES books(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reading_challenges (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  challenge_year SMALLINT NOT NULL,
  target_books INT NOT NULL DEFAULT 12,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_reading_challenge UNIQUE (user_id, challenge_year),
  CONSTRAINT fk_reading_challenge_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reading_sessions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  session_date DATE NOT NULL,
  pages_read INT NOT NULL DEFAULT 0,
  minutes_read INT NOT NULL DEFAULT 0,
  note VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_reading_session UNIQUE (user_id, book_id, session_date),
  CONSTRAINT fk_reading_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_reading_session_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
  INDEX idx_reading_sessions_user_date (user_id, session_date)
);

-- Existing DB compatibility for spring.sql.init.mode=always
SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'category'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN category ENUM('DEVELOPMENT','CS','BIOTECH','ESSAY','OTHER') NOT NULL DEFAULT 'OTHER'",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @posts_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'posts'
    AND COLUMN_NAME = 'post_type'
);
SET @posts_sql := IF(
  @posts_col_exists = 0,
  "ALTER TABLE posts ADD COLUMN post_type ENUM('REVIEW','READING_NOTE','STUDY_NOTE','PROJECT_REVIEW') NOT NULL DEFAULT 'REVIEW' AFTER content",
  "SELECT 1"
);
PREPARE posts_stmt FROM @posts_sql;
EXECUTE posts_stmt;
DEALLOCATE PREPARE posts_stmt;

SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'reading_status'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN reading_status ENUM('WANT_TO_READ','READING','COMPLETED','PAUSED') NOT NULL DEFAULT 'WANT_TO_READ'",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'rating'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN rating DECIMAL(2,1) NULL",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'read_start_date'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN read_start_date DATE NULL",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'read_end_date'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN read_end_date DATE NULL",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @books_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'books'
    AND COLUMN_NAME = 'last_read_at'
);
SET @books_sql := IF(
  @books_col_exists = 0,
  "ALTER TABLE books ADD COLUMN last_read_at DATETIME NULL",
  "SELECT 1"
);
PREPARE books_stmt FROM @books_sql;
EXECUTE books_stmt;
DEALLOCATE PREPARE books_stmt;

SET @users_col_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'users'
    AND COLUMN_NAME = 'email'
);
SET @users_sql := IF(
  @users_col_exists = 0,
  "ALTER TABLE users ADD COLUMN email VARCHAR(120) NULL AFTER username",
  "SELECT 1"
);
PREPARE users_stmt FROM @users_sql;
EXECUTE users_stmt;
DEALLOCATE PREPARE users_stmt;

UPDATE users
SET email = CONCAT(username, '@booklog.local')
WHERE email IS NULL OR TRIM(email) = '';

SET @users_email_index_exists := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'users'
    AND INDEX_NAME = 'uk_users_email'
);
SET @users_sql := IF(
  @users_email_index_exists = 0,
  "ALTER TABLE users ADD UNIQUE INDEX uk_users_email (email)",
  "SELECT 1"
);
PREPARE users_stmt FROM @users_sql;
EXECUTE users_stmt;
DEALLOCATE PREPARE users_stmt;

SET @users_email_nullable := (
  SELECT IFNULL(IS_NULLABLE, 'NO')
  FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'users'
    AND COLUMN_NAME = 'email'
  LIMIT 1
);
SET @users_sql := IF(
  @users_email_nullable = 'YES',
  "ALTER TABLE users MODIFY COLUMN email VARCHAR(120) NOT NULL",
  "SELECT 1"
);
PREPARE users_stmt FROM @users_sql;
EXECUTE users_stmt;
DEALLOCATE PREPARE users_stmt;

-- NOTE:
-- `spring.sql.init.mode=always` 환경에서 재기동 시 중복 생성 오류를 피하기 위해
-- 인덱스 생성은 운영 마이그레이션 도구(Flyway/Liquibase)에서 관리하는 것을 권장합니다.
