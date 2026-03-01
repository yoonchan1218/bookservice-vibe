# Error Log

이 문서는 실행/검증 과정에서 발생한 에러를 누적 관리한다.

## 관리 규칙
- 각 에러는 `ID`, `발생 시각`, `증상`, `영향`, `원인`, `관련 파일/코드`, `해결 과정`, `검증`을 반드시 기록한다.
- 원인 분석 시 "추정"과 "확정"을 구분한다.
- 해결 후 재현 절차를 다시 실행해 결과를 남긴다.

---

## ERR-2026-03-01-001

### 1) 발생 시각
- 2026-03-01 (로컬 세션)

### 2) 증상
- 브라우저에서 `http://localhost:10000/` 접속 시 JSON 404 응답:
  - `status: 404`
  - `path: "/"`
- 사용자 체감: "요청한 페이지를 찾을 수 없습니다."

### 3) 영향
- 홈(`/`) 및 라우트 확인 불가
- 실제 BookLog 서버 상태 판단이 왜곡됨

### 4) 원인 분석
- 확정 원인:
  - BookLog 앱의 서버 포트가 `10000`으로 고정되어 있었고, 같은 포트를 다른 프로세스가 선점한 상태에서 실행이 시도됨.
  - `bootRun` 로그에서 명시적으로 확인:
    - `APPLICATION FAILED TO START`
    - `Port 10000 was already in use.`
- 검토했지만 이번 케이스의 직접 원인은 아님:
  - 메인 클래스 충돌(`BookserviceApplication` vs `BookBlogApplication`) 가능성을 점검했으나,
  - `build.gradle`에서 `springBoot.mainClass = 'com.example.bookblog.BookBlogApplication'`로 설정되어 `bootRun` 자체는 올바른 메인 클래스를 사용.

### 5) 관련 파일/코드
- 포트 설정 파일:
  - `src/main/resources/application.yml`
    - 변경 전: `server.port: 10000`
    - 변경 후: `server.port: 18080`
- 메인 클래스 설정 확인:
  - `build.gradle`
    - `springBoot { mainClass = 'com.example.bookblog.BookBlogApplication' }`

### 6) 해결 과정
1. `/` 404 재현 및 응답 본문 확인(JSON 404).
2. `bootRun` 표준 출력/에러 로그 수집:
   - `bootrun.rootcheck.out.log`
   - `bootrun.rootcheck.err.log`
3. 로그에서 포트 충돌(`Port 10000 was already in use`) 확정.
4. 충돌 회피를 위해 비권한 포트 후보 사용 여부 점검:
   - `18080`, `18081`, `19000`, `19001`, `20080` 확인
   - `18080` 사용 가능 확인
5. `application.yml`의 서버 포트를 `18080`으로 변경.

### 7) 검증
- 설정 검증:
  - `src/main/resources/application.yml`에서 `server.port: 18080` 적용 확인
- 컴파일 검증:
  - `./gradlew compileJava --no-daemon` 성공
- 접속 기준 URL 업데이트:
  - 홈: `http://localhost:18080/`
  - 통계: `http://localhost:18080/stats`

### 8) 재발 방지
- 에러 발생 시 현재 포트 점유 상태(`Get-NetTCPConnection`)를 먼저 점검한다.
- 포트 충돌이 반복되면 개발 환경 전용 포트 정책을 문서화한다.

