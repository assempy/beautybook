package app.service;

import app.dto.NotificationDto;
import app.entity.Notification;
import app.entity.User;
import app.exception.NotFoundException;
import app.repository.NotificationRepository;
import app.util.Formats;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    public NotificationService(NotificationRepository notificationRepository, CurrentUserService currentUserService) {
        this.notificationRepository = notificationRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void notify(User user, String message, Long bookingId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message.length() > 300 ? message.substring(0, 300) : message);
        notification.setBookingId(bookingId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getMine() {
        User user = currentUserService.get();
        return notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return notificationRepository.countByUserIdAndReadFalse(currentUserService.get().getId());
    }

    @Transactional
    public void markAllRead() {
        User user = currentUserService.get();
        for (Notification notification : notificationRepository.findByUserIdAndReadFalse(user.getId())) {
            notification.setRead(true);
        }
    }

    @Transactional
    public void markRead(Long id) {
        User user = currentUserService.get();
        Notification notification = notificationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new NotFoundException("Notification not found"));
        notification.setRead(true);
    }

    private NotificationDto toDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setBookingId(notification.getBookingId());
        dto.setRead(notification.isRead());
        dto.setCreatedAt(Formats.dateTime(notification.getCreatedAt()));
        return dto;
    }
}
