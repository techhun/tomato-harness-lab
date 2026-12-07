# files 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 할 일 첨부파일을 base64 JSON 본문으로 받아 디코드한 뒤 `data/uploads/<taskId>-<파일이름>` 에 쓰고, 목록을 메모리에 둔다 — `files/UploadService.java`, `files/Attachment.java`
- `/api/tasks/{id}/files` 업로드(POST) · 목록(GET) API. tasks 와 같은 URL 접두사를 쓴다 — `files/FilesController.java`

## 의존

```
files → (없음)
```

## 의존받음

(없음 — graph.sh 출력에 `… → files` 줄이 없다)

## 규칙

- 다른 모듈을 import 하지 않는다. 그래서 할 일 `{id}` 가 실제로 있는지 확인하지 않는다 — 확인을 더하려면 `files → tasks` 방향으로만 import 한다.
- 파일 이름은 `basename` 으로 경로를 떼고 저장한다(경로 조작 방지). 이 처리를 빼지 않는다 — `UploadService.basename`.
- 입력 누락은 컨트롤러에서 400 `{ "error": … }` 로 답한다. 테스트는 `UploadService.resetAttachments()` 로 비운다.
