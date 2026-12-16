package app.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Runs by itself every minute (app.reminder.check-ms): reminders, auto-complete, expired requests
@Component
public class BookingScheduler {

    private final BookingService bookingService;

    public BookingScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(fixedDelayString = "${app.reminder.check-ms}", initialDelay = 10000)
    public void run() {
        bookingService.runScheduledJobs();
    }
}
