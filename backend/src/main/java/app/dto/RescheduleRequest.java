package app.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RescheduleRequest {

    @NotNull(message = "Choose a new time")
    private LocalDateTime startTime;
}
