package app.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Pure logic without Spring and database, so it is easy to test with JUnit
public final class SlotCalculator {

    private SlotCalculator() {
    }

    /**
     * Free start times for one day.
     *
     * @param busy list of already booked intervals: each element is {start, end}
     */
    public static List<LocalTime> freeSlots(LocalDate date, LocalTime workStart, LocalTime workEnd,
                                            int durationMin, int stepMin,
                                            List<LocalDateTime[]> busy, LocalDateTime now) {
        List<LocalTime> result = new ArrayList<>();
        int startMinute = workStart.getHour() * 60 + workStart.getMinute();
        int endMinute = workEnd.getHour() * 60 + workEnd.getMinute();

        for (int minute = startMinute; minute + durationMin <= endMinute; minute += stepMin) {
            LocalDateTime slotStart = date.atStartOfDay().plusMinutes(minute);
            LocalDateTime slotEnd = slotStart.plusMinutes(durationMin);
            if (!slotStart.isAfter(now)) {
                continue;
            }
            boolean taken = false;
            for (LocalDateTime[] interval : busy) {
                if (slotStart.isBefore(interval[1]) && slotEnd.isAfter(interval[0])) {
                    taken = true;
                    break;
                }
            }
            if (!taken) {
                result.add(slotStart.toLocalTime());
            }
        }
        return result;
    }
}
