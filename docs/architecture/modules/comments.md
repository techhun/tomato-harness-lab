# comments 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 할 일에 댓글을 달고 할 일별로 조회한다. 저장소는 `static` 메모리 리스트다 — `comments/CommentService.java`, `comments/Comment.java`
- 컨트롤러가 없어 HTTP 로 노출되지 않는다(서비스 메서드만 있음).

## 의존

```
comments → tasks
```

## 의존받음

(없음 — graph.sh 출력에 `… → comments` 줄이 없다)

## 규칙

- 할 일 존재 확인은 `TaskService.getTask` 로 한다(`CommentService.java:5` import). tasks 쪽에서 comments 를 import 하지 않는다 — 그러면 새 순환이 생긴다.
- 없는 할 일이면 `IllegalArgumentException` 을 던진다. HTTP 로 노출할 때는 `ValidationError`(400)로 바꿀지 정해야 한다 — 지금대로면 `ErrorHandler` 가 500 으로 처리한다.
- 테스트는 `CommentService.resetComments()` 로 비운다.
