package app.controller;

import app.dto.BookingDto;
import app.dto.BookingRequest;
import app.dto.RescheduleRequest;
import app.dto.ReviewDto;
import app.dto.ReviewRequest;
import app.service.BookingService;
import app.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Client side of bookings: create, My bookings, cancel, reschedule, review
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final ReviewService reviewService;

    public BookingController(BookingService bookingService, ReviewService reviewService) {
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<BookingDto> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(request));
    }

    @GetMapping("/my")
    public List<BookingDto> myBookings() {
        return bookingService.getMyBookings();
    }

    @PostMapping("/{id}/cancel")
    public BookingDto cancel(@PathVariable Long id) {
        return bookingService.cancel(id);
    }

    @PostMapping("/{id}/reschedule")
    public BookingDto reschedule(@PathVariable Long id, @Valid @RequestBody RescheduleRequest request) {
        return bookingService.reschedule(id, request);
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<ReviewDto> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(id, request));
    }
}
