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

## 실행 방법

1. `src/main/resources/application-local.properties.example` 파일을 복사해서 같은 폴더에 `application-local.properties` 를 만든다.
2. `application-local.properties` 에 내 PC의 Oracle DB 주소·계정·비밀번호를 입력한다.
   - 이 파일은 `.gitignore` 에 등록되어 있어 GitHub에 올라가지 않는다.
3. IntelliJ에서 Gradle JVM을 **21** 로 설정한다.
   - Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM
4. `WineApplication` 을 실행하고 http://localhost:8080 에 접속한다.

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
