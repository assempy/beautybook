package app.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DashboardDto {

    private long bookingsThisWeek;
    private long pendingCount;
    private int freeSlotsToday;
    private long todayConfirmedCount;
    private String nextAppointmentTime;
    private Double rating;
    private long reviewsCount;
    private List<BookingDto> pending;
    private List<BookingDto> today;
}
