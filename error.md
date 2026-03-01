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

---

## ERR-2026-03-01-002

### 1) 발생 시각
- 2026-03-01 (로컬 세션, 1차 포트 변경 이후 재발)

### 2) 증상
- `http://localhost:18080/`, `http://localhost:18080/stats` 접속 시 404 응답이 반복됨.
- 사용자는 동일 증상으로 다시 "요청한 페이지를 찾을 수 없음"을 확인.

### 3) 영향
- 앱이 정상 기동했는지와 무관하게 브라우저에서 404가 보여 원인 판단이 지연됨.
- 실제 서비스 장애 원인(포트 충돌)과 진단 실행 환경 이슈(Gradle 사용자 홈 권한)가 혼재됨.

### 4) 원인 분석
- 확정 원인 A (서비스 기동 실패):
  - `server.port=18080`이 외부 프로세스와 충돌하여 Spring Boot가 시작 직후 종료.
  - 근거 로그(`bootrun.recheck.withhome.out.log`):
    - `Tomcat initialized with port 18080 (http)`
    - `APPLICATION FAILED TO START`
    - `Web server failed to start. Port 18080 was already in use.`
- 확정 원인 B (진단 과정의 실행 환경 충돌):
  - `GRADLE_USER_HOME` 미지정 상태에서 `./gradlew bootRun` 실행 시 기본 경로(`C:\Users\CodexSandboxOffline\.gradle`)에 lock 파일 생성 실패.
  - 근거 로그(`bootrun.recheck.err.log`):
    - `Could not create parent directory for lock file ... gradle-9.0.0-bin.zip.lck`
- 참고(직접 원인 아님):
  - `BookserviceApplication -> BookBlogApplication` 위임 코드는 404 직접 원인이 아님.
  - 실제 실패 조건은 포트 충돌 + 실행 환경 권한 문제였음.

### 5) 관련 파일/코드
- 포트 충돌 지점:
  - `src/main/resources/application.yml`
    - 변경 전: `server.port: 18080`
    - 변경 후: `server.port: 28080`
- 실행 경로/설정:
  - `./gradlew.bat bootRun --no-daemon`
  - `GRADLE_USER_HOME` 미지정 시 기본 사용자 홈 경로 lock 파일 생성 실패
- 메인 엔트리 확인 파일:
  - `src/main/java/com/example/bookblog/BookBlogApplication.java`
  - `src/main/java/com/example/bookservice/BookserviceApplication.java`
  - `build.gradle` (`springBoot.mainClass = 'com.example.bookblog.BookBlogApplication'`)

### 6) 해결 과정
1. 404 재현 후 `bootRun` 로그를 표준 출력/에러로 분리 수집.
2. 1차 진단에서 Gradle lock 파일 권한 에러 확인.
3. `GRADLE_USER_HOME`를 프로젝트 로컬(`C:/Users/pigch/Desktop/bookservice/.gradle-user-home`)로 고정해 재실행.
4. 재실행 로그에서 `Port 18080 was already in use`를 확정.
5. 후보 포트(`28080`, `28180`, `29080`, `30080`, `38080`, `48080`, `58080`) 점검 후 `28080` 선택.
6. `bootRun --args=--server.port=28080` 스모크로 정상 응답(200) 검증.
7. `application.yml` 기본 포트를 `28080`으로 변경해 충돌 재발 가능성 축소.

### 7) 검증
- 스모크 결과(28080):
  - `GET /` -> `200`, 본문에 `BookLog` 포함
  - `GET /stats` -> `200`, 본문에 `id="statsPage"` 포함
- 기준 접속 URL 갱신:
  - 홈: `http://localhost:28080/`
  - 통계: `http://localhost:28080/stats`

### 8) 재발 방지
- 개발 실행 명령에 `GRADLE_USER_HOME` 로컬 경로를 명시하여 wrapper lock 권한 충돌을 방지한다.
- 기본 포트를 `28080`으로 유지하고, 재충돌 시 즉시 점유 PID를 확인 후 포트 정책 문서에 반영한다.

---

## ERR-2026-03-01-003

### 1) 발생 시각
- 2026-03-01 (인증/인코딩 기능 검증 중)

### 2) 증상
- 스모크 검증 스크립트에서 홈 API 변수명을 `$home`으로 사용했을 때 PowerShell 런타임 에러 발생:
  - `Cannot overwrite variable HOME because it is read-only or constant.`
- 같은 검증 구간에서 기본 포트(`28080`) 점유 상태로 `bootRun`이 실패:
  - `Web server failed to start. Port 28080 was already in use.`

### 3) 영향
- 검증 자동화 로그가 오염되어 실제 기능 성공 여부 판별이 지연됨.
- 인증 API/홈 인코딩 검증을 1회 재실행해야 했음.

### 4) 원인 분석
- 확정 원인 A (스크립트 변수 충돌):
  - PowerShell의 예약/상수 변수인 `HOME`과 동일한 이름(`$home`)을 검증 스크립트에서 사용.
- 확정 원인 B (검증 환경 포트 충돌):
  - 로컬에서 `28080`을 선점한 프로세스가 존재한 상태에서 동일 포트로 `bootRun` 수행.

### 5) 관련 파일/코드
- 검증 실행 명령 스크립트(세션 내 임시 PowerShell 명령)
- 포트 설정 파일:
  - `src/main/resources/application.yml`
  - `src/main/resources/application.yaml`

### 6) 해결 과정
1. 검증 스크립트 변수명을 `$homeData`로 변경해 예약 변수 충돌 제거.
2. 검증 시에는 임시 포트(`28180`)로 실행해 포트 점유 영향을 분리.
3. 홈 API/인증 API/복구 페이지를 재검증.
4. DB 직접 조회로 한글 데이터 정상 저장(UTF-8 HEX) 여부까지 재확인.

### 7) 검증
- `GET /api/home/overview` 첫 제목:
  - `클린 코드 리뷰` 일치 확인
- 인증 관련:
  - `GET /api/auth/check-username?username=admin` -> `available=false`
  - `GET /api/auth/check-email?email=admin@booklog.local` -> `available=false`
  - `GET /auth/find-id` -> `200`
  - `GET /auth/reset-password` -> `200`

### 8) 재발 방지
- PowerShell 검증 스크립트에서 예약 변수명(`HOME`, `PID` 등) 재사용 금지.
- 스모크 테스트는 고정 포트 외 검증용 대체 포트를 사용해 환경 의존성을 낮춘다.
