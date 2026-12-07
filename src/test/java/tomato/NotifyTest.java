package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.notify.Mail;
import tomato.notify.Mailer;
import tomato.notify.NotifyService;
import tomato.tasks.TaskService;

@DisplayName("기한 지남 메일")
class NotifyTest {

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
        Mailer.clearOutbox();
    }

    @Test
    @DisplayName("기한이 지난 할 일마다 메일 1통")
    void oneMailPerOverdueTask() {
        TaskService.createTask("회의록 정리", "2026-12-01");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), LocalDateTime.of(2026, 12, 7, 9, 0));
        assertEquals(1, mails.size());
        assertEquals("[기한 지남] 회의록 정리", mails.get(0).subject());
    }

    // 버그 due-today-overdue — 오늘 마감은 「기한 지남」 메일 대상이 아니다

    @Test
    @DisplayName("오늘 마감인 할 일은 기한 지남 메일을 보내지 않는다")
    void noOverdueMailForTodayDue() {
        TaskService.createTask("주간 보고", "2026-12-07");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), LocalDateTime.of(2026, 12, 7, 9, 0));
        assertEquals(0, mails.size());
    }

    @Test
    @DisplayName("일일 알림은 오늘 마감인 할 일에 마감 알림만 보낸다")
    void dailyNotifySendsOnlyReminderForTodayDue() {
        TaskService.createTask("주간 보고", "2026-12-07");
        NotifyService.runDailyNotify(LocalDateTime.of(2026, 12, 7, 9, 0));
        assertEquals(List.of("[마감 알림] 주간 보고"), Mailer.sentMails().stream().map(Mail::subject).toList());
    }
}
