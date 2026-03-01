INSERT INTO users(username, email, password_hash, nickname, role)
VALUES
  ('admin', 'admin@booklog.local', 'pbkdf2$120000$iaApV7qCmOj5jaecR3XUGg==$RI87qneJHVDXnqzRXEepvFq9gyVyKZ1caOjy04ouH3E=', '운영자', 'ADMIN'),
  ('editor', 'editor@booklog.local', 'pbkdf2$120000$CCQxi2TFociHmO3Tk9KOIQ==$f4wAkGoKANFE2SnBuijcK3KXU2Q0qG4Mz3AJga9kcD4=', '에디터', 'EDITOR')
ON DUPLICATE KEY UPDATE
  email = VALUES(email),
  password_hash = VALUES(password_hash),
  nickname = VALUES(nickname),
  role = VALUES(role);

INSERT INTO categories(name, slug)
VALUES
  ('소설', 'novel'),
  ('자기계발', 'self-growth'),
  ('기술서', 'tech'),
  ('인문', 'humanities')
ON DUPLICATE KEY UPDATE name = name;

INSERT INTO books(
  title, author, publisher, isbn13, description, cover_image_url, difficulty_level,
  category, reading_status, rating, read_start_date, read_end_date, last_read_at
)
VALUES
  ('클린 코드', '로버트 C. 마틴', '인사이트', '9788966260959', '읽기 좋은 코드 작성 원칙을 다룬 고전.', 'https://placehold.co/300x420?text=Clean+Code', 'INTERMEDIATE', 'DEVELOPMENT', 'COMPLETED', 4.8, '2025-01-04', '2025-01-20', NOW()),
  ('데일 카네기 인간관계론', '데일 카네기', '현대지성', '9788990336637', '인간관계와 커뮤니케이션의 기본서.', 'https://placehold.co/300x420?text=Human+Relations', 'BEGINNER', 'ESSAY', 'READING', 4.2, '2026-02-01', NULL, NOW()),
  ('해리 포터와 마법사의 돌', 'J.K. 롤링', '문학수첩', '9788983920676', '판타지 소설의 대표작.', 'https://placehold.co/300x420?text=Harry+Potter', 'BEGINNER', 'OTHER', 'WANT_TO_READ', NULL, NULL, NULL, NOW())
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  author = VALUES(author),
  category = VALUES(category),
  reading_status = VALUES(reading_status),
  rating = VALUES(rating),
  read_start_date = VALUES(read_start_date),
  read_end_date = VALUES(read_end_date),
  last_read_at = VALUES(last_read_at);

INSERT INTO posts(book_id, author_id, category_id, title, slug, summary, content, post_type, status, rating, published_at)
SELECT b.id, 1, c.id,
       CONCAT(b.title, ' 리뷰'),
       CONCAT('review-', b.id),
       CONCAT(b.title, '를 읽고 핵심 포인트를 정리했습니다.'),
       CONCAT('<p>', b.title, '의 핵심 내용을 정리한 샘플 리뷰입니다.</p><p>실제 글을 여기에 작성하세요.</p>'),
       'REVIEW',
       'PUBLISHED',
       4.5,
       NOW()
FROM books b
LEFT JOIN categories c ON c.slug = 'tech'
ON DUPLICATE KEY UPDATE
  book_id = VALUES(book_id),
  author_id = VALUES(author_id),
  category_id = VALUES(category_id),
  title = VALUES(title),
  summary = VALUES(summary),
  content = VALUES(content),
  post_type = VALUES(post_type),
  status = VALUES(status),
  rating = VALUES(rating),
  published_at = VALUES(published_at);

INSERT INTO tags(name, slug)
VALUES
  ('클린코드', 'clean-code'),
  ('리팩토링', 'refactoring'),
  ('스프링부트', 'spring-boot'),
  ('독서노트', 'reading-note'),
  ('커뮤니케이션', 'communication'),
  ('판타지', 'fantasy')
ON DUPLICATE KEY UPDATE
  name = VALUES(name);

INSERT INTO book_tags (book_id, tag_id)
SELECT b.id, t.id
FROM books b
JOIN tags t
  ON (b.title = '클린 코드' AND t.slug IN ('clean-code', 'refactoring'))
  OR (b.title = '데일 카네기 인간관계론' AND t.slug IN ('communication', 'reading-note'))
  OR (b.title = '해리 포터와 마법사의 돌' AND t.slug IN ('fantasy'))
ON DUPLICATE KEY UPDATE
  book_id = VALUES(book_id);

INSERT INTO post_tags (post_id, tag_id)
SELECT p.id, t.id
FROM posts p
JOIN tags t
  ON (p.slug = 'review-1' AND t.slug IN ('clean-code', 'spring-boot'))
  OR (p.slug = 'review-2' AND t.slug IN ('communication', 'reading-note'))
  OR (p.slug = 'review-3' AND t.slug IN ('fantasy'))
ON DUPLICATE KEY UPDATE
  post_id = VALUES(post_id);

INSERT INTO book_journals (
  book_id, selection_reason, key_points, impressive_part,
  practical_applied, recommended_for, drawbacks
)
SELECT
  b.id,
  CONCAT(b.title, '를 읽게 된 계기를 기록합니다.'),
  '핵심 포인트를 3~5개로 요약합니다.',
  '인상 깊은 문장이나 개념을 정리합니다.',
  '프로젝트/학습 방식에 적용한 내용을 기록합니다.',
  '추천 대상과 활용 상황을 적습니다.',
  '아쉬운 점이나 한계를 간단히 남깁니다.'
FROM books b
WHERE NOT EXISTS (
  SELECT 1 FROM book_journals j WHERE j.book_id = b.id
);

INSERT INTO reading_challenges (user_id, challenge_year, target_books)
VALUES
  (1, 2025, 16),
  (1, 2026, 18)
ON DUPLICATE KEY UPDATE
  target_books = VALUES(target_books);

INSERT INTO reading_sessions (user_id, book_id, session_date, pages_read, minutes_read, note)
SELECT
  1,
  b.id,
  v.session_date,
  v.pages_read,
  v.minutes_read,
  v.note
FROM books b
JOIN (
  SELECT '클린 코드' AS book_title, '2026-01-10' AS session_date, 24 AS pages_read, 40 AS minutes_read, '리팩토링 챕터 정리' AS note
  UNION ALL SELECT '클린 코드', '2026-01-11', 18, 32, '함수 설계 원칙 복습'
  UNION ALL SELECT '데일 카네기 인간관계론', '2026-02-27', 20, 35, '대화법 챕터 기록'
  UNION ALL SELECT '데일 카네기 인간관계론', '2026-02-28', 26, 44, '관계 개선 포인트 정리'
  UNION ALL SELECT '데일 카네기 인간관계론', '2026-03-01', 22, 38, '실천 항목 체크'
) v ON v.book_title = b.title
ON DUPLICATE KEY UPDATE
  pages_read = VALUES(pages_read),
  minutes_read = VALUES(minutes_read),
  note = VALUES(note);
