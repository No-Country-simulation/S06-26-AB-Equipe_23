package br.com.appbit.appbit.config;

import io.sentry.Hint;
import io.sentry.SentryEvent;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryException;
import io.sentry.protocol.SentryStackTrace;
import io.sentry.protocol.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SentryPrivacyCallbacksTest {

    private final SentryPrivacyCallbacks callbacks = new SentryPrivacyCallbacks();

    @Test
    void removesRequestAndUserDataWhileKeepingExceptionStackTrace() {
        SentryEvent event = new SentryEvent();
        User user = new User();
        user.setEmail("candidate@example.com");
        event.setUser(user);
        Request request = new Request();
        request.setUrl("https://appbit.example/candidates/123?email=candidate@example.com");
        request.setData("candidate@example.com");
        event.setRequest(request);
        event.setTransaction("/candidates/123");
        SentryException exception = new SentryException();
        exception.setType("IllegalArgumentException");
        exception.setValue("candidate@example.com");
        SentryStackTrace stackTrace = new SentryStackTrace();
        exception.setStacktrace(stackTrace);
        event.setExceptions(java.util.List.of(exception));

        SentryEvent sanitized = callbacks.execute(event, new Hint());

        assertNull(sanitized.getUser());
        assertNull(sanitized.getRequest());
        assertNull(sanitized.getTransaction());
        assertEquals("Error details redacted", sanitized.getExceptions().get(0).getValue());
        assertSame(stackTrace, sanitized.getExceptions().get(0).getStacktrace());
        assertNotNull(sanitized.getExceptions().get(0).getType());
    }

    @Test
    void dropsBreadcrumbs() {
        assertNull(callbacks.execute((io.sentry.Breadcrumb) null, new Hint()));
    }
}
