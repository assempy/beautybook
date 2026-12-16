package app.config;

import app.entity.Booking;
import app.entity.BookingStatus;
import app.entity.Category;
import app.entity.MasterProfile;
import app.entity.Notification;
import app.entity.Review;
import app.entity.Role;
import app.entity.ServiceItem;
import app.entity.User;
import app.entity.WorkingHours;
import app.repository.BookingRepository;
import app.repository.MasterProfileRepository;
import app.repository.NotificationRepository;
import app.repository.ReviewRepository;
import app.repository.ServiceItemRepository;
import app.repository.UserRepository;
import app.repository.WorkingHoursRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Runs once at startup. Adds the double booking index and, if the database is empty, demo data.
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final MasterProfileRepository masterProfileRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final WorkingHoursRepository workingHoursRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataSeeder(UserRepository userRepository, MasterProfileRepository masterProfileRepository,
                      ServiceItemRepository serviceItemRepository, WorkingHoursRepository workingHoursRepository,
                      BookingRepository bookingRepository, ReviewRepository reviewRepository,
                      NotificationRepository notificationRepository, PasswordEncoder passwordEncoder,
                      JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.masterProfileRepository = masterProfileRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.workingHoursRepository = workingHoursRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        createDoubleBookingIndex();
        if (userRepository.count() > 0) {
            return;
        }
        log.info("Empty database: adding demo data");

        createUser("Admin", "+77000000000", "admin123", Role.ADMIN);
        User assem = createUser("Assem Makhatova", "+77012345678", "password1", Role.CLIENT);
        User dana = createUser("Dana Tulegenova", "+77015550011", "password1", Role.CLIENT);
        User aigerim = createUser("Aigerim Bekova", "+77015550022", "password1", Role.CLIENT);

        MasterProfile zulfiya = createMaster("Zulfiya K.", "+77011110001", "zulfiya-k", Category.HAIR, "Medeu",
                "Abay Ave 52", "Colouring, haircuts and styling. Appointments only.");
        List<ServiceItem> zServices = createServices(zulfiya,
                new Object[][]{{"Women's haircut", 60, 8000}, {"Colouring", 150, 25000}, {"Styling", 45, 6000}});

        MasterProfile roza = createMaster("Roza A.", "+77011110002", "roza-a", Category.BROWS, "Bostandyk",
                "Timiryazev St 15", "Brow lamination, shaping and tinting with natural results.");
        List<ServiceItem> rServices = createServices(roza,
                new Object[][]{{"Brow lamination", 60, 7000}, {"Brow shaping", 30, 5000}, {"Brow tinting", 30, 5500}});

        MasterProfile olya = createMaster("Olya S.", "+77011110003", "olya-s", Category.NAILS, "Almaly",
                "Tole Bi St 101", "Manicure and gel polish. Sterile tools for every client.");
        List<ServiceItem> oServices = createServices(olya,
                new Object[][]{{"Manicure", 90, 6500}, {"Gel polish", 60, 7000}, {"Nail design", 120, 9000}});

        MasterProfile madina = createMaster("Madina R.", "+77011110004", "madina-r", Category.PEDICURE, "Auezov",
                "Zhandosov St 7", "Classic and spa pedicure in a quiet home studio.");
        createServices(madina, new Object[][]{{"Pedicure", 90, 8000}, {"Spa pedicure", 120, 11000}});

        MasterProfile kamila = createMaster("Kamila N.", "+77011110005", "kamila-n", Category.MAKEUP, "Medeu",
                "Dostyk Ave 89", "Day, evening and wedding makeup. I can come to you.");
        createServices(kamila, new Object[][]{{"Day makeup", 60, 10000}, {"Evening makeup", 90, 15000}});

        LocalDate today = LocalDate.now();

        // Upcoming bookings
        Booking b1 = createBooking(assem, zulfiya, zServices.get(0), workday(2).atTime(13, 0), BookingStatus.CONFIRMED);
        Booking b2 = createBooking(assem, roza, rServices.get(0), workday(3).atTime(15, 30), BookingStatus.PENDING);
        createBooking(assem, olya, oServices.get(0), workday(5).atTime(11, 0), BookingStatus.CONFIRMED);
        Booking b4 = createBooking(dana, zulfiya, zServices.get(1), workday(3).atTime(10, 0), BookingStatus.PENDING);
        Booking b5 = createBooking(aigerim, zulfiya, zServices.get(2), workday(4).atTime(16, 0), BookingStatus.PENDING);
        if (today.getDayOfWeek() != DayOfWeek.SUNDAY && LocalTime.now().isBefore(LocalTime.of(16, 0))) {
            createBooking(aigerim, zulfiya, zServices.get(0), today.atTime(17, 0), BookingStatus.CONFIRMED);
        }

        // History
        Booking p1 = createBooking(assem, olya, oServices.get(1), today.minusDays(7).atTime(11, 0), BookingStatus.COMPLETED);
        Booking p2 = createBooking(dana, zulfiya, zServices.get(0), today.minusDays(10).atTime(12, 0), BookingStatus.COMPLETED);
        Booking p3 = createBooking(aigerim, zulfiya, zServices.get(2), today.minusDays(13).atTime(15, 0), BookingStatus.COMPLETED);
        Booking p4 = createBooking(dana, roza, rServices.get(1), today.minusDays(6).atTime(12, 30), BookingStatus.COMPLETED);
        createBooking(assem, zulfiya, zServices.get(2), today.minusDays(3).atTime(14, 0), BookingStatus.COMPLETED);
        createBooking(assem, roza, rServices.get(2), today.minusDays(20).atTime(10, 0), BookingStatus.CANCELLED);

        createReview(p1, 5, "Very neat work, the polish lasted three weeks.");
        createReview(p2, 5, "Zulfiya listened to what I wanted. Best haircut in a long time.");
        createReview(p3, 4, "Nice styling, a short wait at the start.");
        createReview(p4, 5, "Perfect brow shape, very friendly.");

        createNotification(zulfiya.getUser(), "New booking request: Dana Tulegenova, Colouring", b4.getId());
        createNotification(zulfiya.getUser(), "New booking request: Aigerim Bekova, Styling", b5.getId());
        createNotification(roza.getUser(), "New booking request: Assem Makhatova, Brow lamination", b2.getId());
        createNotification(assem, "Your booking is confirmed: Women's haircut with Zulfiya K.", b1.getId());

        log.info("Demo data added. Client: +77012345678 / password1, master: +77011110001 / password1, admin: +77000000000 / admin123");
    }

    // Partial unique index: only one active booking can start at the same time for the same master.
    // Cancelled and declined bookings do not block the slot.
    private void createDoubleBookingIndex() {
        try {
            jdbcTemplate.execute("CREATE UNIQUE INDEX IF NOT EXISTS ux_bookings_master_start_active "
                    + "ON bookings (master_id, start_time) WHERE status IN ('PENDING', 'CONFIRMED')");
        } catch (RuntimeException e) {
            log.warn("Could not create the double booking index: {}", e.getMessage());
        }
    }

    private LocalDate workday(int daysFromToday) {
        LocalDate date = LocalDate.now().plusDays(daysFromToday);
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        return date;
    }

    private User createUser(String name, String phone, String password, Role role) {
        User user = new User();
        user.setFullName(name);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setMasterMode(false);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private MasterProfile createMaster(String name, String phone, String slug, Category category, String district,
                                       String address, String bio) {
        User user = createUser(name, phone, "password1", Role.CLIENT);
        user.setMasterMode(true);
        userRepository.save(user);

        MasterProfile profile = new MasterProfile();
        profile.setUser(user);
        profile.setSlug(slug);
        profile.setCategory(category);
        profile.setCity("Almaty");
        profile.setDistrict(district);
        profile.setAddress(address);
        profile.setBio(bio);
        profile.setHidden(false);
        profile.setCreatedAt(LocalDateTime.now());
        masterProfileRepository.save(profile);

        for (DayOfWeek day : DayOfWeek.values()) {
            WorkingHours hours = new WorkingHours();
            hours.setMaster(profile);
            hours.setDayOfWeek(day);
            hours.setStartTime(LocalTime.of(10, 0));
            hours.setEndTime(LocalTime.of(19, 0));
            hours.setDayOff(day == DayOfWeek.SUNDAY);
            workingHoursRepository.save(hours);
        }
        return profile;
    }

    private List<ServiceItem> createServices(MasterProfile master, Object[][] rows) {
        List<ServiceItem> result = new ArrayList<>();
        for (Object[] row : rows) {
            ServiceItem service = new ServiceItem();
            service.setMaster(master);
            service.setName((String) row[0]);
            service.setDurationMin((Integer) row[1]);
            service.setPriceKzt((Integer) row[2]);
            service.setActive(true);
            result.add(serviceItemRepository.save(service));
        }
        return result;
    }

    private Booking createBooking(User client, MasterProfile master, ServiceItem service, LocalDateTime start,
                                  BookingStatus status) {
        Booking booking = new Booking();
        booking.setClient(client);
        booking.setMaster(master);
        booking.setService(service);
        booking.setStartTime(start);
        booking.setEndTime(start.plusMinutes(service.getDurationMin()));
        booking.setStatus(status);
        booking.setPriceKzt(service.getPriceKzt());
        booking.setReminderSent(false);
        booking.setCreatedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    private void createReview(Booking booking, int rating, String comment) {
        Review review = new Review();
        review.setBooking(booking);
        review.setClient(booking.getClient());
        review.setMaster(booking.getMaster());
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(booking.getEndTime().plusHours(2));
        reviewRepository.save(review);
    }

    private void createNotification(User user, String message, Long bookingId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setBookingId(bookingId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
}
