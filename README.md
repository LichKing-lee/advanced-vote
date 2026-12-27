# advanced-vote

모임 날짜를 정하는 투표 시스템입니다. 가능한 날짜(1순위)뿐만 아니라 조정할 수 있는 날짜(2순위)도 함께 투표합니다.

## Quick Start

### 준비물
- Java 25
- Node.js 22.22 이상
- Docker (실행 중이어야 합니다)

### 1. API 서버 실행
프로젝트 루트에서 실행합니다. MongoDB는 Docker로 자동 실행됩니다.

```bash
./gradlew :advanced-vote-api:bootRun
```

### 2. 화면 실행
새 터미널을 열고 프로젝트 루트에서 실행합니다.

```bash
cd advanced-vote-web
npm install
npm run dev
```

### 3. 접속
- 화면: http://localhost:5173
- API 문서: http://localhost:8080/swagger-ui.html

종료하려면 각 터미널에서 `Ctrl + C`를 누릅니다.
