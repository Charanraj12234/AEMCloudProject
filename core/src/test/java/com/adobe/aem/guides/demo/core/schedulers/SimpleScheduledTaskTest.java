
package com.adobe.aem.guides.demo.core.schedulers;

import java.util.List;

import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import io.wcm.testing.mock.aem.junit5.AemContextExtension;
// import uk.org.lidalia.slf4jext.Level;
import uk.org.lidalia.slf4jtest.LoggingEvent;
import uk.org.lidalia.slf4jtest.TestLogger;
import uk.org.lidalia.slf4jtest.TestLoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(AemContextExtension.class)
class SimpleScheduledTaskTest {

    private final SimpleScheduledTask fixture = new SimpleScheduledTask();

    private final TestLogger logger =
            TestLoggerFactory.getTestLogger(fixture.getClass());

    @BeforeEach
    void setup() throws Exception {
        TestLoggerFactory.clear();

        Scheduler scheduler = mock(Scheduler.class);
        ScheduleOptions options = mock(ScheduleOptions.class);

        when(scheduler.EXPR("0/30 * * * * ?")).thenReturn(options);
        when(scheduler.schedule(fixture, options)).thenReturn(true);

        java.lang.reflect.Field field =
                SimpleScheduledTask.class.getDeclaredField("scheduler");

        field.setAccessible(true);
        field.set(fixture, scheduler);
    }

    @Test
    void run() throws Exception {
        SimpleScheduledTask.Config config =
                mock(SimpleScheduledTask.Config.class);

        when(config.myParameter()).thenReturn("parameter value");
        when(config.scheduler_expression()).thenReturn("0/30 * * * * ?");
        when(config.scheduler_concurrent()).thenReturn(false);

        fixture.activate(config);
        fixture.run();

        List<LoggingEvent> events = logger.getLoggingEvents();

        // Activation and registration log at INFO; run() also logs at INFO.
        assertEquals(3, events.size());

        verify(getScheduler()).unschedule("demo-simple-scheduled-task");
    }

    private Scheduler getScheduler() throws Exception {
        java.lang.reflect.Field field =
                SimpleScheduledTask.class.getDeclaredField("scheduler");

        field.setAccessible(true);
        return (Scheduler) field.get(fixture);
    }
}
