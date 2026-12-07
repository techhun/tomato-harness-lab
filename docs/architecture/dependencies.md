# 외부 의존성 명세서

> `deps-audit.sh` 출력 근거로 만든 문서. 버전 · 라이선스 · 취약점 수는 출력 값 그대로다. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 서버 (build.gradle 직접 의존 3개)

| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |
|---|---|---|---|---|
| org.springframework.boot:spring-boot-starter-webmvc | (BOM 관리) | (설치 안 됨) | (알 수 없음) | implementation |
| org.springframework.boot:spring-boot-starter-webmvc-test | (BOM 관리) | (설치 안 됨) | (알 수 없음) | testImplementation |
| org.junit.platform:junit-platform-launcher | (BOM 관리) | (설치 안 됨) | (알 수 없음) | testRuntimeOnly |

취약점 (Gradle): 조회하지 않음 — Gradle 에는 npm audit 같은 기본 명령이 없다(OWASP dependency-check 같은 플러그인이 필요하다)

## 화면 · 도구 (package.json 직접 의존 6개)

| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |
|---|---|---|---|---|
| react | ^19.3.1 | 19.3.1 | MIT | dependencies |
| react-dom | ^19.3.1 | 19.3.1 | MIT | dependencies |
| @mermaid-js/mermaid-cli | ^11.17.1 | 11.17.1 | MIT | devDependencies |
| @vitejs/plugin-react | ^6.3.1 | 6.3.1 | MIT | devDependencies |
| exceljs | ^4.4.0 | 4.4.0 | MIT | devDependencies |
| vite | ^8.4.1 | 8.4.1 | MIT | devDependencies |

## 라이선스 집계

(알 수 없음) 3 · MIT 6

## 취약점

취약점 (npm audit — 화면 · 도구 패키지): 총 12 — critical 0 · high 0 · moderate 7 · low 5 · info 0

- @mermaid-js/layout-elk (low) <=0.2.3
- @mermaid-js/layout-tidy-tree (low) <=1.0.0
- @mermaid-js/mermaid-cli (low) 11.1.1 - 12.0.0
- archiver (moderate) 0.20.0 - 7.0.1
- archiver-utils (moderate) >=0.2.0
- exceljs (moderate) >=0.3.1
- glob (moderate) <=14.0.5
- katex (low) 0.11.0 - 0.18.1
- mermaid (low) 10.9.0-rc.1 - 12.1.0
- rimraf (moderate) 2.3.0 - 3.0.2 || 4.2.0 - 6.1.3
- uuid (moderate) <11.1.1
- zip-stream (moderate) 0.8.0 - 6.0.1

## 읽는 법

- 서버 쪽 「설치 안 됨 · 알 수 없음」은 버전이 Spring Boot BOM 으로 관리되고, 스크립트가 Gradle 캐시에서 설치본을 찾지 못했다는 뜻이다(취약점도 조회하지 않음). 서버 의존성의 실제 버전 · 라이선스 · 취약점은 이 문서로 판단할 수 없다.
- npm 취약점 12건은 직접 의존 중 `@mermaid-js/mermaid-cli` · `exceljs` 와 그 하위 패키지에서 나온다. 둘 다 `devDependencies`(문서 · 그림 도구)라 배포되는 화면 번들(`react` · `react-dom`)에는 들어가지 않는다.
