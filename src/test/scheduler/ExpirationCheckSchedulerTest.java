package test.scheduler;

import main.scheduler.ExpirationCheckScheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ExpirationCheckSchedulerTest {

    @Mock
    private ScheduledExecutorService scheduler;

    private ExpirationCheckScheduler expirationCheckScheduler;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        expirationCheckScheduler = new ExpirationCheckScheduler();

        // Use reflection to set the private scheduler field
        Field schedulerField = ExpirationCheckScheduler.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(expirationCheckScheduler, scheduler);
    }

    @Test
    void testScheduleDailyExpirationCheck() {
        Runnable task = mock(Runnable.class);
        int hour = LocalDateTime.now().getHour();
        int minute = LocalDateTime.now().getMinute() + 1; // Schedule to run one minute from now

        expirationCheckScheduler.scheduleDailyExpirationCheck(task, hour, minute);

        ArgumentCaptor<Long> delayCaptor = ArgumentCaptor.forClass(Long.class);
        verify(scheduler).scheduleAtFixedRate(eq(task), delayCaptor.capture(), eq(TimeUnit.DAYS.toMillis(1)), eq(TimeUnit.MILLISECONDS));
        long capturedInitialDelay = delayCaptor.getValue();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = now.withHour(hour).withMinute(minute).withSecond(0);
        if (now.compareTo(nextRun) > 0) {
            nextRun = nextRun.plusDays(1);
        }
        long expectedInitialDelay = Duration.between(now, nextRun).toMillis();

        assertEquals(expectedInitialDelay, capturedInitialDelay);
    }

    @Test
    void testStop() {
        expirationCheckScheduler.shutdown();
        verify(scheduler).shutdown();
    }

    @Test
    void testScheduleDailyExpirationCheck_ScheduleNextDay() {
        Runnable task = mock(Runnable.class);
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        int minute = now.getMinute() - 1; // Schedule to run one minute before now, which means next day

        expirationCheckScheduler.scheduleDailyExpirationCheck(task, hour, minute);

        LocalDateTime nextRun = now.withHour(hour).withMinute(minute).withSecond(0);
        if (now.compareTo(nextRun) > 0) {
            nextRun = nextRun.plusDays(1);
        }

        long initialDelay = Duration.between(now, nextRun).toMillis();

        ArgumentCaptor<Long> delayCaptor = ArgumentCaptor.forClass(Long.class);
        verify(scheduler).scheduleAtFixedRate(any(Runnable.class), delayCaptor.capture(), eq(TimeUnit.DAYS.toMillis(1)), eq(TimeUnit.MILLISECONDS));
        long capturedInitialDelay = delayCaptor.getValue();

        assertEquals(initialDelay, capturedInitialDelay);
    }
}
