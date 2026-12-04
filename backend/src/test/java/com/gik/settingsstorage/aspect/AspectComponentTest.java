package com.gik.settingsstorage.aspect;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AspectComponentTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    private AspectComponent aspect;
    private Logger logger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        aspect = new AspectComponent();
        logger = (Logger) LoggerFactory.getLogger(AspectComponent.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
    }

    private boolean logged(String fragment) {
        return appender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains(fragment));
    }

    @Test
    void returnsProceedResultAndLogsExecutionTime() throws Throwable {
        when(joinPoint.proceed()).thenReturn("result");

        Object result = aspect.logExecutionTime(joinPoint);

        assertEquals("result", result);
        assertTrue(logged("выполнился за"));
        assertTrue(logged("ms"));
    }

    @Test
    void propagatesExceptionAndDoesNotLogExecutionTime() throws Throwable {
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> aspect.logExecutionTime(joinPoint)
        );

        assertEquals("boom", exception.getMessage());
        assertFalse(logged("выполнился за"));
    }

    @Test
    void logsResultTypeAfterReturning() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("saveUser");

        aspect.logAfterReturning(joinPoint, "value");

        assertTrue(logged("saveUser итог String"));
    }

    @Test
    void logsNullResultAfterReturning() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("deleteUser");

        aspect.logAfterReturning(joinPoint, null);

        assertTrue(logged("deleteUser итог null"));
    }
}
