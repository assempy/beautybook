package app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DayOffRequest {

    @NotNull(message = "Choose a date")
    private LocalDate date;

    @Size(max = 100, message = "Reason is too long")
    private String reason;
}
