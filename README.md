<div align="center">

# `AI`rCoach (에어코치)

**공공데이터 기반 실시간 대기질 모니터링 및 AI 맞춤형 야외 활동 코칭 안드로이드 앱**

> *"단순한 미세먼지 수치 나열에서, 내 몸과 운동 목적에 맞춘 행동 가이드로"*

![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java%2011%20%7C%20XML-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Network](https://img.shields.io/badge/Network-Retrofit2%20%7C%20OkHttp3-0068B7?style=flat-square)
![Map](https://img.shields.io/badge/Map-osmdroid%20(OpenStreetMap)-53B332?style=flat-square&logo=openstreetmap&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot%20%7C%20Oracle%20XE-0B1635?style=flat-square&logo=springboot&logoColor=white)
![AI](https://img.shields.io/badge/AI-Gemini%202.5%20Flash-4285F4?style=flat-square&logo=googlegemini&logoColor=white)

</div>

---

## 목차

1. [프로젝트 개요 및 기획 배경](#1-프로젝트-개요-및-기획-배경)
2. [주요 구현 기능](#2-주요-구현-기능)
3. [UI/UX 디자인 시스템 및 화면 구성](#3-uiux-디자인-시스템-및-화면-구성)
4. [시스템 아키텍처 및 API 연동](#4-시스템-아키텍처-및-api-연동)
5. [기술 스택](#5-기술-스택)
6. [프로젝트 구조](#6-프로젝트-구조)
7. [실행 및 테스트 가이드](#7-실행-및-테스트-가이드)

---

## 1. 프로젝트 개요 및 기획 배경

기존 날씨·대기질 앱은 `PM10`, `PM2.5`, `오존(O3)` 수치를 나열하는 데 그쳐, **호흡기 민감군 여부나 운동 강도(러닝·산책·자전거·등산)** 에 따라 실제로 지금 야외 활동을 해도 되는지 판단하기 어렵습니다.

**AIrCoach(에어코치)** 는 한국환경공단 **에어코리아 실시간 공공데이터**와 **생성형 AI(Gemini)** 를 결합해 다음 문제를 해결합니다.

- **실시간 위치 기반 대기질 파악**: 현재 GPS 위치의 근접 측정소 데이터를 수집하고, 주변 관측소별 대기질 상태를 지도에 색상 필터로 직관적으로 시각화합니다.
- **개인 맞춤형 AI 야외 활동 진단**: 활동 유형, 호흡기 민감군 여부, 고강도(60분) 운동 조건을 반영해 `추천 · 주의 · 비추천` 판정과 구체적인 행동 가이드를 제공합니다.
- **생활권 즐겨찾기 및 체감 기록 축적**: 자주 찾는 지역의 대기질을 한눈에 비교하고, AI 진단 이력과 실제 야외 활동 체감 만족도(별점)를 계정별로 영구 관리합니다.

---

## 2. 주요 구현 기능

### 2.1 기획서 표지 모티브 스플래시(로딩) 화면
- 기획서 첫 슬라이드 디자인(`#0B1635` 딥 네이비 배경, 서울시 버스 모티브 4색 컬러 바, 중앙 `[AI]rCoach` 워드마크)을 그대로 구현한 풀스크린 로딩 오버레이를 제공합니다.
- Android 12+(API 31+) 시스템 스플래시 배경을 `#0B1635`로 통일해 앱 실행 직후 흰 화면 깜빡임 없이 자연스럽게 전환되며, 로딩 중 백그라운드에서 초기 데이터 동기화를 선행합니다.

### 2.2 실시간 대기질 대시보드 & 관측소별 색상 필터 지도
- **대형 CAI 히어로 카드 & 2×2 오염 지표 그리드**: 통합대기지수(CAI)와 `PM10`, `PM2.5`, `오존 O3`, `측정 시각`을 한눈에 확인할 수 있습니다.
- **4단계 다이내믹 테마 자동 전환**: 대기질 등급(`khaiGrade` 1~4)에 따라 배경색, 히어로 카드, 아이콘, 하단 탭 강조 색상이 실시간으로 전환됩니다. *(히어로 카드 길게 누르기로 4단계 오프라인 테마 미리보기 지원)*
- **현재 위치(GPS) 우선 조회 & 국내 좌표 방어**:
  - `LocationManager.getCurrentLocation()`(API 30+) 기반 실시간 단발 위치 조회를 우선 수행하고, WGS84 위도·경도를 순수 수학 공식(`TmCoordinateConverter`)으로 중부원점 TM 좌표로 변환해 에어코리아 근접 측정소를 조회합니다.
  - 대한민국 범위(`위도 33~39°, 경도 124~132°`) 밖의 해외/에뮬레이터 기본 좌표가 들어올 경우 오탐을 방지하고 기본 측정소(`종로구`)로 안전하게 폴백합니다.
- **관측소별 보로노이(Voronoi) 영역 분할 지도**:
  - 별도 API 키가 필요 없는 `osmdroid` + OpenStreetMap 한국어 지도 위에, 반평면 클리핑(`Sutherland-Hodgman`)으로 관측소별 관할 구역을 겹침 없이 분할해 등급별 반투명 색상 필터를 적용합니다.
  - 사용자 터치 이동·확대/축소를 잠근 고정형 카드(`LockedMapView`)로 대시보드 스크롤과 충돌 없이 가독성을 확보하고, 화면에 보이는 인접 관측소만 **1개씩 순차 로딩**합니다.
  - **내 위치 조회 시에만 `내 위치` 핀을 표시**하며, 즐겨찾기 등 다른 지역을 보고 있을 때는 핀을 표시하지 않습니다.

### 2.3 AI 맞춤형 야외 활동 진단 (입력 · 리포트)
- **활동 조건 설정**: `러닝`, `산책`, `자전거`, `등산` 2×2 활동 선택 + `호흡기 민감군` 토글 + `고강도 (60분)` 체크박스 조합으로 민감군 코드(`GENERAL`, `SENSITIVE`, `ATHLETE`)를 구성합니다.
- **AI 판정 리포트**: 백엔드 경유 생성형 AI 진단 결과(`RECOMMENDED` / `CAUTION` / `NOT_RECOMMENDED`)에 따라 상단 판정 배너 색상과 맞춤 행동 가이드를 렌더링하고, 원터치로 활동 이력 저장 및 체감 별점 화면으로 연계합니다.

### 2.4 이메일 로그인/로그아웃 · 닉네임 회원가입 · 알림/위치 설정 창
- 메인 좌측 상단 유저 버튼 클릭 시 **계정 및 설정 다이얼로그**가 열리며, 로그인 상태에서는 버튼 영역에 사용자 **닉네임**이 표시됩니다.
- **이메일 단일 입력 로그인 & 신규 닉네임 가입**:
  - 가입된 이메일은 백엔드 사용자 조회(`GET /api/users/{userId}`) 및 로컬 캐시로 즉시 로그인합니다.
  - 미등록 이메일은 **신규 회원가입 닉네임 입력 창**을 띄워 사용자 지정 닉네임(한글 자모 조합 지원, 1~50자 검증)으로 `POST /api/users` 회원가입 및 로그인을 완료합니다.
- **유저별 기본 위치 우선순위 영속화**:
  - 로그인한 유저가 즐겨찾기에서 측정소를 선택하면 유저별 마지막 선택 측정소로 저장되어 다음 실행·재로그인 시 메인 기본값으로 복원됩니다.
  - 신규/비로그인 상태이거나 `GPS 자동 갱신`을 켠 경우 현재 위치 근접 측정소를 메인 기본값으로 사용합니다.
- **알림 및 위치 설정 통합**: 기존 기록 화면에 있던 `악화 경고 알림`(`PUT /api/users/{userId}` 서버 동기화)과 `GPS 자동 갱신`(런타임 위치 권한 연동) 토글을 계정 설정 창으로 통합했습니다.

### 2.5 즐겨찾기 지역 관리 & 내 활동 기록
- **한글 측정소 추천 검색 & 유효성 검증**:
  - 에뮬레이터·물리 키보드에서 분리 입력되는 한글 자모(예: `ㅈㅗㅇㄹㅗㄱㅜ` → `종로구`)를 자동 조합(`HangulComposer`)합니다.
  - 에어코리아 공식 측정소 카탈로그(`AirKoreaStations`) 기반 이름·지역명·초성 검색을 지원하며, 영문·숫자·특수문자·미등록 지명 입력을 사전 차단합니다.
- **원클릭 전환 및 길게 눌러 삭제**: 즐겨찾기 카드를 누르면 메인 대시보드로 즉시 전환되며, 길게 눌러 삭제할 수 있습니다(목록 상단 안내 문구 표시).
- **체감 별점 피드백 & 이력 수정**: AI 진단 직후 1회 체감 만족도(`RatingBar`, 0.5점 단위)를 저장할 수 있으며, 누적된 이전 활동 기록 목록을 클릭해 상세 내용 확인 및 별점 수정(`PATCH`)이 가능합니다.

---

## 3. UI/UX 디자인 시스템 및 화면 구성

### 3.1 서울시 버스 모티브 4단계 다이내믹 컬러 시스템
사용자에게 친숙한 **서울시 버스 노선 색상**을 대기질 4단계 등급에 매핑하고, **Nike Run Club(NRC)** 스타일의 여백 중심 미니멀 타이포그래피로 정보 피로도를 낮췄습니다.

| `khaiGrade` | 등급 | 모티브 | 대표 컬러 (HEX) | 배경 컬러 (5% 틴트) | UI 적용 |
| :---: | :---: | :--- | :---: | :---: | :--- |
| **`1`** | 좋음 (Good) | 간선버스 (파랑) | `#0068B7` | `#F2F7FB` | 히어로 카드 · 배지 · 지도 필터 |
| **`2`** | 보통 (Moderate) | 지선버스 (초록) | `#53B332` | `#F4FAF2` | 히어로 카드 · 배지 · 지도 필터 |
| **`3`** | 나쁨 (Bad) | 순환/마을버스 (노랑) | `#F2B700` | `#FEFBF0` | 히어로 카드 · 배지 · 지도 필터 |
| **`4`** | 매우나쁨 (Critical) | 광역버스 (빨강) | `#E60012` | `#FDF2F3` | 히어로 카드 · 경고 수치 · 지도 필터 |
| **CTA / Brand** | 기본 액션 · 스플래시 | 심야버스 N (딥 네이비) | `#0B1635` | `#FFFFFF` | 스플래시 배경 · 주요 버튼 · 선택 카드 |

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/theme_1_good.png" width="190" alt="좋음 테마 (파랑)" /></td>
    <td align="center"><img src="docs/screenshots/theme_2_moderate.png" width="190" alt="보통 테마 (초록)" /></td>
    <td align="center"><img src="docs/screenshots/theme_3_bad.png" width="190" alt="나쁨 테마 (노랑)" /></td>
    <td align="center"><img src="docs/screenshots/theme_4_critical.png" width="190" alt="매우나쁨 테마 (빨강)" /></td>
  </tr>
  <tr>
    <td align="center"><b>1단계 · 좋음</b><br/><sub>간선버스 블루 (#0068B7)</sub></td>
    <td align="center"><b>2단계 · 보통</b><br/><sub>지선버스 그린 (#53B332)</sub></td>
    <td align="center"><b>3단계 · 나쁨</b><br/><sub>순환버스 옐로우 (#F2B700)</sub></td>
    <td align="center"><b>4단계 · 매우나쁨</b><br/><sub>광역버스 레드 (#E60012)</sub></td>
  </tr>
</table>

### 3.2 주요 화면 스크린샷

#### 스플래시 · 계정 및 알림/GPS 설정
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01_splash.png" width="230" alt="스플래시 로딩 화면" /></td>
    <td align="center"><img src="docs/screenshots/08_account_settings.png" width="230" alt="계정 및 설정 다이얼로그" /></td>
  </tr>
  <tr>
    <td align="center"><b>스플래시 로딩 화면</b><br/><sub>딥 네이비 배경 · 4색 컬러 바 · 초기 데이터 선행 동기화</sub></td>
    <td align="center"><b>계정 및 알림 · GPS 설정</b><br/><sub>이메일 로그인/로그아웃 · 악화 경고 알림 · GPS 자동 갱신</sub></td>
  </tr>
</table>

#### TAB 1 · 실시간 대기질 대시보드 & 관측소별 보로노이 지도
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/02_dashboard.png" width="280" alt="실시간 대기질 대시보드 상단" /></td>
    <td align="center"><img src="docs/screenshots/03_dashboard_map.png" width="280" alt="관측소별 보로노이 대기질 지도" /></td>
  </tr>
  <tr>
    <td align="center"><b>대기질 대시보드 (CAI · 2×2 지표)</b><br/><sub>닉네임 표시 · 통합대기지수 히어로 카드 · PM10/PM2.5/O3</sub></td>
    <td align="center"><b>관측소별 보로노이 색상 필터 지도</b><br/><sub>OpenStreetMap 기반 관할 구역 분할 · 등급별 반투명 필터</sub></td>
  </tr>
</table>

#### TAB 2 → TAB 3-B · AI 맞춤형 야외 활동 코칭 & 활동 기록
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/04_diagnosis_input.png" width="230" alt="AI 야외 활동 진단 입력" /></td>
    <td align="center"><img src="docs/screenshots/05_diagnosis_report.png" width="230" alt="AI 판정 리포트" /></td>
    <td align="center"><img src="docs/screenshots/07_activity_logs.png" width="230" alt="내 활동 기록 및 체감 별점" /></td>
  </tr>
  <tr>
    <td align="center"><b>AI 진단 조건 입력 (TAB 2-A)</b><br/><sub>활동 4종 선택 · 호흡기 민감군 · 고강도(60분)</sub></td>
    <td align="center"><b>AI 판정 리포트 (TAB 2-B)</b><br/><sub>추천/주의/비추천 배너 · Gemini 맞춤 행동 가이드</sub></td>
    <td align="center"><b>내 활동 기록 & 별점 (TAB 3-B)</b><br/><sub>체감 만족도(0.5점) 저장 · 누적 이력 조회/수정</sub></td>
  </tr>
</table>

#### TAB 3-A · 즐겨찾기 지역 비교 & 한글 측정소 검색
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/06_favorites.png" width="230" alt="즐겨찾기 지역 목록" /></td>
    <td align="center"><img src="docs/screenshots/09_favorite_search.png" width="230" alt="즐겨찾기 측정소 초성 검색" /></td>
  </tr>
  <tr>
    <td align="center"><b>즐겨찾기 지역 목록 (TAB 3-A)</b><br/><sub>멀티 측정소 등급 비교 · 원클릭 전환 · 길게 눌러 삭제</sub></td>
    <td align="center"><b>한글 측정소 추천 검색</b><br/><sub>분리 자모 조합 · 에어코리아 카탈로그 초성/지역 검색</sub></td>
  </tr>
</table>

### 3.3 화면 아키텍처 및 사용자 흐름

```mermaid
flowchart LR
    Splash["스플래시 로딩 화면\n(#0B1635 · AIrCoach)"] --> Tab1

    subgraph Main["하단 3-Tab 네비게이션 (MainActivity)"]
        direction TB
        Tab1["TAB 1 · 대기질\n실시간 대시보드 + 보로노이 지도"]
        Tab2A["TAB 2-A · AI 진단\n활동 · 민감군 · 강도 선택"]
        Tab2B["TAB 2-B · AI 리포트\n판정 배너 + 맞춤 행동 가이드"]
        Tab3A["TAB 3-A · 즐겨찾기\n멀티 지역 비교 · 추가 · 삭제"]
        Tab3B["TAB 3-B · 내 기록\n체감 별점 저장 · 이력 조회/수정"]
    end

    Account["계정 및 설정 다이얼로그\n이메일 로그인/로그아웃 · 알림/GPS"]
    SignUp["신규 회원가입 창\n닉네임 입력"]

    Tab1 <-->|"좌측 상단 유저 버튼"| Account
    Account -->|"미등록 이메일"| SignUp
    SignUp -->|"가입 완료"| Tab1
    Tab2A -->|"AI 진단 실행"| Tab2B
    Tab2B -->|"이력 및 만족도 기록"| Tab3B
    Tab3A -->|"지역 카드 선택"| Tab1
    Tab3A <-->|"세그먼트 서브탭"| Tab3B
```

---

## 4. 시스템 아키텍처 및 API 연동

### 4.1 3-Tier 프록시 아키텍처
안드로이드 앱은 에어코리아 공공데이터 API와 생성형 AI API를 직접 호출하지 않고 **Spring Boot 중계 서버**를 경유합니다. 이를 통해 APK 디컴파일로 인한 API 키 탈취를 원천 차단하고, 모바일에 필요한 경량 JSON 응답과 Oracle DB 영속화를 일원화합니다.

```mermaid
flowchart LR
    Android["Android App\n(Java · XML · Retrofit2 · osmdroid)"]
    Spring["Spring Boot Backend\n(REST API · Validation · Fallback)"]
    AirKorea["에어코리아 공공데이터 API\n(실시간 대기질 · 근접 측정소)"]
    Gemini["생성형 AI API\n(Gemini 2.5 Flash)"]
    Oracle["Oracle XE Database\n(회원 · 즐겨찾기 · 활동 로그)"]

    Android <-->|"JSON over HTTP\n(Retrofit2 / OkHttp3)"| Spring
    Spring <-->|"실시간 측정 · 근접 조회"| AirKorea
    Spring <-->|"맞춤 코칭 프롬프트"| Gemini
    Spring <-->|"Spring Data JPA / JDBC"| Oracle
```

### 4.2 연동 백엔드 REST API (총 13개 엔드포인트)

| 도메인 | Method | Endpoint | 용도 |
| :--- | :---: | :--- | :--- |
| **사용자** | `POST` | `/api/users` | 신규 회원 등록 (닉네임 입력 가입) |
| **사용자** | `GET` | `/api/users/{userId}` | 회원 프로필 조회 및 이메일 매칭 로그인 |
| **사용자** | `PUT` | `/api/users/{userId}` | 회원 프로필 및 악화 경고 알림 설정 수정 |
| **사용자** | `DELETE` | `/api/users/{userId}` | 회원 삭제 |
| **즐겨찾기** | `POST` | `/api/favorites` | 즐겨찾기 측정소 등록 |
| **즐겨찾기** | `GET` | `/api/favorites/{userId}` | 사용자별 즐겨찾기 목록 조회 |
| **즐겨찾기** | `DELETE` | `/api/favorites/{locationId}?userId={userId}` | 즐겨찾기 측정소 삭제 |
| **활동 로그** | `POST` | `/api/activity-logs` | AI 진단 결과 및 활동 이력 저장 |
| **활동 로그** | `GET` | `/api/activity-logs/{userId}` | 사용자별 활동 이력 목록 조회 |
| **활동 로그** | `PATCH` | `/api/activity-logs/{logId}/rating?userId={userId}` | 활동 체감 별점 등록/수정 |
| **대기질** | `GET` | `/api/air-quality/realtime?stationName={name}` | 측정소별 실시간 대기질 조회 |
| **대기질** | `GET` | `/api/air-quality/nearby?tmX={x}&tmY={y}` | TM 좌표 기반 근접 측정소 목록 조회 |
| **AI 코칭** | `POST` | `/api/coaching/diagnose` | 활동·민감군 기반 AI 야외 활동 진단 |

### 4.3 데이터베이스 ERD (Oracle XE)

```mermaid
erDiagram
    TB_USER ||--o{ FAVORITE_LOCATION : "has"
    TB_USER ||--o{ ACTIVITY_LOG : "records"

    TB_USER {
        NUMBER user_id PK
        VARCHAR2 email UK
        VARCHAR2 nickname
        VARCHAR2 sensitivity_group
        CHAR alert_enabled
        TIMESTAMP created_at
    }

    FAVORITE_LOCATION {
        NUMBER location_id PK
        NUMBER user_id FK
        VARCHAR2 place_name
        VARCHAR2 station_name
        TIMESTAMP created_at
    }

    ACTIVITY_LOG {
        NUMBER log_id PK
        NUMBER user_id FK
        VARCHAR2 activity_type
        VARCHAR2 air_quality_summary
        VARCHAR2 ai_recommendation
        CLOB ai_feedback
        NUMBER rating_score
        TIMESTAMP created_at
    }
```

---

## 5. 기술 스택

| 구분 | 기술 / 라이브러리 | 버전 · 비고 |
| :--- | :--- | :--- |
| **Android SDK** | Min SDK 24 (Android 7.0) · Compile / Target SDK 36 | Kotlin DSL (`AGP 9.1.1`) |
| **Language & UI** | Java 11 · XML Layouts · Material Components 3 | `appcompat 1.8.0`, `material 1.14.0`, `activity 1.13.0`, `constraintlayout 2.2.2` |
| **Networking** | Retrofit2 · Gson Converter · OkHttp3 Logging Interceptor | `retrofit 2.11.0`, `okhttp 4.12.0` (AI 응답 지연 대비 `readTimeout 35s`) |
| **Map & Location** | osmdroid (OpenStreetMap) · Android `LocationManager` | `osmdroid-android 6.1.20` · 자체 GRS80 TM 좌표 변환 및 보로노이 오버레이 |
| **Local Storage** | `SharedPreferences` (`UserSessionManager`) | 로그인 세션, 이메일-ID 캐시, 유저별 마지막 선택 측정소·알림·GPS 설정 |
| **Backend (연동)** | Spring Boot 4.2 · Spring Data JPA · Oracle XE · Gemini 2.5 Flash | 외부 API 키 은닉 프록시 및 규칙 기반 폴백 판정 |
| **Testing** | JUnit 4 | API 명세 계약 · 한글 자모/측정소 검색 · 세션/좌표/보로노이 단위 테스트 |

---

## 6. 프로젝트 구조

```text
app/src/
├── main/
│   ├── AndroidManifest.xml                   # INTERNET, ACCESS_NETWORK_STATE, FINE/COARSE_LOCATION
│   ├── java/com/example/aircoachapp/
│   │   ├── MainActivity.java                 # 3-Tab 대시보드·AI진단·기록 컨트롤러, 로그인/설정/지도 연동
│   │   ├── model/                            # Retrofit 요청/응답 DTO (AirQuality, Coaching, User, Favorite, ActivityLog, Error)
│   │   ├── network/
│   │   │   ├── AirCoachApiService.java       # 13개 REST API 엔드포인트 인터페이스
│   │   │   ├── RetrofitClient.java           # OkHttp 타임아웃·로깅 및 표준 ErrorResponse 파서
│   │   │   └── TmCoordinateConverter.java    # WGS84 → GRS80 중부원점 TM 변환 및 국내 좌표 범위 검증
│   │   └── ui/
│   │       ├── AirQualityTheme.java          # 서울시 버스 모티브 4단계 등급·판정 컬러 매핑
│   │       ├── AirKoreaStations.java         # 에어코리아 공식 측정소 카탈로그 · 초성/지역 검색 · 유효성 검증
│   │       ├── HangulComposer.java           # 분리 입력된 한글 자모 실시간 조합 유틸
│   │       ├── StationCoordinates.java       # 전국 주요 관측소 WGS84 좌표 · 보로노이 반평면 클리핑
│   │       ├── StationZoneMapOverlay.java    # 관측소 구역 색상 필터 & 조건부 내 위치 핀 커스텀 오버레이
│   │       ├── LockedMapView.java            # 사용자 터치 이동 잠금 고정형 MapView
│   │       ├── UserSessionManager.java       # 이메일 세션 · 유저별 기본 측정소 · 알림/GPS 영속화
│   │       └── UiModels.java                 # 대시보드/즐겨찾기/리포트 경량 UI 상태 모델
│   └── res/
│       ├── layout/                           # activity_main, view_splash_screen, 5개 탭/서브화면, 4개 다이얼로그·아이템
│       ├── drawable/                         # 카드, 필 토글, 배지, 스플래시, 버튼 리플 및 벡터 아이콘
│       ├── values/                           # colors.xml, strings.xml, themes.xml
│       └── values-v31/                       # Android 12+ 네이비 스플래시 테마 (흰 화면 깜빡임 제거)
└── test/java/com/example/aircoachapp/
    ├── ApiSpecContractTest.java              # 13개 API 경로·메서드·파라미터 및 DTO 파싱 계약 검증
    ├── HangulAndStationSearchTest.java       # 한글 자모 조합 · 초성 검색 · 비한글/미등록 차단 검증
    └── UserSessionTest.java                  # 이메일/닉네임 검증 · 국내 좌표 범위 · TM 변환 · 보로노이 분할 검증
```

---

## 7. 실행 및 테스트 가이드

### 7.1 서버 주소 설정
`app/src/main/java/com/example/aircoachapp/network/RetrofitClient.java`의 `BASE_URL`을 실행 환경에 맞게 확인합니다.

- **Android Emulator (로컬 PC Spring Boot 서버 연동)**: `http://10.0.2.2:8080/` *(기본값)*
- **실제 기기 테스트 (동일 Wi-Fi 내 PC IP 연동)**: `http://<PC_LOCAL_IP>:8080/`

### 7.2 빌드 및 단위 테스트 실행

```powershell
# 전체 단위 테스트 실행
.\gradlew.bat testDebugUnitTest

# 디버그 APK 빌드
.\gradlew.bat assembleDebug
```

### 7.3 에뮬레이터 위치 테스트 팁
1. 앱 최초 실행 시 스플래시 종료 후 위치 권한을 허용합니다.
2. 에뮬레이터 우측 툴바 **`...` (Extended Controls) → Location**에서 국내 좌표(예: 서울 시청 `37.5665, 126.9780`)를 지정하고 **Set Location**을 클릭합니다.
3. 메인 대시보드 우측 상단의 **새로고침** 버튼 또는 지도의 **내 위치** 버튼을 누르면 해당 위치의 근접 측정소, 주변 구역 색상 필터, `내 위치` 핀이 즉시 갱신됩니다.
