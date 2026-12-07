# 첨부파일 업로드 500 오류 — 원인 분석

> 분석만 했다. 코드와 테스트는 고치지 않았다. (2026-12-07, 브랜치 `work-4`)

## 원인 (한 줄)

커밋 `8240042` 가 업로드 폴더를 만드는 `Files.createDirectories` 를 지우고 기본 경로를 `data/uploads` → `storage/attachments` 로 바꿨는데, 그 폴더를 만드는 곳이 없어 `Files.write` 가 `NoSuchFileException` 을 던지고 `ErrorHandler` 가 500 으로 바꾼다.

## 근거

### 로그 (`logs/server.log`)

| 줄 | 내용 | 의미 |
|---|---|---|
| 3 | `00:35:02.118Z INFO  POST /api/tasks/2/files 201 4ms` | 커밋 `8240042`(01:05Z) **전에는** 업로드가 성공했다 |
| 11–12 | `02:12:03.421Z ERROR POST /api/tasks/3/files 처리 실패` / `java.nio.file.NoSuchFileException: storage/attachments/3-회의록.pdf` | 새 기본 경로 `storage/attachments` 에 쓰다 실패 |
| 18–19 | `at java.base/java.nio.file.Files.newOutputStream(…)` / `at java.base/java.nio.file.Files.write(Files.java:3505)` | 파일을 여는(newOutputStream) 단계에서 실패 = 상위 폴더가 없음 |
| 20 | `at tomato.files.UploadService.saveAttachment(UploadService.java:25)` | 현재 코드 25줄 = `Files.write(storedAt, data)` — 변경 후 코드의 줄 번호와 맞는다 |
| 68 · 127 · 187 | `POST /api/tasks/{3,5,7}/files 500` | 세 건 모두 응답 500 |
| 70–71 | `POST /api/tasks/5/files 처리 실패` / `NoSuchFileException: storage/attachments/5-화면설계.png` | 다른 할 일 · 다른 확장자도 같은 오류 |
| 130–131 | `POST /api/tasks/7/files 처리 실패` / `NoSuchFileException: storage/attachments/7-견적서.xlsx` | 〃 |

### 커밋

`8240042 refactor(files): 첨부파일 저장 경로를 환경 변수로 분리` (2026-12-06 10:05 +0900 = 01:05Z)

```diff
-    private static final Path UPLOAD_DIR = Path.of("data", "uploads");
-
-    static {
-        try {
-            Files.createDirectories(UPLOAD_DIR);
-        } catch (IOException e) {
-            throw new UncheckedIOException(e);
-        }
-    }
+    // 저장 경로는 환경 변수로 받는다. 폴더는 배포 스크립트가 만든다.
+    private static final Path UPLOAD_DIR = Path.of(System.getenv().getOrDefault("UPLOAD_DIR", "storage/attachments"));
```

- 주석은 「폴더는 배포 스크립트가 만든다」고 하지만, 저장소에서 `storage` 폴더를 만드는 코드 · 스크립트는 찾지 못했다(`grep -rn "storage"` 결과는 `.gitignore:4 storage/` 뿐).
- 로컬에도 `storage/` · `storage/attachments/` 폴더가 없다(`.gitignore` 대상이라 클론하면 생기지 않음).
- 시간 순서: 성공(00:35Z) → `8240042`(01:05Z) → 첫 실패(02:12Z). 실패한 요청 3건이 모두 이 커밋 뒤다.

## 원인 후보와 확인 결과 (1가지씩 확인)

| # | 후보 | 결과 | 근거 |
|---|---|---|---|
| 1 | `8240042` 가 폴더 생성을 지우고 경로를 바꿔, 없는 폴더에 쓰려 한다 | **채택** | 위 로그 11–20줄 · 커밋 diff · 시간 순서 · 폴더 없음 |
| 2 | 한글 파일 이름(인코딩) 때문에 경로가 깨진다 | 기각 | 오류가 `InvalidPathException` 이 아니라 `NoSuchFileException` 이고, 메시지의 경로(`3-회의록.pdf`)가 정상으로 찍혀 있다. `basename` 은 이름을 그대로 둔다(`UploadService.java:41-44`). 확장자 · 이름이 다른 3건이 모두 같은 이유로 실패 |
| 3 | 없는 할 일 번호로 올려서 실패한다 | 기각 | `saveAttachment` 는 할 일 존재를 확인하지 않는다. 실패 직후 `PATCH /api/tasks/3/status 200`(로그 69줄)으로 3번 할 일은 존재했다 |
| 4 | base64 본문이 잘못돼 디코딩에 실패한다 | 기각 | 디코딩은 23줄인데 스택은 25줄 `Files.write` 에서 터졌다 — 디코딩은 이미 성공 |
| 5 | 같은 시기의 다른 커밋(`e7688de` 제목 검증 · `60479af` 기한 지남 판정) | 기각 | 두 커밋은 `tasks/TasksController.java` · `tasks/Due.java` 만 바꿨고, 스택에는 `tomato.files` 와 `RequestLogFilter` 만 있다. `FilesController` 는 `TasksController` 를 거치지 않는다 |

## 함께 본 것 (원인은 아니지만 확인 필요)

- **`UPLOAD_DIR` 을 `.env` 에 넣어도 적용되지 않는다.** `EnvLoader` 는 `.env` 값을 시스템 속성에 넣는데(`docs/architecture.md` 환경 변수 절), `UploadService.java:14` 는 `System.getenv()` 만 읽는다. 그래서 `.env` 로 경로를 지정해 우회할 수 없다. (`.env` 파일은 이번 분석에서 읽기 권한이 막혀 실제 값은 확인하지 못했다.)
- **문서와 코드가 다르다.** `docs/architecture.md:13` · `docs/architecture/modules/files.md:7` · `docs/design/아키텍처설계서.md:17` 은 저장 위치를 `data/uploads/` 로 적고 있지만, 코드 기본값은 `storage/attachments` 다. 어느 쪽이 맞는지(경로를 되돌릴지, 문서를 고칠지) 먼저 정해야 한다.
- 로그 스택은 `UnixException` — 서버는 리눅스에서 돌았다. 로컬(Windows) 폴더 확인은 보조 근거다.
