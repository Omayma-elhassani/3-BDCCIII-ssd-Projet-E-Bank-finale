package net.elhassani.notification;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
public class NotificationController {

    public record NotificationVue(Long id, String reference, String message, Instant dateCreation) { }

    private final NotificationRepository notifications;

    public NotificationController(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @GetMapping("/api/notifications")
    public List<NotificationVue> mesNotifications(@AuthenticationPrincipal Jwt jwt) {
        return notifications.findByClientIdOrderByDateCreationDesc(jwt.getSubject()).stream()
                .map(n -> new NotificationVue(n.getId(), n.getReference(), n.getMessage(), n.getDateCreation()))
                .toList();
    }
}
