package app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BookingRequest {

    @NotNull(message = "Choose a service")
    private Long serviceId;

    @NotNull(message = "Choose a time")
    private LocalDateTime startTime;

    @Size(max = 500, message = "Comment must be at most 500 characters")
    private String comment;
}
