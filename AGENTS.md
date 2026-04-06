# TrendTutor — 클로드 코드 작업 지침서

## 프로젝트 기본 정보
- 앱 이름: 유행 일타강사
- 프로젝트명: TrendTutor
- 패키지명: com.trendtutor.app
- 플랫폼: Android (Java)
- 최소 SDK: API 26 (Android 8.0)
- 타겟 SDK: API 34

## 앱 개요
부모님이 요즘 유행하는 음식·신조어·밈을 배우고
같은 부모들끼리 후기를 나누는 커뮤니티 앱.
웹 프로토타입 파일: reference.html (프로젝트 루트에 위치)

---

## 기술 스택
- 언어: Java (Kotlin 사용 금지)
- 아키텍처: MVVM (ViewModel + LiveData)
- 데이터베이스: Room (SQLite) → 추후 Firebase 확장 예정
- 내비게이션: Navigation Component + BottomNavigationView (탭 4개)
- UI: Material Design 3
- JSON 파싱: Gson (트렌드 데이터: assets/trends.json)
- 세션 저장: SharedPreferences

## 디자인 시스템
- 메인 컬러: #7C3AED (보라)
- 포인트 컬러: #F59E0B (노랑)
- 배경색: #F5F0FF
- 텍스트: #1E1B4B
- 서브텍스트: #6B7280
- 폰트: Noto Sans KR
- 분위기: 귀엽고 친근한 부모님 감성

---

## 패키지 구조
```
com.trendtutor.app/
├── ui/
│   ├── home/           HomeFragment.java
│   ├── trend/          TrendFragment.java, TrendAdapter.java
│   ├── community/      CommunityFragment.java, PostAdapter.java
│   ├── profile/        ProfileFragment.java
│   └── auth/           LoginActivity.java, SignupActivity.java
├── model/
│   ├── User.java       (@Entity)
│   ├── Post.java       (@Entity)
│   ├── Comment.java    (@Entity)
│   └── Trend.java      (POJO, DB 없음)
├── db/
│   ├── AppDatabase.java
│   ├── UserDao.java
│   ├── PostDao.java
│   └── CommentDao.java
├── repository/
│   ├── UserRepository.java
│   ├── PostRepository.java
│   └── TrendRepository.java
└── viewmodel/
    ├── AuthViewModel.java
    ├── PostViewModel.java
    └── TrendViewModel.java
```

---

## 화면 구성 (4탭)
1. 홈 (HomeFragment): 인기 트렌드 가로 스크롤 + 최신 후기 미리보기 2개
2. 트렌드 사전 (TrendFragment): 검색 + 카테고리 탭 + 꿀팁 BottomSheet
3. 커뮤니티 (CommunityFragment): 게시물 피드 + FAB → 글쓰기 BottomSheet
4. 프로필 (ProfileFragment): 통계 카드 + 설정 메뉴

인증 화면 (별도 Activity):
- LoginActivity → SignupActivity

---

## 코드 작성 규칙
1. 모든 코드는 컴퓨터공학 학생이 읽기 좋은 수준으로 주석 작성
2. 한 Activity/Fragment의 코드는 200줄 이하로 유지
3. DB 접근은 반드시 Repository를 통해서만 (ViewModel에서 직접 DAO 호출 금지)
4. LiveData는 Fragment에서 observe()로만 구독
5. UI 색상은 반드시 colors.xml의 변수 사용 (하드코딩 금지)
6. 레이아웃 파일 네이밍: fragment_*.xml / activity_*.xml / item_*.xml

---

## Room DB 스키마
- users: userId(PK), nickname, email, passwordHash, childAges, createdAt
- posts: postId(PK), userId(FK), body, tag, emoji, likeCount, createdAt
- comments: commentId(PK), postId(FK), userId(FK), text, createdAt
- likes: likeId(PK), postId(FK), userId(FK) — UNIQUE(postId, userId)

---

## 개발 진행 현황

### ✅ 완료
- [x] build.gradle 의존성 설정
- [x] Room Entity + DAO 생성
- [x] assets/trends.json 트렌드 데이터
- [x] MainActivity + BottomNav + NavGraph
- [x] HomeFragment
- [x] TrendFragment + TrendAdapter + TrendTipBottomSheet
- [x] CommunityFragment + PostAdapter + PostWriteBottomSheet + CommentBottomSheet
- [x] LoginActivity + SignupActivity
- [x] ProfileFragment

### ⏳ 미완료
- [ ] 우분투 서버 연동 (Spring Boot + MySQL) — 추후 진행

---

## 알려진 이슈 / 주의사항
- [수정완료 2026-04-02] 홈 화면 트렌드 카드 클릭 무반응
  - 원인: HomeFragment.setupTrendRecycler()의 클릭 리스너가 // TODO 빈 람다였음
  - 수정: TrendTipBottomSheet.newInstance(trend).show(getChildFragmentManager(), "trend_tip") 호출로 교체

- [수정완료 2026-04-02] 홈·커뮤니티 화면 샘플 게시글 미표시
  - 원인: SEED_CALLBACK.onCreate()는 DB 최초 생성 시에만 1회 실행됨.
          이미 version 2 DB가 기기에 존재하면 onCreate가 재실행되지 않아 시드 데이터 미삽입.
  - 수정: AppDatabase version 2 → 3 으로 변경.
          fallbackToDestructiveMigration()이 기존 DB를 삭제·재생성하므로 onCreate가 다시 실행돼 샘플 4건 삽입.
          (주의: DB 재생성으로 기존 가입 계정도 초기화됨 — 개발 중이므로 허용)

- [수정완료 2026-04-02] LoginActivity SharedPreferences 상수 접근 제한자 누락
  - 원인: PREFS_NAME / KEY_USER_ID / KEY_NICKNAME / KEY_INITIAL / KEY_CHILD_AGES 가
          package-private(static final)으로 선언되어 다른 패키지(MainActivity, ProfileFragment)에서
          "is not public in LoginActivity; cannot be accessed from outside package" 컴파일 에러 발생 (8건)
  - 수정: LoginActivity.java 상수 5개 전부 public static final 로 변경

---

## 변경 이력
- 2026-04-01: 프로젝트 시작, AGENTS.md 초안 작성
- 2026-04-01: TrendFragment + TrendAdapter + TrendTipBottomSheet 완성
              카테고리 뱃지 색상 분기, 꿀팁 배경색 #EDE9FE, CardView 18dp
- 2026-04-01: CommunityFragment 전체 구현 완료
              PostAdapter / PostWriteBottomSheet / CommentBottomSheet / CommentAdapter
              AppDatabase v2, 샘플 4건 시드, Post·Comment nickname 비정규화
- 2026-04-02: 인증 화면 전체 구현 완료
              SignupActivity 신규 작성 (유효성검사 + ChipGroup + SHA-256 저장)
              AndroidManifest: LoginActivity launcher 설정, SignupActivity·MainActivity 등록
              MainActivity: SharedPreferences userId 확인 → 미로그인 시 LoginActivity 리다이렉트
- 2026-04-02: 트렌드 이미지 표시 기능 추가 (이모지 → 로컬 이미지)
              Trend.java: imageRes 필드 추가 (drawable 파일명)
              trends.json: 전 항목 imageRes 추가 (trend_001~trend_021), ID 일관성 정비
              item_trend_card.xml: 상단 edge-to-edge ImageView 카드 구조로 재설계
              item_trend_list.xml / bottom_sheet_trend_tip.xml: emoji TextView → ImageView 교체
              TrendCardAdapter / TrendAdapter / TrendTipBottomSheet: getIdentifier()로 drawable 로드, 없으면 img_trend_placeholder
              이미지 추가 방법: res/drawable/trend_001.png ~ trend_021.png 로 저장
- 2026-04-02: ProfileFragment 구현 완료 — 앱 전 기능 완성
              AuthResult에 childAges 필드 추가 → SharedPrefs pref_child_ages 저장
              PostDao: getPostCountByUser / getLikeCountByUser LiveData 쿼리 추가
              PostRepository / PostViewModel: 통계 메서드 래퍼 추가
              colors.xml: profile_avatar_bg / profile_stat_bg / profile_header_subtext / setting_border 추가
              bg_profile_header / bg_profile_avatar / bg_stat_card 드로어블 신규 생성
              item_setting.xml 템플릿 생성
              fragment_profile.xml: 비로그인 유도 + 그라데이언트 헤더 + 통계 3카드 + 설정 4메뉴
              ProfileFragment: SharedPrefs 기반 상태 분기, LiveData 통계 observe, 로그아웃 AlertDialog

              ## 향후 서버 연동 계획 (우분투 리눅스)

### 서버 스택
- OS: Ubuntu Linux
- 서버 프레임워크: Spring Boot (Java)
- 데이터베이스: MySQL
- 통신: Retrofit2 REST API
- 인증: JWT 토큰
- 푸시 알림: Firebase FCM
- 배포: Nginx + Docker

### 연동 우선순위
1. 회원 로그인/회원가입 API
2. 게시물 CRUD API (커뮤니티 실시간 공유)
3. 트렌드 콘텐츠 자동 업데이트 API
4. 댓글/좋아요 알림 (FCM)
5. 트렌드 자동 크롤러 (Python cron)

### 전환 방법
- PostRepository: PostDao(Room) → Retrofit API 호출로 교체
- UserRepository: SharedPreferences → JWT 토큰 방식으로 교체
- TrendRepository: trends.json → 서버 API 호출로 교체
- ViewModel/Fragment는 수정 없음 (Repository 패턴 덕분)
```
---

### 서버 연동 계획

### 서버 스택
- OS: Ubuntu 22.04 LTS
- API: Spring Boot 3.x (Java 17)
- DB: MySQL 8.0
- 인증: JWT + Spring Security
- 프록시: Nginx + Let's Encrypt (HTTPS)
- 배포: Docker + Docker Compose

### 안드로이드 추가 라이브러리
- Retrofit2 2.9.0 (HTTP 통신)
- OkHttp 4.12.0 (로깅)
- Glide 4.16.0 (이미지 URL 로딩)

### 전환 전략
- PostRepository: Room DAO → Retrofit API 호출로 교체
- UserRepository: SharedPreferences → JWT 토큰으로 교체
- TrendRepository: trends.json → GET /api/trends 호출로 교체
- ViewModel / Fragment 수정 없음

### API Base URL
- 개발: http://localhost:8080
- 운영: https://도메인.com
```

---

## 진행 순서 추천
```
1단계  우분투 서버 세팅
       └─ Java + Spring Boot 설치
       └─ MySQL 설치
       └─ Nginx 설치

2단계  Spring Boot API 서버 개발
       └─ /api/auth/login
       └─ /api/auth/signup
       └─ /api/posts (GET/POST/DELETE)
       └─ /api/trends (GET)

3단계  안드로이드에 Retrofit2 추가
       └─ build.gradle에 의존성 추가
       └─ ApiService.java 인터페이스 작성
       └─ Repository만 API 호출로 교체

4단계  JWT 인증 연동
       └─ 로그인 → 토큰 발급
       └─ SharedPreferences에 토큰 저장
       └─ 모든 API 요청 헤더에 토큰 포함

       