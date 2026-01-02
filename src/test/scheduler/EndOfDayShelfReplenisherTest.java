package test.scheduler;

import main.scheduler.EndOfDayShelfReplenisher;
import main.scheduler.ReplenishShelves;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

class EndOfDayShelfReplenisherTest {

    @Mock
    private ReplenishShelves replenishShelves;

    @Mock
    private ScheduledExecutorService scheduler;

    private EndOfDayShelfReplenisher endOfDayShelfReplenisher;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        endOfDayShelfReplenisher = new EndOfDayShelfReplenisher(replenishShelves);

        // Use reflection to set the private scheduler field
        Field schedulerField = EndOfDayShelfReplenisher.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        schedulerField.set(endOfDayShelfReplenisher, scheduler);
    }

    @Test
    void testScheduleEndOfDayReplenishment() {
        int hour = LocalDateTime.now().getHour();
        int minute = LocalDateTime.now().getMinute() + 1; // Schedule to run one minute from now

        endOfDayShelfReplenisher.scheduleEndOfDayReplenishment(hour, minute);

        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).scheduleAtFixedRate(captor.capture(), anyLong(), eq(TimeUnit.DAYS.toMillis(1)), eq(TimeUnit.MILLISECONDS));
        Runnable scheduledTask = captor.getValue();

        // Verify that the correct task is scheduled
        verify(replenishShelves, never()).endOfDayReplenishment(); 
        scheduledTask.run(); // Manually run the scheduled task
        verify(replenishShelves).endOfDayReplenishment();
    }

    @Test
    void testStop() {
        endOfDayShelfReplenisher.shutdown();
        verify(scheduler).shutdown();
    }

    @Test
    void testScheduleEndOfDayReplenishment_ScheduleNextDay() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        int minute = now.getMinute() - 1; // Schedule to run one minute before now, which means next day

        endOfDayShelfReplenisher.scheduleEndOfDayReplenishment(hour, minute);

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
