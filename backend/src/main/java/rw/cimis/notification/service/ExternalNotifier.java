package rw.cimis.notification.service;

import rw.cimis.notification.domain.ESeverity;

/**
 * SMS / email delivery, behind one seam so the gateway can be chosen later (proposal: "the
 * notification module can integrate with external SMS and email services").
 */
public interface ExternalNotifier {

    void send(java.util.UUID recipientUserId, ESeverity severity, String title, String body);
}
