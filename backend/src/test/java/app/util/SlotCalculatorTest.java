package app.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlotCalculatorTest {

    private final LocalDate day = LocalDate.of(2030, 1, 15);
    private final LocalDateTime yesterday = day.minusDays(1).atTime(12, 0);

    @Test
    void emptyDayGivesAllSlotsThatFitBeforeClosing() {
        List<LocalTime> slots = SlotCalculator.freeSlots(day, LocalTime.of(10, 0), LocalTime.of(12, 0),
                60, 30, new ArrayList<>(), yesterday);
        // 10:00, 10:30, 11:00 fit; 11:30 would end at 12:30 and does not fit
        assertEquals(List.of(LocalTime.of(10, 0), LocalTime.of(10, 30), LocalTime.of(11, 0)), slots);
    }

    @Test
    void overlappingSlotsAreRemoved() {
        List<LocalDateTime[]> busy = new ArrayList<>();
        busy.add(new LocalDateTime[]{day.atTime(11, 0), day.atTime(12, 0)});
        List<LocalTime> slots = SlotCalculator.freeSlots(day, LocalTime.of(10, 0), LocalTime.of(13, 0),
                60, 30, busy, yesterday);
        assertTrue(slots.contains(LocalTime.of(10, 0)));
        assertFalse(slots.contains(LocalTime.of(10, 30)));
        assertFalse(slots.contains(LocalTime.of(11, 0)));
        assertFalse(slots.contains(LocalTime.of(11, 30)));
        assertTrue(slots.contains(LocalTime.of(12, 0)));
    }

    @Test
    void pastTimesAreNotOffered() {
        LocalDateTime now = day.atTime(11, 15);
        List<LocalTime> slots = SlotCalculator.freeSlots(day, LocalTime.of(10, 0), LocalTime.of(13, 0),
                30, 30, new ArrayList<>(), now);
        assertEquals(LocalTime.of(11, 30), slots.get(0));
    }

    @Test
    void phoneIsNormalized() {
        assertEquals("+77012345678", PhoneUtil.normalize("+7 701 234 56 78"));
        assertEquals("+77012345678", PhoneUtil.normalize("87012345678"));
        assertEquals(null, PhoneUtil.normalize("12345"));
    }
}
