package app.service;

import app.dto.BookingDto;
import app.dto.BookingRequest;
import app.dto.DashboardDto;
import app.dto.RescheduleRequest;
import app.entity.Booking;
import app.entity.BookingStatus;
import app.entity.MasterProfile;
import app.entity.ServiceItem;
import app.entity.User;
import app.exception.BadRequestException;
import app.exception.ConflictException;
import app.exception.ForbiddenException;
import app.exception.NotFoundException;
import app.repository.BookingRepository;
import app.repository.MasterProfileRepository;
import app.repository.ReviewRepository;
import app.repository.ServiceItemRepository;
import app.util.Formats;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Booking rules: free slot check, no double booking, statuses, 12-hour cancel policy, reschedule
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final MasterProfileRepository masterProfileRepository;
    private final ReviewRepository reviewRepository;
    private final SlotService slotService;
    private final MasterService masterService;
    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;
    private final int cancelHours;

    public BookingService(BookingRepository bookingRepository, ServiceItemRepository serviceItemRepository,
                          MasterProfileRepository masterProfileRepository, ReviewRepository reviewRepository,
                          SlotService slotService, MasterService masterService,
                          NotificationService notificationService, CurrentUserService currentUserService,
                          DtoMapper mapper, @Value("${app.booking.cancel-hours}") int cancelHours) {
        this.bookingRepository = bookingRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.masterProfileRepository = masterProfileRepository;
        this.reviewRepository = reviewRepository;
        this.slotService = slotService;
        this.masterService = masterService;
        this.notificationService = notificationService;
        this.currentUserService = currentUserService;
        this.mapper = mapper;
        this.cancelHours = cancelHours;
    }

    // ---------- client ----------

    @Transactional
    public BookingDto create(BookingRequest request) {
        User client = currentUserService.get();
        ServiceItem service = serviceItemRepository.findById(request.getServiceId())
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> new NotFoundException("Service not found"));

        // Lock the master row: parallel bookings for this master wait here one after another
        MasterProfile master = masterProfileRepository.lockById(service.getMaster().getId())
                .orElseThrow(() -> new NotFoundException("Master not found"));
        if (master.isHidden() || !master.getUser().isMasterMode()) {
            throw new BadRequestException("This master is not available for booking");
        }
        if (master.getUser().getId().equals(client.getId())) {
            throw new BadRequestException("You cannot book your own service");
        }

        LocalDateTime start = request.getStartTime().withSecond(0).withNano(0);
        if (!slotService.isSlotFree(master, service.getDurationMin(), start, null)) {
            throw new ConflictException("This time is already taken or unavailable. Please choose another slot");
        }

        Booking booking = new Booking();
        booking.setClient(client);
        booking.setMaster(master);
        booking.setService(service);
        booking.setStartTime(start);
        booking.setEndTime(start.plusMinutes(service.getDurationMin()));
        booking.setStatus(BookingStatus.PENDING);
        booking.setComment(blankToNull(request.getComment()));
        booking.setPriceKzt(service.getPriceKzt());
        booking.setReminderSent(false);
        booking.setCreatedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        notificationService.notify(master.getUser(),
                "New booking request: " + client.getFullName() + ", " + service.getName() + ", " + Formats.human(start),
                booking.getId());
        return mapper.toBookingDto(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getMyBookings() {
        User client = currentUserService.get();
        return bookingRepository.findByClientIdOrderByStartTimeDesc(client.getId())
                .stream().map(mapper::toBookingDto).toList();
    }

    @Transactional
    public BookingDto cancel(Long id) {
        Booking booking = clientBooking(id);
        checkCanChange(booking, "cancel");
        booking.setStatus(BookingStatus.CANCELLED);
        notificationService.notify(booking.getMaster().getUser(),
                booking.getClient().getFullName() + " cancelled the booking: " + booking.getService().getName()
                        + ", " + Formats.human(booking.getStartTime()),
                booking.getId());
        return mapper.toBookingDto(booking);
    }

    @Transactional
    public BookingDto reschedule(Long id, RescheduleRequest request) {
        Booking booking = clientBooking(id);
        checkCanChange(booking, "reschedule");

        LocalDateTime newStart = request.getStartTime().withSecond(0).withNano(0);
        if (newStart.equals(booking.getStartTime())) {
            throw new BadRequestException("Choose a different time");
        }
        MasterProfile master = masterProfileRepository.lockById(booking.getMaster().getId())
                .orElseThrow(() -> new NotFoundException("Master not found"));
        int duration = booking.getService().getDurationMin();
        if (!slotService.isSlotFree(master, duration, newStart, booking.getId())) {
            throw new ConflictException("This time is already taken or unavailable. Please choose another slot");
        }

        String oldTime = Formats.human(booking.getStartTime());
        booking.setStartTime(newStart);
        booking.setEndTime(newStart.plusMinutes(duration));
        // The old slot is released automatically, the master confirms the new time again
        booking.setStatus(BookingStatus.PENDING);
        booking.setReminderSent(false);

        notificationService.notify(master.getUser(),
                booking.getClient().getFullName() + " moved " + booking.getService().getName() + " from " + oldTime
                        + " to " + Formats.human(newStart) + ". Please confirm the new time",
                booking.getId());
        return mapper.toBookingDto(booking);
    }

    // ---------- master ----------

    @Transactional(readOnly = true)
    public List<BookingDto> getMasterBookings(String status) {
        MasterProfile master = masterService.myProfile();
        return bookingRepository.findByMasterIdOrderByStartTimeDesc(master.getId()).stream()
                .filter(b -> status == null || status.isBlank() || status.equalsIgnoreCase("ALL")
                        || b.getStatus().name().equalsIgnoreCase(status))
                .map(mapper::toBookingDto)
                .toList();
    }

    @Transactional
    public BookingDto confirm(Long id) {
        Booking booking = masterBooking(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only pending requests can be confirmed");
        }
        if (!booking.getStartTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("This request has already expired");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        notificationService.notify(booking.getClient(),
                "Your booking is confirmed: " + booking.getService().getName() + " with "
                        + booking.getMaster().getUser().getFullName() + ", " + Formats.human(booking.getStartTime()),
                booking.getId());
        return mapper.toBookingDto(booking);
    }

    @Transactional
    public BookingDto decline(Long id) {
        Booking booking = masterBooking(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only pending requests can be declined");
        }
        booking.setStatus(BookingStatus.DECLINED);
        notificationService.notify(booking.getClient(),
                booking.getMaster().getUser().getFullName() + " declined your request for "
                        + booking.getService().getName() + ", " + Formats.human(booking.getStartTime())
                        + ". Please choose another time",
                booking.getId());
        return mapper.toBookingDto(booking);
    }

    @Transactional
    public BookingDto complete(Long id) {
        Booking booking = masterBooking(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed appointments can be completed");
        }
        if (booking.getStartTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("The appointment has not started yet");
        }
        markCompleted(booking);
        return mapper.toBookingDto(booking);
    }

    @Transactional(readOnly = true)
    public DashboardDto getDashboard() {
        MasterProfile master = masterService.myProfile();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalDateTime weekStart = today.with(DayOfWeek.MONDAY).atStartOfDay();

        DashboardDto dto = new DashboardDto();
        dto.setBookingsThisWeek(bookingRepository.countByMasterIdAndStatusInAndStartTimeBetween(master.getId(),
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.COMPLETED),
                weekStart, weekStart.plusDays(7)));

        List<Booking> pending = bookingRepository.findByMasterIdAndStatusOrderByStartTimeAsc(master.getId(), BookingStatus.PENDING);
        dto.setPendingCount(pending.size());
        dto.setPending(pending.stream().map(mapper::toBookingDto).toList());

        List<Booking> todayBookings = bookingRepository.findByMasterIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
                master.getId(), BookingStatus.CONFIRMED, today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        dto.setToday(todayBookings.stream().map(mapper::toBookingDto).toList());
        dto.setTodayConfirmedCount(todayBookings.size());
        dto.setNextAppointmentTime(todayBookings.stream()
                .filter(b -> b.getStartTime().isAfter(now))
                .findFirst()
                .map(b -> Formats.time(b.getStartTime().toLocalTime()))
                .orElse(null));

        // Free slots today for the shortest service
        int shortest = serviceItemRepository.findByMasterIdAndActiveTrueOrderByPriceKztAsc(master.getId()).stream()
                .mapToInt(ServiceItem::getDurationMin).min().orElse(0);
        dto.setFreeSlotsToday(shortest == 0 ? 0 : slotService.freeSlots(master, shortest, today, null).size());

        dto.setRating(mapper.rating(master.getId()));
        dto.setReviewsCount(reviewRepository.countByMasterId(master.getId()));
        return dto;
    }

    // ---------- scheduled jobs (called by BookingScheduler) ----------

    @Transactional
    public void runScheduledJobs() {
        LocalDateTime now = LocalDateTime.now();

        // Reminder 24 hours before a confirmed appointment
        for (Booking booking : bookingRepository.findByStatusAndReminderSentFalseAndStartTimeBetween(
                BookingStatus.CONFIRMED, now, now.plusHours(24))) {
            notificationService.notify(booking.getClient(),
                    "Reminder: " + booking.getService().getName() + " with " + booking.getMaster().getUser().getFullName()
                            + ", " + Formats.human(booking.getStartTime()),
                    booking.getId());
            notificationService.notify(booking.getMaster().getUser(),
                    "Reminder: " + booking.getClient().getFullName() + ", " + booking.getService().getName()
                            + ", " + Formats.human(booking.getStartTime()),
                    booking.getId());
            booking.setReminderSent(true);
        }

        // Finished confirmed appointments become COMPLETED
        for (Booking booking : bookingRepository.findByStatusAndEndTimeBefore(BookingStatus.CONFIRMED, now)) {
            markCompleted(booking);
        }

        // Requests that the master did not answer before the start time are declined
        for (Booking booking : bookingRepository.findByStatusAndStartTimeBefore(BookingStatus.PENDING, now)) {
            booking.setStatus(BookingStatus.DECLINED);
            notificationService.notify(booking.getClient(),
                    "Your request for " + booking.getService().getName() + ", " + Formats.human(booking.getStartTime())
                            + " was not confirmed in time",
                    booking.getId());
        }
    }

    // ---------- helpers ----------

    private void markCompleted(Booking booking) {
        booking.setStatus(BookingStatus.COMPLETED);
        notificationService.notify(booking.getClient(),
                "How was " + booking.getService().getName() + " with " + booking.getMaster().getUser().getFullName()
                        + "? Leave a review in My bookings",
                booking.getId());
    }

    private Booking clientBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        if (!booking.getClient().getId().equals(currentUserService.get().getId())) {
            throw new ForbiddenException("This is not your booking");
        }
        return booking;
    }

    private Booking masterBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        if (!booking.getMaster().getId().equals(masterService.myProfile().getId())) {
            throw new ForbiddenException("This booking belongs to another master");
        }
        return booking;
    }

    private void checkCanChange(Booking booking, String action) {
        BookingStatus status = booking.getStatus();
        if (status != BookingStatus.PENDING && status != BookingStatus.CONFIRMED) {
            throw new BadRequestException("This booking cannot be changed anymore");
        }
        if (LocalDateTime.now().plusHours(cancelHours).isAfter(booking.getStartTime())) {
            throw new BadRequestException("You can " + action + " only up to " + cancelHours + " hours before the start");
        }
    }

    private String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
