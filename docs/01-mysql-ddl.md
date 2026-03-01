# Book Blog MySQL DDL (Draft)

## 목표
- 책 소개 블로그용 핵심 스키마 정의
- Spring Boot + MyBatis에서 바로 사용 가능한 구조
- 확장 가능한 관계(태그, 좋아요, 추천) 포함

## 데이터베이스 생성
```sql
CREATE DATABASE IF NOT EXISTS book_blog
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE book_blog;
```

## 테이블 DDL
```sql
-- 1) 사용자(관리자/에디터)
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  role ENUM('ADMIN','EDITOR') NOT NULL DEFAULT 'EDITOR',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2) 카테고리
CREATE TABLE categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  slug VARCHAR(120) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3) 책
CREATE TABLE books (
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
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4) 게시글(리뷰/소개)
CREATE TABLE posts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  category_id BIGINT NULL,
  title VARCHAR(255) NOT NULL,
  slug VARCHAR(260) NOT NULL UNIQUE,
  summary VARCHAR(500) NULL,
  content MEDIUMTEXT NOT NULL,
  status ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
  rating DECIMAL(2,1) NULL, -- 0.0 ~ 5.0
  view_count INT NOT NULL DEFAULT 0,
  published_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_posts_book FOREIGN KEY (book_id) REFERENCES books(id),
  CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users(id),
  CONSTRAINT fk_posts_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- 5) 태그
CREATE TABLE tags (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  slug VARCHAR(100) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6) 게시글-태그 매핑
CREATE TABLE post_tags (
  post_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (post_id, tag_id),
  CONSTRAINT fk_post_tags_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
  CONSTRAINT fk_post_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

-- 7) 댓글
CREATE TABLE comments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  writer_name VARCHAR(100) NOT NULL,
  writer_password_hash VARCHAR(255) NULL, -- 비회원 수정/삭제용(선택)
  content VARCHAR(1000) NOT NULL,
  is_deleted TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_comments_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 8) 게시글 좋아요(중복 방지용 fingerprint/ip 조합)
CREATE TABLE post_likes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  visitor_fingerprint VARCHAR(128) NOT NULL,
  ip_address VARCHAR(45) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_post_likes UNIQUE (post_id, visitor_fingerprint),
  CONSTRAINT fk_post_likes_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- 9) 연관 도서 추천
CREATE TABLE book_recommendations (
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
```

## 인덱스 권장안
```sql
CREATE INDEX idx_posts_status_published_at ON posts(status, published_at DESC);
CREATE INDEX idx_posts_book_id ON posts(book_id);
CREATE INDEX idx_posts_category_id ON posts(category_id);
CREATE INDEX idx_posts_view_count ON posts(view_count DESC);
CREATE FULLTEXT INDEX ftx_posts_title_summary_content ON posts(title, summary, content);

CREATE INDEX idx_books_title_author ON books(title, author);
CREATE INDEX idx_comments_post_created_at ON comments(post_id, created_at DESC);
```

## 샘플 초기 데이터 (선택)
```sql
INSERT INTO users(username, password_hash, nickname, role)
VALUES ('admin', '$2a$10$replace-with-bcrypt', '운영자', 'ADMIN');

INSERT INTO categories(name, slug)
VALUES ('소설', 'novel'), ('자기계발', 'self-growth'), ('기술서', 'tech');
```

## 비고
- `writer_password_hash`는 비회원 댓글 수정/삭제를 허용할 때 사용
- 검색 품질이 중요하면 추후 Elasticsearch/OpenSearch 연동 고려
- 운영 전 `password_hash`는 반드시 BCrypt 이상으로 관리
