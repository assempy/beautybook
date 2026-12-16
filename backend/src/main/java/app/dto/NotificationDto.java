package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NotificationDto {

    private Long id;
    private String message;
    private Long bookingId;
    private boolean read;
    private String createdAt;
}
