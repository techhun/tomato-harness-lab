---
문서명: ERD(엔티티 관계도)
문서ID: DE-06
단계: 설계
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-07
작성자: spec-writer
근거 문서: docs/analysis/요구사항정의서.md, docs/design/아키텍처설계서.md, docs/design/기능정의서.md, docs/request/착수회의록-1203.md, CLAUDE.md, docs/architecture.md, src/main/java/tomato/tasks/Task.java, src/main/java/tomato/comments/Comment.java, src/main/java/tomato/comments/CommentService.java
---

# ERD (엔티티 관계도)

![ERD](../diagrams/out/ERD.png)

원본: `docs/diagrams/ERD.mmd` — 그림은 `npm run diagrams` 로 만든다

## 엔티티

| 엔티티 | 설명 | 관련 요구사항 |
|---|---|---|
| TASKS | 할 일 하나로 `tasks/Task.java` 의 id · title · due · status 를 SQLite 에 옮기고 담당자 assignee_id(신규)를 더한다. due 는 'YYYY-MM-DD' 문자열(TEXT)로 둔다. | REQ-F-001, REQ-F-006, REQ-F-007, REQ-N-002, REQ-N-003, REQ-N-006 |
| EMPLOYEES(신규) | 담당자로 고를 사원(약 40명)으로 경영지원팀 엑셀로 채운다. id · name 밖의 열은 미정(Q-08), 사원 식별 키는 미정(Q-21)이다. | REQ-N-004, REQ-F-001, REQ-N-003 |
| COMMENTS | 할 일에 단 댓글로 `comments/Comment.java` 의 id · taskId · author · body 를 옮기고 삭제 표시 deleted(신규)를 더한다. | REQ-F-003, REQ-F-004, REQ-F-005, REQ-N-002, REQ-N-005 |

## 관계

| 관계 | 카디널리티 | 규칙 |
|---|---|---|
| EMPLOYEES(신규) – TASKS | 1 : 0..N | 할 일마다 담당자는 사원 1명이고 사원 1명은 여러 할 일을 맡는다. 담당자 미지정 허용 여부는 미정(Q-06)이다. |
| TASKS – COMMENTS | 1 : 0..N | 댓글은 있는 할 일에만 단다(`CommentService.addComment`). 삭제는 행을 지우지 않고 deleted 만 1 로 바꾼다. |
| COMMENTS.author – EMPLOYEES(신규) | 관계 없음 | author 는 요청 헤더의 이름 문자열이라 사원과 잇지 않는다. 사원 이름과 맞춰 볼지는 미정(Q-07)이다. |
