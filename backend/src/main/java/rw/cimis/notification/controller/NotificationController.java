package rw.cimis.notification.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rw.cimis.common.dto.PageResponseDto;
import rw.cimis.notification.dto.NotificationDto;
import rw.cimis.notification.service.NotificationService;
import rw.cimis.security.annotation.CurrentUser;
import rw.cimis.security.model.CurrentUserContext;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<PageResponseDto<NotificationDto>> list(@CurrentUser final CurrentUserContext caller,
            @RequestParam(defaultValue = "0") final int page, @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(notificationService.list(caller.userId(), page, size));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(@CurrentUser final CurrentUserContext caller) {
        return ResponseEntity.ok(Map.of("count", notificationService.unreadCount(caller.userId())));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@CurrentUser final CurrentUserContext caller, @PathVariable final UUID id) {
        notificationService.markRead(caller.userId(), id);
        return ResponseEntity.noContent().build();
    }
}
