package app.service;

import app.dto.ReviewDto;
import app.dto.ReviewRequest;
import app.entity.Booking;
import app.entity.BookingStatus;
import app.entity.Review;
import app.entity.User;
import app.exception.BadRequestException;
import app.exception.ConflictException;
import app.exception.ForbiddenException;
import app.exception.NotFoundException;
import app.repository.BookingRepository;
import app.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;
    private final DtoMapper mapper;

    public ReviewService(ReviewRepository reviewRepository, BookingRepository bookingRepository,
                         CurrentUserService currentUserService, NotificationService notificationService,
                         DtoMapper mapper) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.currentUserService = currentUserService;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Transactional
    public ReviewDto create(Long bookingId, ReviewRequest request) {
        User client = currentUserService.get();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        if (!booking.getClient().getId().equals(client.getId())) {
            throw new ForbiddenException("This is not your booking");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("You can review only a completed appointment");
        }
        if (reviewRepository.existsByBookingId(bookingId)) {
            throw new ConflictException("You have already reviewed this appointment");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setClient(client);
        review.setMaster(booking.getMaster());
        review.setRating(request.getRating());
        review.setComment(request.getComment() == null || request.getComment().isBlank() ? null : request.getComment().trim());
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);

        notificationService.notify(booking.getMaster().getUser(),
                "New review " + request.getRating() + "/5 from " + mapper.shortName(client.getFullName()), bookingId);
        return mapper.toReviewDto(review);
    }
}
