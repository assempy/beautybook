package app.dto;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WorkingDayRequest {

    @NotNull
    private DayOfWeek dayOfWeek;

    private boolean dayOff;

    private LocalTime startTime;

    private LocalTime endTime;
}
