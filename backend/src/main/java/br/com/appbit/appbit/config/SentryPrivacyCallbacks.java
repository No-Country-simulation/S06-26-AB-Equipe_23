package br.com.appbit.appbit.config;

import io.sentry.Breadcrumb;
import io.sentry.Hint;
import io.sentry.SentryEvent;
import io.sentry.SentryOptions;
import org.springframework.stereotype.Component;

@Component
public class SentryPrivacyCallbacks implements SentryOptions.BeforeSendCallback,
        SentryOptions.BeforeBreadcrumbCallback {

    @Override
    public SentryEvent execute(SentryEvent event, Hint hint) {
        event.setUser(null);
        event.setRequest(null);
        event.setMessage(null);
        event.setTransaction(null);
        if (event.getExceptions() != null) {
            event.getExceptions().forEach(exception -> exception.setValue("Error details redacted"));
        }
        return event;
    }

    @Override
    public Breadcrumb execute(Breadcrumb breadcrumb, Hint hint) {
        return null;
    }
}
