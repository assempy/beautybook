package app.dto;

import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AdminStatsDto {

    private long usersCount;
    private long mastersCount;
    private long hiddenMastersCount;
    private long bookingsTotal;
    private Map<String, Long> bookingsByStatus;
    private long reviewsCount;
    private Double averageRating;
}
