## 0) 문서 운영 조항

- 매 단계마다 `summary.md`를 정리하고 최신 진행 상태로 갱신한다.

## 0-1) 고정 설정(인코딩/DB/마크업)

- `application.yaml` / `application.yml` 공통 적용
  - `server.servlet.encoding`
    - `charset: UTF-8`
    - `force: true`
    - `enabled: true`
  - `spring.datasource.url`
    - `jdbc:mysql://localhost:3306/book_blog?useSSL=false&serverTimezone=Asia/Seoul&characterEncoding=UTF-8`
  - `spring.datasource.username`
    - `book_app`
- XML 선언 통일
  - 모든 XML 파일 상단: `<?xml version="1.0" encoding="UTF-8"?>`
- HTML 인코딩 메타 필수
  - 모든 HTML 파일에 `<meta charset="UTF-8">` 포함

# BookLog 개발 계획 요약 (독서 기록 + 백엔드 포트폴리오)

## 1) 프로젝트 목표

- 컨셉: `백엔드 개발 지망생의 독서/공부 기록을 모은 서재형 포트폴리오`
- 목적:
  - 개인 독서/학습 기록 관리
  - 채용 담당자에게 `꾸준함 + 설계/구현 역량`을 보여주는 실전형 프로젝트
- 기술 방향:
  - `Spring Boot + MyBatis + MySQL`
  - 계층 표준: `SQL -> VO -> DTO -> XML -> Mapper -> DAO -> Service -> Controller -> JS(service/layout/event)`

## 2) 현재 진행 상태

- 인증/권한
  - 로그인/회원가입 구현
  - `ADMIN / EDITOR` 권한 분기 적용
  - 인터셉터 기반 접근 제어
- 홈
  - 홈 API + 프론트 모듈(`service/layout/event`) 적용
  - 큐레이션형 홈 UI 반영
- posts
  - `VO/DTO/DAO/Converter/Mapper/XML/Service/Controller` 정렬 진행
  - `/api/posts`, `/api/posts/{slug}` 기반 렌더링 구조 반영
  - 상세 응답에 연관 글 + 댓글 데이터 포함 구조 정리
  - 글 타입 분류(`REVIEW/READING_NOTE/STUDY_NOTE/PROJECT_REVIEW`) 반영
  - 목록 타입 필터 + 타입 뱃지 반영
- comments
  - DAO/Converter 적용
  - Service 반환 DTO화
  - `/api/comments` 비동기 등록 API 추가
- 빌드
  - `./gradlew compileJava --no-daemon` 성공
  - `./gradlew classes --no-daemon` 성공

## 2-1) 이번 턴 반영(1단계 실제 구현)

- books 도메인 구조 정렬 완료
  - `VO/DTO/Converter/DAO/Mapper(XML)/Service/Controller` 적용
  - enum + type handler 적용
    - `BookCategory`, `BookReadingStatus`
    - `BookCategoryTypeHandler`, `BookReadingStatusTypeHandler`
- Library 페이지 신설
  - `/books` 템플릿 + `/api/books` API + 프론트 모듈
  - 검색/필터(카테고리/상태)/정렬(최근/별점/페이지 수)
  - 페이지네이션 + 필터 초기화 버튼
- Book Detail API 렌더링 전환
  - `/books/{id}` 템플릿 쉘 + `/api/books/{id}`
  - 독서 정보(상태/시작일/종료일/최근 기록일) 표시
  - Reading Mode 토글 추가
  - 연결된 리뷰 목록 렌더링
- 관리자 도서 등록 폼 확장
  - 카테고리/독서 상태/별점/독서 시작·종료일 입력 추가
- DB 스키마/시드 확장
  - `books`에 카테고리/독서상태/평점/독서일자/최근기록 컬럼 반영
  - 초기 데이터(`data.sql`)도 신규 컬럼 기준으로 갱신

## 2-2) 이번 턴 반영(2단계 실제 구현)

- 책 상세 서평/노트 고도화
  - `book_journals` 테이블 추가
  - 책별 저널 항목 저장/조회 구현:
    - 선택 이유
    - 핵심 포인트
    - 인상 깊은 부분
    - 실제 적용
    - 추천 대상
    - 아쉬운 점
  - API:
    - `GET /api/books/{id}` 응답에 `journal` 포함
    - `POST /api/books/{id}/journal` 저장 (ADMIN/EDITOR)
  - 프론트:
    - 책 상세에 저널 표시/편집 폼 반영
    - 편집 가능 권한(`canEditJournal`) 기반 제어
- posts/blog 정리
  - `posts.post_type` 스키마 반영
  - 관리자 리뷰 작성 폼에 `글 타입` 선택 추가
  - `/posts` 목록에서 타입 필터 + URL 동기화 + 타입 뱃지 표시
  - `/api/posts`에 `type` 필터 파라미터 반영
- 댓글 상호작용 안정화
  - 비동기 댓글 등록 API(`POST /api/comments`) 추가
  - 게시글 상세에서 JS 기반 댓글 등록 후 즉시 목록 재로딩
- 검증 결과
  - `./gradlew compileJava --no-daemon` 성공
  - `./gradlew classes --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /api/books` -> `200`
    - `GET /api/posts?type=REVIEW` -> `200`
    - `GET /api/books/1` -> `200` (`journal` 포함)
  - `POST /api/comments` -> `201`

## 2-3) 이번 턴 반영(3단계 1차 구현)

- 다중 필터 UX 고도화(연도 필터)
  - `/books`, `/posts`에 `year(YYYY)` 필터 추가
  - 백엔드 파이프라인 전체 반영:
    - Controller -> Service -> DAO -> Mapper(XML)
    - `books`: `published_date` 연도 필터
    - `posts`: `published_at` 연도 필터
  - API 페이지 DTO에 `year` 상태 반영(`BookPageDTO`, `PostPageDTO`)
- 필터 초기화 UX 일관화
  - `/posts` 목록에도 `필터 초기화` 버튼 + reset 동작 추가
  - `/books`와 동일한 방식으로 URL 동기화/초기화 동작 정렬
- 본문 포함 검색 확장
  - `books` 검색 대상에 `description` 추가
  - `posts` 검색 대상에 `content` 추가
- 검증 결과
  - `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /api/books?year=2024&page=1&size=5` -> `200`
    - `GET /api/posts?year=2024&page=1&size=5` -> `200`
    - 두 응답 모두 `year` 필드 포함 확인
    - `GET /books?year=2024` -> `200` (`data-year` 반영 확인)
    - `GET /posts?year=2024` -> `200` (`data-year` 반영 확인)

## 2-4) 이번 턴 반영(3단계 2차 구현: 태그 UX 고도화)

- 다중 태그 필터(AND 조건) 지원
  - `books/posts` 목록 API의 `tag` 파라미터를 쉼표 기반 다중 태그로 확장
  - 백엔드 파이프라인 반영:
    - Service(`normalizeTagFilters`) -> DAO -> Mapper(XML)
    - `HAVING count(distinct t.slug) = tagCount` 조건으로 선택 태그 모두 포함 시 매칭
- 태그 자동완성/추천 API 추가
  - 신규 엔드포인트: `GET /api/tags?keyword=&limit=`
  - `tags + post_tags + book_tags` 사용량 기반 정렬(usage_count desc)
  - 응답 필드: `name`, `slug`, `usageCount`
- 목록 화면 태그 UX 개선
  - `/books`, `/posts` 태그 입력:
    - 자동완성(datalist) 연결
    - 추천 태그 칩(클릭 시 입력 반영) 추가
    - 쉼표 기반 다중 태그 입력/중복 제거 정규화
  - 안내 문구 추가:
    - 다중 태그 입력 시 모두 포함된 결과 필터링 안내
- 검증 결과
  - `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /api/tags?limit=5` -> `200`
    - `GET /api/books?tag=spring-boot,clean-code&page=1&size=5` -> `200`
    - `GET /api/posts?tag=spring-boot,clean-code&page=1&size=5` -> `200`
    - 태그 API 응답에 `slug` 필드 포함 확인
    - books/posts 응답에 정규화된 다중 `tag` 필드 반영 확인

## 2-5) 이번 턴 반영(3단계 3차 구현: 검색 고도화)

- 검색 정렬 연계(relevance)
  - `books/posts` 목록에서 검색어(`keyword`)가 있을 때 기본 정렬을 `relevance`로 자동 전환
  - 사용자가 명시적으로 `popular/rating/pages`를 선택하면 해당 정렬 우선 유지
  - 목록 정렬 옵션에 `검색 정확도순(relevance)` 노출
- 가중치 기반 검색 점수 도입
  - `books` relevance 가중치:
    - title 120 / author 90 / publisher 50 / description 25
  - `posts` relevance 가중치:
    - title 120 / summary 70 / content 30 / bookTitle 50 / bookAuthor 35
  - 응답 DTO에 `relevanceScore` 필드 포함(목록 카드 메타에서 노출)
- 검색 하이라이트 UI 반영
  - `/books`, `/posts` 목록에서 키워드 매칭 텍스트를 `<mark>` 하이라이트 처리
  - 제목/요약/저자/출판사(또는 연결 도서 정보)에 동일 적용
- 검증 결과
  - `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /api/books?keyword=...` -> `200` + `sort=relevance` 자동 전환 확인
    - `GET /api/posts?keyword=...` -> `200` + `sort=relevance` 자동 전환 확인
    - `GET /api/posts?keyword=...&sort=popular` -> `200` + `sort=popular` 유지 확인
    - books/posts 검색 응답에 `relevanceScore` 필드 포함 확인

## 2-6) 이번 턴 반영(4단계 준비: 집계 스키마 + stats API 초안)

- 챌린지/스트릭/달력 최소 집계 스키마 추가
  - 신규 테이블:
    - `reading_challenges`
      - `(user_id, challenge_year)` 유니크
      - 연도별 목표 권수(`target_books`) 저장
    - `reading_sessions`
      - `(user_id, book_id, session_date)` 유니크
      - 일자별 독서 세션(페이지/분/메모) 저장
      - `idx_reading_sessions_user_date` 인덱스 추가
  - 시드 데이터(`data.sql`) 반영:
    - 2025/2026 챌린지 목표값
    - 샘플 독서 세션(캘린더/스트릭 계산용)
- stats 도메인 신규 구현
  - 계층 추가:
    - `VO/DTO/Converter/Mapper(XML)/DAO/Service/Controller`
  - 신규 API:
    - `GET /api/stats?year=2026`
      - `monthlyReadings` (1~12월 완독 수)
      - `categoryRatios` (카테고리별 완독 수/비율)
      - `totalCompletedBooks`
      - `challengeTargetBooks`, `challengeProgressRate`
      - `activeReadingDays`
      - `currentStreakDays`, `bestStreakDays`
    - `GET /api/stats/calendar?year=2026&month=3`
      - 날짜별 세션 집계(일자/세션 수/페이지/분)
- 집계 기준(초안)
  - 완독 집계 기준일: `COALESCE(read_end_date, DATE(last_read_at), published_date)`
  - category 비율: 연도 완독 총합 대비 비율(소수 1자리 반올림)
  - streak: `reading_sessions`의 distinct 날짜 기반으로 현재/최장 연속일 계산
- 검증 결과
  - `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /api/stats?year=2026` -> `200`
    - `GET /api/stats/calendar?year=2026&month=3` -> `200`
    - stats 응답에 `monthlyReadings/categoryRatios/challengeProgressRate/currentStreakDays` 포함 확인
    - calendar 응답에 `day` 필드 포함 확인

## 2-7) 이번 턴 반영(4단계 1차 구현: `/stats` 페이지 연결)

- stats 페이지 라우트/템플릿 추가
  - 신규 페이지 라우트: `GET /stats`
  - 템플릿: `templates/stats/index.html`
  - 연/월 상태를 `data-year`, `data-month`로 바인딩
- stats 전용 프론트 모듈 신설(`service/layout/event`)
  - `static/js/stats/service.js`
    - `GET /api/stats`
    - `GET /api/stats/calendar`
  - `static/js/stats/layout.js`
    - KPI 카드 렌더링(완독/목표/진행률/활동일/스트릭)
    - 월별 완독 막대 차트 렌더링
    - 카테고리 비율 바 차트 렌더링
    - 월간 캘린더 셀 렌더링(활동 강도 low/medium/high)
  - `static/js/stats/event.js`
    - 연/월 필터 submit
    - 이전달/다음달 네비게이션
    - 이번 달 빠른 이동 버튼
  - `static/js/stats/stats.js`
    - 상태/URL 동기화
    - overview + calendar 병렬 로드
- 스타일/내비게이션 반영
  - `static/css/stats.css` 추가
  - 공통 헤더에 `통계(/stats)` 메뉴 추가
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /stats?year=2026&month=3` -> `200`
    - 페이지에 `id="statsPage"`/`id="calendarGrid"` 존재 확인
    - `GET /api/stats?year=2026` -> `200` + `monthlyReadings/currentStreakDays` 필드 확인
    - `GET /api/stats/calendar?year=2026&month=3` -> `200` + `day` 필드 확인

## 2-8) 이번 턴 반영(4단계 2차 구현: 챌린지 UX 보강)

- 초과 달성 배지 추가
  - 챌린지 진행률이 100% 초과일 때 목표 카드에 배지 노출
  - 배지 문구: `목표 초과 달성 +N권`
- 연도 전환 흐름 개선
  - 상단 연도 네비게이션 추가:
    - 이전 연도 / 다음 연도 / 올해 버튼
  - 선택 연도 라벨을 즉시 반영하고 URL(`year`, `month`) 동기화 유지
- 빈 데이터 가이드 추가
  - 통계 데이터가 거의 없는 경우 안내 카드 노출:
    - 기록 누적 방법 안내
    - `/books`, `/posts` 바로가기 버튼 제공
  - 월간 달력도 데이터 0건일 때 안내 문구 출력
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /stats?year=2099&month=1` -> `200`
    - 페이지에 `id="yearFlowNav"` / `id="challengeAchievementBadge"` / `id="statsEmptyGuide"` 존재 확인
    - `GET /api/stats?year=2099` -> `200` + `totalCompletedBooks:0` 확인

## 2-9) 이번 턴 반영(4단계 3차 구현: 달력 셀 상세 인터랙션)

- 월간 달력 상세 패널 추가
  - 신규 UI:
    - `calendarDetailPanel`
    - `calendarDetailSessions/pages/minutes`
  - 달력 셀 선택 시 해당 일자의 세션/페이지/분 지표 표시
  - 기록이 없는 날짜 선택 시 0값 + 안내 문구 표시
- 셀 선택 상태(하이라이트) 추가
  - 선택 셀 `is-selected` 스타일 적용
  - 월/연도 변경 시 기본 선택일을 안전하게 재계산
    - 해당 월 첫 활동일 우선
    - 활동일 없으면 1일 기본 선택
- 프론트 이벤트 확장
  - `bindCalendarDaySelect` 추가
  - 달력 셀 클릭 시 API 재호출 없이 로컬 데이터로 상세 패널 즉시 갱신
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /stats?year=2026&month=3` -> `200`
    - 페이지에 `id="calendarDetailPanel"` / `id="calendarDetailSessions"` 존재 확인
    - `GET /api/stats?year=2026` -> `200`
    - `GET /api/stats/calendar?year=2026&month=3` -> `200` + `sessionCount` 필드 확인

## 2-10) 이번 턴 반영(4단계 4차 구현: 전년 대비 비교 지표)

- 월별/카테고리 차트 전년 대비 증감 표시
  - 현재 연도 통계와 전년도 통계를 동시 조회
    - `GET /api/stats?year={현재연도}`
    - `GET /api/stats?year={전년도}`
  - 월별 차트:
    - 각 월 완독 수 아래 `전년 +/-N` 배지 표시
  - 카테고리 차트:
    - 카테고리별 완독 수 옆 `전년 +/-N` 배지 표시
  - 비교 안내 문구(`monthlyCompareHint`, `categoryCompareHint`) 추가
- 프론트 렌더링 개선
  - delta 계산 유틸 추가(month/category map 기반)
  - 증감 상태별 스타일(`is-positive/is-negative/is-neutral`) 적용
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /stats?year=2026&month=3` -> `200`
    - 페이지에 `id="monthlyCompareHint"` / `id="categoryCompareHint"` 존재 확인
    - `GET /api/stats?year=2026` -> `200`
    - `GET /api/stats?year=2025` -> `200`
    - 응답에 `monthlyReadings`, `categoryRatios` 필드 포함 확인

## 2-11) 이번 턴 반영(4단계 5차 구현: skeleton 로딩 + 에러 복구 UX)

- skeleton 로딩 UX 추가
  - 통계 로딩 중 카드/차트/비교 힌트/상세 패널에 shimmer skeleton 적용
  - 월별/카테고리 차트는 로딩 전용 placeholder 항목 렌더링
  - 진행률 바도 skeleton 애니메이션 적용
- 에러 복구 UX 추가
  - 에러 패널(`statsErrorPanel`) + 재시도 버튼(`statsRetryButton`) 추가
  - `bindStatsRetry` 이벤트로 즉시 재시도 가능
  - 이미 성공한 데이터가 있을 때:
    - 오류 발생 시 마지막 성공 데이터를 유지하고 안내 메시지만 노출
  - 초기 로딩 실패 시:
    - 에러 패널 노출 + 빈 화면 정리
- 동시 요청/중복 요청 안정화
  - `isLoading` 플래그로 중복 로딩 요청 방지
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
  - `bootRun` 스모크:
    - `GET /stats?year=2026&month=3` -> `200`
    - 페이지에 `id="statsErrorPanel"` / `id="statsRetryButton"` 존재 확인
    - 비교 힌트(`id="monthlyCompareHint"`) 존재 확인

## 2-12) 이번 턴 반영(4단계 마무리: 접근성 + 모바일 가독성 보강)

- `/stats` 접근성 보강
  - 시맨틱/ARIA 정리:
    - `yearFlowNav`를 `nav`로 변경 + 라벨 부여
    - `statsState`(`role="status"`, `aria-live`) / `statsErrorPanel`(`role="alert"`) 반영
    - 진행률 바 `role="progressbar"` + `aria-valuenow/valuetext` 동적 갱신
    - 차트 대체 설명 텍스트(`monthlyChartA11y`, `categoryChartA11y`) 추가 및 렌더링 시 갱신
    - 메인 컨테이너 `aria-busy` 로딩 상태 연동
  - 입력/폼 접근성:
    - 연도/월 입력에 `label` 연결(`sr-only`)
  - 달력 키보드 탐색 강화:
    - 선택일 `aria-pressed`, roving `tabindex` 적용
    - 화살표/`Home`/`End` 키로 날짜 이동 지원
    - 상세 패널 `aria-live` 적용
- `/stats` 모바일 가독성 보강
  - 월별 차트/달력에 가로 스크롤 래퍼(`chart-scroll`, `calendar-scroll`) 적용
  - 모바일 브레이크포인트에서:
    - KPI 카드 1열 전환
    - 필터 폼 1열 전환 + 버튼 전체 폭
    - 연도 네비게이션 그리드 재배치
    - 카테고리 메타 행 줄바꿈/정렬 개선
    - 포커스 가시성(`:focus-visible`) 강화
- 검증 결과
  - `GRADLE_USER_HOME` 로컬 지정 후 `./gradlew compileJava --no-daemon` 성공
- 단계 종료 커밋
  - `feat(stats): improve stats accessibility and mobile readability`

## 2-13) 이번 턴 반영(리포지토리 운영: gitignore 보강)

- `.gitignore` 패턴 추가
  - `*.yaml`
  - `*.yml`
- 목적
  - 로컬 설정/실험성 YAML 파일이 커밋에 섞이지 않도록 기본 차단
- 다음 작업
  - `5단계` 선행 준비(Quotes/Vocabulary DTO/테이블 설계)로 진행
- 단계 종료 커밋
  - `chore(git): ignore yaml and yml files`

## 2-14) 이번 턴 반영(리포지토리 운영: 초기 코드베이스 커밋)

- 커밋 준비 정리
  - `.gitignore`에 `/.gradle-user-home/` 추가
  - 로컬 Gradle 캐시 디렉터리가 버전 관리에 포함되지 않도록 정리
- 커밋 범위
  - `src/`, `docs/`, `gradle wrapper`, `build.gradle`, `settings.gradle`, `README` 등
  - 현재까지 반영된 stats 접근성/모바일 개선 포함 전체 코드베이스
- 다음 작업
  - `5단계` 선행 준비: Quotes/Vocabulary 공통 DTO/테이블 초안 설계
  - `5단계` 선행 준비: 감정/무드 태그 분류 체계(ENUM/테이블) 초안 설계
- 단계 종료 커밋
  - `feat(project): bootstrap booklog baseline codebase`

## 2-15) 이번 턴 반영(운영 안정화: 포트 충돌 해소 + 에러 기록 체계 도입)

- 포트 충돌 해소
  - `application.yml` 서버 포트 변경:
    - `10000 -> 18080`
  - 목적:
    - 로컬에서 기존 10000 포트 점유 프로세스와 충돌 방지
  - `.gitignore` 예외 규칙 추가:
    - `!src/main/resources/application.yml`
    - `!src/main/resources/application.yaml`
    - (`*.yml`, `*.yaml` 무시 정책과 충돌하지 않도록 앱 핵심 설정은 추적 유지)
- 에러 기록 문서 신설
  - 신규 파일: `error.md`
  - 반영 내용:
    - 에러 관리 규칙(원인/영향/해결/검증 필수 기록)
    - `/` 404 이슈(실제 원인: 포트 충돌) 분석/해결 과정 상세 기록
    - 관련 파일/로그 근거 및 재발 방지 항목 포함
- 접속 URL 기준 변경
  - 홈: `http://localhost:18080/`
  - 통계: `http://localhost:18080/stats`
- 다음 작업
  - `5단계` 선행 준비: Quotes/Vocabulary 공통 DTO/테이블 초안 설계
  - `5단계` 선행 준비: 감정/무드 태그 분류 체계(ENUM/테이블) 초안 설계
- 단계 종료 커밋
  - `fix(config): move server port and add error log tracking`

## 2-16) 이번 턴 반영(UI 테마 통합: 그린 팔레트 전면 적용)

- 요청 팔레트 기반 전역 테마 적용
  - 핵심 색상:
    - `#7BA882`
    - `#5D8C64`
    - `#E8F5E9`
    - `#A8D5BA`
    - `#006e3f` (`hsl(154.36deg 100% 21.57%)`)
- 적용 범위
  - 공통 토큰: `static/css/common.css` (`:root` 컬러 변수 재정의)
  - 화면 스타일 전역 정렬:
    - `static/css/admin.css`
    - `static/css/auth.css`
    - `static/css/books.css`
    - `static/css/common.css`
    - `static/css/home.css`
    - `static/css/post.css`
    - `static/css/stats.css`
- 반영 방식
  - 기존 블루/퍼플/시안 계열 하드코딩을 팔레트 기반 그린 톤으로 치환
  - 위험/에러(레드) 컬러는 가시성/의미 보존을 위해 유지
  - 최종 CSS 색상 유니크 셋이 요청 팔레트 + 중립(그레이/화이트) 중심으로 정리됨
- 다음 작업
  - 사용성 검증: 모바일/데스크톱에서 대비(특히 버튼/배지/차트) 육안 QA
  - `5단계` 선행 준비: Quotes/Vocabulary DTO/테이블 초안 설계
- 단계 종료 커밋
  - `feat(ui): apply green palette across site styles`

## 2-17) 이번 턴 반영(운영 안정화: 404 재발 원인 확정 + 포트 재조정)

- 404 재발 원인 확정
  - `18080` 포트에서 앱 기동 실패 재현
  - `bootRun` 로그에서 확정:
    - `Web server failed to start. Port 18080 was already in use.`
- 실행 환경 이슈 추가 확인
  - `GRADLE_USER_HOME` 미지정 시 Gradle lock 파일 생성 권한 에러 발생
  - 대응: 실행 시 `GRADLE_USER_HOME=C:/Users/pigch/Desktop/bookservice/.gradle-user-home` 고정
- 포트 재조정
  - `application.yml` 서버 포트 변경:
    - `18080 -> 28080`
  - 후보 포트 점검 후 `28080` 확정
- 엔트리포인트 안전 정렬
  - `BookserviceApplication` 실행 시에도 실제 앱 엔트리(`BookBlogApplication`)로 위임되도록 유지
- 에러 문서 누적 관리
  - `error.md`에 재발 케이스 `ERR-2026-03-01-002` 추가
  - 원인(포트 충돌/권한), 관련 파일, 해결 절차, 검증 결과 기록
- 재검증 결과
  - `bootRun --args=--server.port=28080` 스모크:
    - `GET /` -> `200`
    - `GET /stats` -> `200`
  - 접속 기준 URL:
    - 홈: `http://localhost:28080/`
    - 통계: `http://localhost:28080/stats`
- 다음 작업
  - 상시 실행 스크립트/문서에서 `28080` 기준 URL 일괄 정리
  - `5단계` 선행 준비(Quotes/Vocabulary DTO/테이블 설계) 진행
- 단계 종료 커밋
  - `fix(config): resolve recurring 404 by moving server port to 28080`

## 2-18) 다음 계획(기능 확장 백로그: 독서 인사이트 강화 + 계정 복구)

- 인증/계정 복구
  - 회원가입 유효성 강화(아이디 형식/비밀번호 정책/이메일 형식)
  - 아이디 중복검사 + 이메일 중복검사(즉시 확인 UX)
  - 아이디 찾기(이메일 기반)
  - 비밀번호 찾기/재설정(아이디+이메일 확인 기반)

- 1) 한 문장 요약 영역
  - 책 상세 상단에 `핵심 문장 한 줄` 입력 필드 추가
  - 목록 카드에 한 줄 요약 짧게 노출
  - `핵심 메시지 TOP3`(불릿 3개 제한) 블록 추가
  - 추후 `핵심 메시지 모아보기` 페이지 확장

- 2) 교훈·통찰 전용 블록
  - `나에게 남은 교훈` 영역 추가 (Before/After 구조)
  - 책별 `교훈 한 문장` 저장
  - 추후 `Lesson Archive` 페이지로 집계/조회

- 3) 필사·요약 노트
  - 책 상세에 `필사 노트` 탭 추가
  - `인상 문장 요약 + 왜 와닿았는지 코멘트` 세트 기록
  - 챕터/파트별 `한 줄 요약` 구조 및 챕터 진행률 표시

- 4) 행동 계획(실행 연결)
  - 책별 `Action Items(최대 3개)` 입력
  - 실행 체크박스 완료 상태 저장
  - `배운 내용의 실제 실행` 지표 노출

- 5) 연결 관계·생각 확장
  - 연관 독서 노트(유사 관점/반대 관점/심화 전공서) 추가
  - 아이디어/프로젝트 메모 필드 추가
  - 추후 실제 프로젝트 링크 연결

- 6) 감정·상황 기반 기록
  - 읽은 시점/장소/상태 메모 필드 추가
  - 감정 태그(지루/재밌음/충격/위로 등) 저장
  - 챕터별 감정 한 줄 타임라인 표시

- 7) 메타 독서 기록
  - `다시 읽고 싶은 이유/시점` 저장
  - `1년 뒤의 나에게 한 줄` 저장
  - 해당 문장 모아보기 페이지로 감성 아카이브 확장

- 구현 우선순위(초안)
  - 1차: 인증(중복검사 + 아이디/비밀번호 찾기) + 책 상세 `한 줄 요약`
  - 2차: `핵심 메시지 TOP3` + `교훈 한 문장`
  - 3차: 액션 아이템/체크 + 감정/상황 메모
  - 4차: 챕터 요약/진행률 + Lesson/메시지 아카이브 페이지

- 단계 종료 커밋(예정)
  - `feat(plan): add next-phase roadmap for auth recovery and reading insight blocks`

## 2-19) 이번 턴 반영(인증 복구 기능 + 인코딩/마크업 표준화)

- 홈 한글 깨짐 수정
  - `spring.sql.init.encoding: UTF-8` 적용 상태에서 데이터 재시드
  - `books/posts` 한글 텍스트가 UTF-8로 정상 저장되도록 정리
  - 검증: 홈 API 첫 제목 `클린 코드 리뷰` 일치 확인

- 회원가입 유효성 + 중복검사 확장
  - 회원가입 필드에 `email` 추가
  - 서버 검증 강화:
    - 아이디 형식(영문/숫자/밑줄 4~20자)
    - 이메일 형식 검증
    - 비밀번호 길이/확인 검증
    - 아이디/이메일/닉네임 중복 검증
  - API 추가:
    - `GET /api/auth/check-username`
    - `GET /api/auth/check-email`
  - 프론트 추가:
    - 아이디/이메일 중복확인 버튼 + 결과 메시지

- 아이디/비밀번호 찾기 구현
  - 페이지/라우트 추가:
    - `GET/POST /auth/find-id` (이메일 기반 아이디 찾기)
    - `GET/POST /auth/reset-password` (아이디+이메일 확인 후 재설정)
  - 로그인 페이지에 `아이디 찾기 / 비밀번호 재설정` 링크 추가

- 설정 파일 정렬(`application.yaml`, `application.yml`)
  - `server.servlet.encoding` UTF-8 강제 설정 추가
  - datasource URL 정렬:
    - `jdbc:mysql://localhost:3306/book_blog?useSSL=false&serverTimezone=Asia/Seoul&characterEncoding=UTF-8`
  - datasource user:
    - `book_app`

- 마크업/매퍼 표준화
  - 모든 HTML 파일에 `<meta charset="UTF-8">` 보장
  - 모든 XML 파일 상단 선언 통일:
    - `<?xml version="1.0" encoding="UTF-8"?>`

- 다음 작업
  - 인증 기능 E2E(가입→중복검사→아이디찾기→비밀번호재설정) 시나리오 테스트 보강
  - 2-18 백로그 1차(`책 상세 한 줄 요약 + 핵심 메시지 TOP3`) 구현 착수

- 단계 종료 커밋
  - `feat(auth): add signup duplicate checks and account recovery with utf8 normalization`

## 3) 페이지 구성 목표

### 3-1. Home (`/`)
- 한 줄 소개
- 최근 서평 카드 3~6개
- 대표 콘텐츠 3개
- 카테고리 바로가기
- 오늘의 짧은 문구(랜덤)
- 이번 달 키워드 섹션(소형)

### 3-2. Library (`/books`)
- 책 카드 목록: 표지/제목/저자/별점/상태
- 검색: 제목/저자
- 필터: 카테고리, 상태, 연도
- 정렬: 최근, 별점, 페이지 수
- 다중 필터 + `필터 초기화`

### 3-3. Book Detail (`/books/{id}`)
- 기본 정보 + 독서 정보(시작일/종료일/상태/별점)
- 서평 템플릿:
  - 선택 이유
  - 핵심 포인트 3~5개
  - 인상 깊은 부분
  - 실제 적용
  - 추천 대상/아쉬운 점
- 태그:
  - 기술 태그, 주제 태그
- 관리자 전용: 수정/삭제 버튼
- Reading Mode 토글(아이보리 배경 + 가독성 강화)

### 3-4. Blog (`/posts`)
- 서평 외 글(독서노트/공부정리/프로젝트회고) 집약
- 타입 태그 기반 분류

### 3-5. Stats (`/stats`) - 단계적 확장
- 월/연 단위 독서량
- 카테고리 비율
- 목표 진행률
- 간단 그래프

### 3-6. About (`/about`)
- 전공/학습 상태/희망 직무
- 사이트 제작 이유
- 링크(GitHub/velog/Notion/LinkedIn)
- 프로젝트 설명 섹션(기술 스택/핵심 기능/설계 고민)

### 3-7. Quotes (`/quotes`) - 신규
- 책별 인용/밑줄 모음
- 인용만 별도 조회 가능

## 4) 핵심 기능 백로그

## A. 독서 기본 기능
- 책 CRUD
- 상태 관리: 읽는 중/완독/보류/읽고 싶은 책(TBR)
- 검색/필터/정렬
- 책 상세 + 서평 템플릿

## B. 노트 강화
- 인용/밑줄 수집(Quote)
- 감정/무드 태그(영감/위로/동기부여/불편함 등)
- 용어 노트(Vocabulary) 섹션
- 인용 전용 페이지(`/quotes`)

## C. 챌린지/게이미피케이션
- 연간 읽기 챌린지 + 진행률 바
- 미션형 읽기 과제(예: 분야/저자/분량 조건)
- 완료 배지/체크
- 스트릭(연속 독서일)
- 달력 뷰(간단 버전)

## D. 읽기 계획(TBR)
- TBR 목록 페이지
- 우선순위(높음/보통/낮음)
- 월간 플랜(이번 달 목표 도서)

## E. 포트폴리오 어필 기능
- 제목/저자 + 본문/키워드까지 확장 검색
- 다중 필터 UX 강화
- CSV 내보내기(내 독서 기록 다운로드)

## F. 장기 확장
- 올해의 베스트 5
- 비교/랭킹(완독 소요일, 페이지 수 등)
- 다시 읽고 싶은 책 북마크

## 5) 단계별 구현 로드맵

### 1단계 (최소 기능 고도화) [완료]
- Library 화면 완성(`/books`)
- 책 CRUD + 상세 정보 강화
- 관리자 로그인/권한 안정화

### 2단계 (서평/노트 체계화) [완료]
- 책 상세 서평 템플릿 고도화
- posts/blog 정리
- 댓글/상호작용 안정화

### 3단계 (태그/검색/필터) [완료]
- 태그 시스템
- 다중 필터 + 정렬 + 초기화
- 본문 포함 검색

### 4단계 (통계/챌린지) [진행중]
- 연간 챌린지 + 진행률 바
- 스트릭 + 달력 뷰(간단)
- stats 페이지 기본 차트

### 5단계 (저널 강화)
- Quotes 페이지
- Vocabulary 노트
- 감정/무드 태그 탐색

### 6단계 (포트폴리오 강화)
- About/This Site 고도화
- CSV 내보내기
- 베스트/랭킹/북마크 기능

## 6) 이번 요청 반영 체크리스트

- [x] 계획 문서에 아래 항목 포함
  - 연간 챌린지 + 진행률 바
  - 스트릭/달력 뷰(간단 버전)
  - 인용/용어 노트 섹션
  - CSV 내보내기
  - Quotes 페이지
  - 감정/무드 태그
  - TBR/우선순위/월간 플랜
  - 필터 UX 고도화
  - 장기 기능(베스트/랭킹/다시 읽기)

## 7) 다음 실행 우선순위 (즉시 구현 대상)

1. `5단계` 선행 준비: Quotes/Vocabulary 공통 DTO/테이블 초안 설계
2. `5단계` 선행 준비: 감정/무드 태그 분류 체계(ENUM/테이블) 초안 설계
3. `4단계` 마무리 QA: stats 키보드 탐색/스크린리더 동작 수동 점검 체크리스트 정리
