package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Task;
import tomato.tasks.TaskService;
import tomato.tasks.TaskView;

// 버그 due-today-overdue — 목록 응답(TaskView)의 overdue · daysLeft
@DisplayName("목록 응답의 기한 지남")
class TaskViewTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("오늘 마감인 할 일은 목록에서 기한 지남이 아니다")
    void todayDueIsNotOverdue() {
        Task task = TaskService.createTask("주간 보고", "2026-12-07");
        TaskView view = TaskView.of(task, morning);
        assertEquals(0, view.daysLeft());
        assertFalse(view.overdue());
    }

    @Test
    @DisplayName("어제 마감인 할 일은 목록에서 기한 지남이다")
    void yesterdayDueIsOverdue() {
        Task task = TaskService.createTask("주간 보고", "2026-12-06");
        assertTrue(TaskView.of(task, morning).overdue());
    }

    @Test
    @DisplayName("내일 마감인 할 일은 목록에서 기한 지남이 아니다")
    void tomorrowDueIsNotOverdue() {
        Task task = TaskService.createTask("주간 보고", "2026-12-08");
        assertFalse(TaskView.of(task, morning).overdue());
    }
}
