# 와인 소믈리에 시음노트 DB

2026-2 데이터베이스프로그래밍 1팀

## 팀 구성

| 이름 | 역할 | 담당 |
|------|------|------|
| 이형언 | 팀장 | DB 설계 · 트리거 · 저장 프로시저 |
| 이도연 | 팀원 | Repository (JDBC · JdbcTemplate · JPA) |
| 배준수 | 팀원 | Web (Spring MVC · Thymeleaf) · GitHub 관리 |

## 기술 스택

- Spring Boot 3.3.5
- Gradle
- Thymeleaf
- Oracle 18c XE
- JDBC 기본 + JdbcTemplate · JPA 옵션

## 주요 기능

| 메뉴 | 기능 | 사용한 DB 기능 |
|------|------|------|
| 와인 검색 | 와인명 · 종류 · 국가 · 주품종 · 가격 범위 · 빈티지 범위 복합 검색, 정렬 | JDBC 동적 SQL |
| 와인 검색 | 검색 결과 보고서 (국가 · 종류 · 주품종별 소계와 전체 합계) | JDBC 반복문 · 조건문 |
| 와인 상세 | 기본 정보, 주품종 · 보조품종, 시음 집계, 시음노트 목록 | TRG_시음노트_통계 |
| 시음노트 | 작성 · 수정 · 삭제, 내 시음노트 목록 | SP_시음노트_등록, TRG_시음노트_통계, TRG_시음노트_삭제처리 |
| 맞춤 추천 | 별점 4점 이상 노트로 취향 프로파일을 만들어 비슷한 와인 추천 | SP_회원_와인추천 |
| 맞춤 추천 | 추천받은 와인에 노트를 쓰면 추천에서 빠지고, 남은 추천이 1개 이하가 되면 자동으로 새로 추천 | TRG_추천_시음반영 → TRG_추천_남은수 → TRG_회원_추천갱신 (연쇄 트리거) |
| 통계 | 기간별 인기 품종 TOP N, 가격대별 만족도, 연령대 · 성별 선호 품종 | JDBC 반복문 |
| 관리자 | 와인 통계 재계산 | SP_와인통계_재계산 |
| 관리자 | 보조품종 여러 개 한 번에 등록 (하나라도 실패하면 전체 취소) | JDBC 트랜잭션, TRG_보조품종_중복방지 |
| 관리자 | 시음노트 삭제이력 조회 | TRG_시음노트_삭제처리 |

## 실행 방법

### 1. DB 준비

`wine` 계정으로 접속한 SQL Developer에서 `db` 폴더의 파일을 번호 순서대로 실행한다. (F5 스크립트 실행)

| 순서 | 파일 | 내용 |
|------|------|------|
| 1 | 00_테이블_생성.sql | 테이블 · 시퀀스 · 1학기 트리거 생성 |
| 2 | 01 ~ 03 | 저장 프로시저 3개 |
| 3 | 04 ~ 08 | 트리거 5개 |
| 4 | 10_실데이터_INSERT.sql | 실제 데이터 |
| 5 | 11_시음노트_누락42건_재생성.sql | 시음노트 보완 데이터 |
| 6 | 12_마무리.sql | 관리자 지정(user001), 와인 집계 재계산, 결과 확인 |

이미 테이블이 있으면 `00_테이블_생성.sql` 맨 아래 '전체 삭제' 주석 부분을 먼저 실행한다.

### 2. 프로젝트 실행

1. `src/main/resources/application-local.properties.example` 파일을 복사해서 같은 폴더에 `application-local.properties` 를 만든다.
2. `application-local.properties` 에 내 PC의 Oracle DB 주소 · 계정 · 비밀번호를 입력한다.
   - 이 파일은 `.gitignore` 에 등록되어 있어 GitHub에 올라가지 않는다.
3. IntelliJ에서 Gradle JVM을 **21** 로 설정한다.
   - Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM
4. `WineApplication` 을 실행하고 http://localhost:8080 에 접속한다.

### 3. 테스트 계정

- 일반 회원 : `user002` / `pw002`
- 관리자 : `user001` / `pw001`

## Repository 구현체 교체

기본은 JDBC이고, `config/SpringConfig.java` 에서 주석을 바꾸면 JdbcTemplate 또는 JPA로 교체할 수 있다.

```java
@Bean
public MemberRepository memberRepository() {
    return new JdbcMemberRepository(dataSource);
    //return new JdbcTemplateMemberRepository(dataSource);
    //return new JpaMemberRepository(em);
}
```

| Repository | JDBC (기본) | JdbcTemplate | JPA |
|------|:------:|:------:|:------:|
| Member | O | O | O |
| Wine | O | | O |
| TastingNote | O | | O |
| WineQuery (복합 검색) | O | O | |
| Aroma | O | O | |
| Recommend | O | O | |
| Stats | O | O | |
| Admin | O | O | |
| Procedure (프로시저 호출) | O | | |

## 프로젝트 구조

```
src/main/java/com/team1/wine
├── config       SpringConfig (Repository 구현체 선택)
├── controller   화면 요청 처리
├── service      비즈니스 로직
├── repository   Repository 인터페이스와 JDBC · JdbcTemplate · JPA 구현체
├── domain       JPA 엔티티 (Member, Wine, TastingNote)
├── dto          화면 · 조회용 객체
└── util         ResultSet NULL 처리, Oracle 오류 메시지 추출
```

## 브랜치 규칙

- `main` : 기본 브랜치 (직접 push 하지 않음)
- `feature/기능명` : 기능별 작업 브랜치
- 작업이 끝나면 `feature/기능명` 브랜치에서 `main` 으로 **Pull Request** 를 만들어 merge 한다.

```bash
git checkout main
git pull
git checkout -b feature/기능명
# 작업 후
git add .
git commit -m "작업 내용"
git push -u origin feature/기능명
# GitHub에서 Pull Request 생성 → 리뷰 후 merge
```