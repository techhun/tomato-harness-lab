# 문서 · 코드 대조 결과

> 2026-12-07 대조. 기준 컬럼은 비워 둔다 — 문서와 코드 중 어느 쪽을 맞출지는 팀이 정한다(CLAUDE.md: 조용히 한쪽에 맞추지 않는다).
> 규칙 위반은 `docs/conventions/structure.md` 가 「이 문서를 기준으로 코드를 고친다」고 정해 두었으므로, 조치 칸에 그 방향을 적었다.

## 대조 범위

| 구분 | 대상 |
|---|---|
| 문서 | `docs/design/아키텍처설계서.md`(DE-01) · `docs/design/기능정의서.md`(DE-02) · `README.md` 「설계」 절(의존 방향) · `docs/conventions/structure.md` |
| 현행 구조 | `docs/architecture/`(graph.sh 출력 `graph.txt` · overview · 모듈 명세서) |
| 코드 | `src/main/java/tomato/` · `web/src/App.tsx` |

현행 의존 (graph.sh 출력, server 제외):

```
comments → tasks
files → (없음)
notify → tasks
tasks → notify

순환 1: notify → tasks → notify
```

## 불일치

| 번호 | 유형 | 문서 근거 | 코드 근거(파일:줄) | 기준 | 조치 |
|---|---|---|---|---|---|
| M-01 | 문서에만 있음 | README.md:58 「comments → notify (댓글 알림)」 | 없음 — `comments` 의 tomato import 는 `src/main/java/tomato/comments/CommentService.java:5`(tasks) 하나뿐. graph.sh 출력에 `comments → notify` 줄 없음 | | 댓글 알림을 만들 계획이면 기능정의서에 기능을 올리고 구현, 아니면 README 에서 줄을 뺀다. 아키텍처 설계서(DE-01 3절)의 comments 의존도 `tasks` 뿐이다. |
| M-02 | 내용이 다름 | README.md:60 「notify 는 tasks 를 import 하지 않는다. 알림에 필요한 할 일 정보는 tasks 가 넘겨준다」 | `src/main/java/tomato/notify/NotifyController.java:12`, `:13`, `:14`, `src/main/java/tomato/notify/NotifyService.java:6`, `:7`, `:8` — `Due` · `Task` · `TaskService` import | | README 와 아키텍처 설계서가 서로 다르다 — DE-01 3절(`docs/design/아키텍처설계서.md:33`)은 notify 의존을 `tasks` 로 적었다. 어느 쪽이 목표인지 정한 뒤 README 또는 코드(notify 가 `TaskService.listTasks` · `Due` 를 직접 부르지 않게)를 고친다. |
| M-03 | 내용이 다름 | README.md:56 · :60 은 단방향(tasks → notify)만 허용 / `docs/design/아키텍처설계서.md:32` · `:33` 은 tasks ↔ notify 양방향을 목표 구조로 둠 | `src/main/java/tomato/tasks/TaskService.java:5`(→ notify) + M-02 의 6줄(→ tasks) = `순환 1: notify → tasks → notify` | | 순환을 목표 구조에서 허용할지 정한다. 끊는다면 `tasks → notify` 한 줄(`TaskService.java:40` 의 `notifyStatusChange` 직접 호출)을 콜백 등으로 바꾸는 것이 가장 작다(overview.md 「순환 의존」). |
| M-04 | 내용이 다름 | README.md:46 「모듈은 3개다」(tasks · notify · comments) | `src/main/java/tomato/files/`(`FilesController.java:20` · `:32`, `UploadService.java:29`) — graph.sh 출력 `files → (없음)` | | README 모듈 표에 `files` 를 더할지, files 를 모듈 밖(부가 기능)으로 볼지 정한다. |
| M-05 | 코드에만 있음 | `docs/design/아키텍처설계서.md:28`~`:36` 3절 모듈 표에 `files` 행이 없음(1절 :16 현행 구조에만 언급) | `src/main/java/tomato/files/FilesController.java:20` · `:32`, `src/main/java/tomato/files/UploadService.java:29` | | 3절 표에 files 행(역할 · 의존 없음 · 관련 요구사항)을 더하거나, 범위 밖이라고 적는다. |
| M-06 | 코드에만 있음 | `docs/design/기능정의서.md:22`~`:37` 기능 목록에 첨부파일 기능 없음(`docs/analysis/요구사항추적표.md:53` T-05, 미결 Q-22) | `src/main/java/tomato/files/FilesController.java:20`(POST) · `:32`(GET) `/api/tasks/{id}/files` | | Q-22 결정에 따라 기능 · 요구사항에 올리거나 코드를 범위 밖으로 표시한다. |
| M-07 | 코드에만 있음 | `docs/design/기능정의서.md:35` FN-012 는 `POST /api/notify/run` 만 다룸 — 미리 보기 기능 없음(T-05, 미결 Q-22) | `src/main/java/tomato/notify/NotifyController.java:21` `GET /api/notify/preview` | | M-06 과 함께 Q-22 에서 정한다. |
| M-08 | 내용이 다름 | `docs/design/기능정의서.md:35` FN-012 「보내는 날은 코드(마감 당일)와 주석(하루 전)이 달라 미결(Q-11)」 | `src/main/java/tomato/notify/NotifyService.java:12` 주석 「마감 하루 전에 보낸다」 vs `:28` `left < 1 && left >= 0` → 마감 당일(`left == 0`)만 | | Q-11 결정 후 코드 또는 주석을 고친다. 기능정의서는 이미 미결로 적어 두었다. |
| M-09 | 내용이 다름 | `docs/architecture/modules/notify.md` 맡는 일 「마감 알림(마감 하루 전 이내)」 | `src/main/java/tomato/notify/NotifyService.java:28` — 마감 당일만 대상 | | arch-map 이 만든 문서의 서술 오류(코드 주석을 따라 씀). 결과 문서는 직접 고치지 않으므로 `/arch-map` 을 다시 실행할 때 「마감 당일(Q-11 미결)」로 바로잡는다. |
| M-10 | 규칙 위반 | `docs/conventions/structure.md:7` 규칙 1 — 날짜 문자열 변환은 `tomato.tasks.Due` 한 곳에서만, `server` 포함 다른 패키지는 `Due.toDateString` 을 쓴다 | `src/main/java/tomato/server/Dates.java:13` — `String.format("%04d-%02d-%02d", …)` 로 직접 만듦. 호출: `src/main/java/tomato/server/Seed.java:14` · `:16` · `:17` · `:18` · `:19` | | 규칙 문서 기준으로 코드를 고친다 — `Dates.addDaysString` 을 `Due.toDateString(now.plusDays(n))` 로 바꾸거나 `Dates` 를 없앤다(이번 작업에서는 고치지 않음). |
| M-11 | 내용이 다름 | `docs/conventions/structure.md:8` 규칙 2 근거 「구조 그림이 import 줄로 의존을 센다」 | `.claude/skills/arch-map/scripts/graph.sh:2` — `server` 를 그래프에서 뺀다. 실제 `server` import: `src/main/java/tomato/server/Seed.java:4` · `:5`(→ tasks), `src/main/java/tomato/server/TomatoApplication.java:7`(→ notify) | | 규칙 위반은 아니다(와일드카드 · 전체 이름 호출 없음). 다만 구조 그림이 server 의존을 보여 주지 않으므로, M-10 같은 server 쪽 위반은 그림으로 잡히지 않는다. 그래프에 server 를 넣을지 정한다. |

규칙 대조 중 불일치 없음:

- `structure.md` 규칙 2 — `src/main/java` · `src/test/java` 에 `import tomato.<패키지>.*` 와일드카드와 전체 이름 직접 호출이 없다.
- `structure.md` 예외(web 은 마감일을 판정하지 않음) — `web/src/App.tsx:71` · `:73` 은 `daysLeft` · `overdue` 를 그대로 쓰고, `:88` `formatLeft` 는 「D-n」 글자만 만든다. 날짜 계산 코드 없음.
- 기능정의서 FN-001 · FN-003 · FN-004 · FN-013 · FN-014 의 처리 규칙은 코드와 같다(요구사항 추적표 「코드 위치」 참고).

## 미구현 — (신규) 2차 계획

설계 문서에 「(신규)」로 표시된 항목. 지금 코드에 없거나 일부만 있다.

| 번호 | 항목 | 문서 근거 | 설계가 정한 모듈 | 현재 코드 | 미결 |
|---|---|---|---|---|---|
| N-01 | 사원 목록(신규) 모듈 | `docs/design/아키텍처설계서.md:35` | 사원 목록(신규) — 패키지 위치 미정 | 없음 | Q-19 · Q-04 |
| N-02 | 데이터베이스 접근(신규) 모듈 — SQLite | `docs/design/아키텍처설계서.md:36` · `:42`, `docs/diagrams/아키텍처구조도.mmd:11` | 데이터베이스 접근(신규) | 없음 — 저장소는 static 메모리 목록(`TaskService.java:12`, `CommentService.java:9`) | Q-18 · Q-19 |
| N-03 | tasks — 담당자 지정 · 담당자 조건 목록 · DB 저장 | `docs/design/아키텍처설계서.md:32` | tasks, 사원 목록(신규), 데이터베이스 접근(신규) | 없음 — `Task` 에 담당자 항목 없음(`Task.java:8`) | Q-03 · Q-07 |
| N-04 | comments — 컨트롤러 · 삭제 표시 · DB 저장 | `docs/design/아키텍처설계서.md:34` | comments, 데이터베이스 접근(신규) | 서비스 메서드만 있음(`CommentService.java:15` · `:24`), 컨트롤러 · 삭제 없음 | Q-05 · Q-21 |
| N-05 | web — 담당자 선택 · 거르기 · 댓글 화면 | `docs/design/아키텍처설계서.md:30` | web/ | 없음 | — |
| N-06 | FN-005 담당자 지정(신규) | `docs/design/기능정의서.md:28` | tasks · 사원 목록(신규) · web | 없음 | Q-02 · Q-03 |
| N-07 | FN-006 담당자별 목록 거르기(신규) | `docs/design/기능정의서.md:29` | tasks · web | 없음 — 목록은 조건 없이 전체(`TasksController.java:21`) | — |
| N-08 | FN-007 사원 목록 조회(신규) | `docs/design/기능정의서.md:30` | 사원 목록(신규) | 없음 | Q-04 |
| N-09 | FN-008 사원 목록 등록(신규) | `docs/design/기능정의서.md:31` | 사원 목록(신규) | 없음 | Q-04 |
| N-10 | FN-009 댓글 작성(신규) | `docs/design/기능정의서.md:32` | comments · web | 메서드만(`CommentService.java:15`) — API · 화면 · 헤더 사용자 없음 | Q-05 · Q-13 · Q-15 · Q-01 |
| N-11 | FN-010 댓글 조회(신규) | `docs/design/기능정의서.md:33` | comments · web | 메서드만(`CommentService.java:24`) — API · 화면 없음 | Q-06 |
| N-12 | FN-011 댓글 삭제(신규) | `docs/design/기능정의서.md:34` | comments · web | 없음 | Q-21 |
