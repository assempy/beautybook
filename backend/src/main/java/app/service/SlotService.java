package app.service;

import app.dto.DayAvailabilityDto;
import app.entity.Booking;
import app.entity.BookingStatus;
import app.entity.MasterProfile;
import app.entity.WorkingHours;
import app.repository.BookingRepository;
import app.repository.DayOffRepository;
import app.repository.WorkingHoursRepository;
import app.util.SlotCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Generates free slots from the working schedule, days off, service duration and existing bookings
@Service
public class SlotService {

    public static final List<BookingStatus> ACTIVE = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final WorkingHoursRepository workingHoursRepository;
    private final DayOffRepository dayOffRepository;
    private final BookingRepository bookingRepository;
    private final int stepMinutes;
    private final int daysAhead;

    public SlotService(WorkingHoursRepository workingHoursRepository, DayOffRepository dayOffRepository,
                       BookingRepository bookingRepository,
                       @Value("${app.booking.slot-step-minutes}") int stepMinutes,
                       @Value("${app.booking.days-ahead}") int daysAhead) {
        this.workingHoursRepository = workingHoursRepository;
        this.dayOffRepository = dayOffRepository;
        this.bookingRepository = bookingRepository;
        this.stepMinutes = stepMinutes;
        this.daysAhead = daysAhead;
    }

    public List<LocalTime> freeSlots(MasterProfile master, int durationMin, LocalDate date, Long excludeBookingId) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today) || !date.isBefore(today.plusDays(daysAhead))) {
            return List.of();
        }
        if (dayOffRepository.existsByMasterIdAndDate(master.getId(), date)) {
            return List.of();
        }
        Optional<WorkingHours> hours = workingHoursRepository.findByMasterIdAndDayOfWeek(master.getId(), date.getDayOfWeek());
        if (hours.isEmpty() || hours.get().isDayOff()) {
            return List.of();
        }

        Long excludeId = excludeBookingId == null ? -1L : excludeBookingId;
        List<Booking> bookings = bookingRepository.findActiveBetween(master.getId(), ACTIVE,
                date.atStartOfDay(), date.plusDays(1).atStartOfDay(), excludeId);
        List<LocalDateTime[]> busy = new ArrayList<>();
        for (Booking booking : bookings) {
            busy.add(new LocalDateTime[]{booking.getStartTime(), booking.getEndTime()});
        }

        return SlotCalculator.freeSlots(date, hours.get().getStartTime(), hours.get().getEndTime(),
                durationMin, stepMinutes, busy, LocalDateTime.now());
    }

    public List<DayAvailabilityDto> days(MasterProfile master, int durationMin, Long excludeBookingId) {
        List<DayAvailabilityDto> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 0; i < daysAhead; i++) {
            LocalDate date = today.plusDays(i);
            DayAvailabilityDto dto = new DayAvailabilityDto();
            dto.setDate(date.toString());
            dto.setFreeCount(freeSlots(master, durationMin, date, excludeBookingId).size());
            result.add(dto);
        }
        return result;
    }

    public boolean isSlotFree(MasterProfile master, int durationMin, LocalDateTime start, Long excludeBookingId) {
        return freeSlots(master, durationMin, start.toLocalDate(), excludeBookingId).contains(start.toLocalTime());
    }
}
