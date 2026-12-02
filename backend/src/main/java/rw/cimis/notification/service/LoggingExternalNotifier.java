package rw.cimis.notification.service;

import java.util.UUID;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import rw.cimis.notification.domain.ESeverity;

/**
 * The only {@link ExternalNotifier} until a gateway is chosen: writes the message to the log.
 * Replace with an SMS/email implementation; nothing else changes.
 */
@Component
@Slf4j
public class LoggingExternalNotifier implements ExternalNotifier {

    @Override
    public void send(final UUID recipientUserId, final ESeverity severity, final String title, final String body) {
        log.info("[Notify] - EXTERNAL_STUB: to: {}, severity: {}, title: {}", recipientUserId, severity, title);
    }
}
