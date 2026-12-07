package tomato;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Due;

@DisplayName("기한 지남")
class DueTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @Test
    @DisplayName("마감일이 어제면 기한 지남")
    void yesterdayIsOverdue() {
        assertTrue(Due.isOverdue("2026-12-06", morning));
    }

    @Test
    @DisplayName("마감일이 내일이면 기한 지남이 아니다")
    void tomorrowIsNotOverdue() {
        assertFalse(Due.isOverdue("2026-12-08", morning));
    }

    // 버그 due-today-overdue — 경곗값: 어제(바로 전) · 오늘(같은 값) · 내일(바로 다음), 오늘 안의 시각 0시 · 9시 · 23:59

    @Test
    @DisplayName("마감일이 오늘이면 아침 9시에도 기한 지남이 아니다")
    void todayIsNotOverdueInMorning() {
        assertFalse(Due.isOverdue("2026-12-07", morning));
    }

    @Test
    @DisplayName("마감일이 오늘이면 0시 정각에는 기한 지남이 아니다")
    void todayIsNotOverdueAtMidnight() {
        assertFalse(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 7, 0, 0)));
    }

    @Test
    @DisplayName("마감일이 오늘이면 23시 59분에도 기한 지남이 아니다")
    void todayIsNotOverdueAtLastMinute() {
        assertFalse(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 7, 23, 59)));
    }

    @Test
    @DisplayName("마감일이 어제면 오늘 0시 정각부터 기한 지남")
    void yesterdayIsOverdueAtMidnight() {
        assertTrue(Due.isOverdue("2026-12-06", LocalDateTime.of(2026, 12, 7, 0, 0)));
    }
}
