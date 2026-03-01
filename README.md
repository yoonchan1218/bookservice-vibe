# Book Blog (Spring Boot + MyBatis + MySQL)

책 소개/리뷰 블로그 기본 골격 프로젝트입니다.

## 기술 스택
- Java 17
- Spring Boot 3.3.x
- MyBatis
- MySQL 8.x
- Thymeleaf
- HTML/CSS/JavaScript

## 실행 전 준비
1. MySQL 실행
2. `application.yml`의 DB 계정/비밀번호 확인
3. 데이터베이스 생성

```sql
CREATE DATABASE book_blog
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;
```

## 실행
현재 저장소에는 `gradlew` wrapper 파일이 없으므로 아래 중 하나로 실행합니다.

1. 로컬 Gradle 설치 후:
```bash
gradle bootRun
```

2. IDE(IntelliJ/Eclipse)에서 `BookBlogApplication` 실행

`schema.sql`, `data.sql`은 앱 시작 시 자동 실행됩니다.

## 주요 경로
- 홈: `/`
- 리뷰 목록: `/posts`
- 리뷰 상세: `/posts/{slug}`
- 도서 상세: `/books/{id}`
- 관리자 도서 등록: `/admin/books/new`
- 관리자 리뷰 작성: `/admin/posts/new`

