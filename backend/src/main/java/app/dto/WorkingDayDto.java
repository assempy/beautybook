package app.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WorkingDayDto {

    private String dayOfWeek;
    private boolean dayOff;
    private String startTime;
    private String endTime;
}
