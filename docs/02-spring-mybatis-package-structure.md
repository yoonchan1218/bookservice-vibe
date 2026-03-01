# Spring Boot + MyBatis 패키지 구조 템플릿

## 목표
- 기능 중심(feature-based) 구조로 유지보수성 확보
- Controller/Service/Repository/Mapper/XML 역할 분리
- 블로그 핵심 도메인(books, posts, comments, admin) 우선

## 권장 디렉터리 구조
```text
src/
  main/
    java/com/example/bookblog/
      BookBlogApplication.java
      common/
        config/
          WebConfig.java
          MyBatisConfig.java
          SecurityConfig.java
        exception/
          GlobalExceptionHandler.java
          BusinessException.java
          ErrorCode.java
        model/
          PageRequest.java
          PageResponse.java
        util/
          SlugUtils.java
          DateTimeUtils.java
      domain/
        books/
          controller/
            BookController.java
          service/
            BookService.java
            BookServiceImpl.java
          repository/
            BookRepository.java
          mapper/
            BookMapper.java
          dto/
            BookCreateRequest.java
            BookUpdateRequest.java
            BookResponse.java
            BookSummaryResponse.java
        posts/
          controller/
            PostController.java
          service/
            PostService.java
            PostServiceImpl.java
          repository/
            PostRepository.java
          mapper/
            PostMapper.java
          dto/
            PostCreateRequest.java
            PostUpdateRequest.java
            PostDetailResponse.java
            PostListItemResponse.java
        comments/
          controller/
            CommentController.java
          service/
            CommentService.java
            CommentServiceImpl.java
          repository/
            CommentRepository.java
          mapper/
            CommentMapper.java
          dto/
            CommentCreateRequest.java
            CommentResponse.java
        admin/
          controller/
            AdminPostController.java
            AdminBookController.java
          service/
            AdminPostService.java
            AdminBookService.java
      infrastructure/
        persistence/
          mybatis/
            typehandler/
              EnumTypeHandler.java
        security/
          auth/
            AdminAuthService.java
            PasswordEncoderProvider.java

    resources/
      application.yml
      application-local.yml
      mapper/
        books/
          BookMapper.xml
        posts/
          PostMapper.xml
        comments/
          CommentMapper.xml
        admin/
          AdminPostMapper.xml
      templates/
        layout/
          header.html
          footer.html
        home/
          index.html
        posts/
          list.html
          detail.html
        admin/
          post-form.html
          book-form.html
      static/
        css/
          reset.css
          common.css
          home.css
          post.css
          admin.css
        js/
          common.js
          post.js
          admin.js
        images/
```

## 계층 책임
- `controller`: 요청/응답, 파라미터 검증, view/JSON 반환
- `service`: 유스케이스 단위 비즈니스 로직
- `repository`: DB 접근 추상화(Mapper 호출 조합)
- `mapper + mapper.xml`: SQL 작성, 결과 매핑
- `dto`: 외부 입출력 모델 (Entity 대용)

## 네이밍 규칙
- Controller: `XxxController`
- Service 인터페이스/구현: `XxxService`, `XxxServiceImpl`
- Mapper: `XxxMapper` + `XxxMapper.xml`
- DTO: `CreateRequest`, `UpdateRequest`, `Response`, `ListItemResponse`

## MyBatis 설정 포인트
```yaml
mybatis:
  mapper-locations: classpath:/mapper/**/*.xml
  type-aliases-package: com.example.bookblog.domain
  configuration:
    map-underscore-to-camel-case: true
    default-fetch-size: 100
    default-statement-timeout: 30
```

## 초기 구현 우선순위
1. `books`, `posts` 도메인 CRUD
2. 목록/상세 검색 쿼리 + 페이징
3. 댓글 도메인
4. 관리자 인증/인가

## 컨트롤러 URL 예시
- `GET /` 메인
- `GET /posts` 리뷰 목록
- `GET /posts/{slug}` 리뷰 상세
- `GET /books/{id}` 도서 상세
- `POST /comments` 댓글 작성
- `GET /admin/posts/new` 관리자 글 작성 페이지
- `POST /admin/posts` 관리자 글 저장
