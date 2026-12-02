package rw.cimis.notification.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.common.exception.ResourceNotFoundException;
import rw.cimis.common.util.PageRequestUtils;
import rw.cimis.notification.domain.ESeverity;
import rw.cimis.notification.domain.Notification;
import rw.cimis.notification.dto.NotificationDto;
import rw.cimis.notification.repository.NotificationRepository;

/** In-app alerts. Every read is the caller's own - the recipient comes from the token. */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ExternalNotifier externalNotifier;

    @Transactional
    public void notify(final UUID recipientUserId, final ESeverity severity, final String title,
            final String body, final String linkPath) {
        final Notification n = new Notification();
        n.setRecipientUserId(recipientUserId);
        n.setSeverity(severity);
        n.setTitle(title);
        n.setBody(body);
        n.setLinkPath(linkPath);
        notificationRepository.save(n);
        if (severity == ESeverity.URGENT) {
            externalNotifier.send(recipientUserId, severity, title, body);
        }
    }

    @Transactional(readOnly = true)
    public PageResponseDto<NotificationDto> list(final UUID userId, final int page, final int size) {
        return PageResponseDto.from(notificationRepository.findForRecipient(userId,
                PageRequestUtils.unsortedClamped(page, size)), NotificationService::toDto);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> recent(final UUID userId, final int limit) {
        return notificationRepository.findForRecipient(userId, PageRequest.of(0, limit))
                .map(NotificationService::toDto).getContent();
    }

    @Transactional(readOnly = true)
    public long unreadCount(final UUID userId) {
        return notificationRepository.countUnread(userId);
    }

    @Transactional
    public void markRead(final UUID userId, final UUID notificationId) {
        final Notification n = notificationRepository.findByIdAndRecipientUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        if (n.getReadAt() == null) {
            n.setReadAt(OffsetDateTime.now(ZoneOffset.UTC));
        }
    }

    private static NotificationDto toDto(final Notification n) {
        return new NotificationDto(n.getId(), n.getSeverity(), n.getTitle(), n.getBody(), n.getLinkPath(),
                n.getCreatedAt(), n.getReadAt() != null);
    }
}
