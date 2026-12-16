package app.service;

import app.dto.BookingDto;
import app.dto.MasterCardDto;
import app.dto.MasterProfileDto;
import app.dto.ReviewDto;
import app.dto.ServiceDto;
import app.dto.UserDto;
import app.entity.Booking;
import app.entity.BookingStatus;
import app.entity.MasterProfile;
import app.entity.Review;
import app.entity.ServiceItem;
import app.entity.User;
import app.repository.MasterProfileRepository;
import app.repository.ReviewRepository;
import app.repository.ServiceItemRepository;
import app.util.Formats;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Converts entities to DTOs. Entities are never sent to the client directly.
@Component
public class DtoMapper {

    private final MasterProfileRepository masterProfileRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ReviewRepository reviewRepository;
    private final int cancelHours;

    public DtoMapper(MasterProfileRepository masterProfileRepository,
                     ServiceItemRepository serviceItemRepository,
                     ReviewRepository reviewRepository,
                     @Value("${app.booking.cancel-hours}") int cancelHours) {
        this.masterProfileRepository = masterProfileRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.reviewRepository = reviewRepository;
        this.cancelHours = cancelHours;
    }

    public UserDto toUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name());
        dto.setMasterMode(user.isMasterMode());
        dto.setMasterSlug(masterProfileRepository.findByUserId(user.getId())
                .map(MasterProfile::getSlug).orElse(null));
        return dto;
    }

    public ServiceDto toServiceDto(ServiceItem service) {
        ServiceDto dto = new ServiceDto();
        dto.setId(service.getId());
        dto.setName(service.getName());
        dto.setDurationMin(service.getDurationMin());
        dto.setPriceKzt(service.getPriceKzt());
        return dto;
    }

    public Double rating(Long masterId) {
        Double average = reviewRepository.averageRating(masterId);
        return average == null ? null : Math.round(average * 10) / 10.0;
    }

    public MasterCardDto toCard(MasterProfile master) {
        List<ServiceItem> services = serviceItemRepository.findByMasterIdAndActiveTrueOrderByPriceKztAsc(master.getId());
        MasterCardDto dto = new MasterCardDto();
        dto.setId(master.getId());
        dto.setSlug(master.getSlug());
        dto.setFullName(master.getUser().getFullName());
        dto.setInitials(Formats.initials(master.getUser().getFullName()));
        dto.setCategory(master.getCategory().name());
        dto.setCategoryLabel(master.getCategory().getLabel());
        dto.setTitle(master.getCategory().getTitle());
        dto.setCity(master.getCity());
        dto.setDistrict(master.getDistrict());
        dto.setPhotoUrl(master.getPhotoUrl());
        dto.setMinPrice(services.isEmpty() ? null : services.get(0).getPriceKzt());
        dto.setRating(rating(master.getId()));
        dto.setReviewsCount(reviewRepository.countByMasterId(master.getId()));
        return dto;
    }

    public MasterProfileDto toProfileDto(MasterProfile master) {
        MasterProfileDto dto = new MasterProfileDto();
        dto.setId(master.getId());
        dto.setSlug(master.getSlug());
        dto.setFullName(master.getUser().getFullName());
        dto.setCategory(master.getCategory().name());
        dto.setCity(master.getCity());
        dto.setDistrict(master.getDistrict());
        dto.setAddress(master.getAddress());
        dto.setBio(master.getBio());
        dto.setPhotoUrl(master.getPhotoUrl());
        dto.setHidden(master.isHidden());
        return dto;
    }

    public ReviewDto toReviewDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setClientName(shortName(review.getClient().getFullName()));
        dto.setServiceName(review.getBooking().getService().getName());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt().toLocalDate().toString());
        return dto;
    }

    public BookingDto toBookingDto(Booking booking) {
        LocalDateTime now = LocalDateTime.now();
        BookingStatus status = booking.getStatus();
        boolean active = status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED;
        boolean beforeDeadline = !now.plusHours(cancelHours).isAfter(booking.getStartTime());
        Optional<Review> review = reviewRepository.findByBookingId(booking.getId());

        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setMasterId(booking.getMaster().getId());
        dto.setMasterSlug(booking.getMaster().getSlug());
        dto.setMasterName(booking.getMaster().getUser().getFullName());
        dto.setClientId(booking.getClient().getId());
        dto.setClientName(booking.getClient().getFullName());
        dto.setClientPhone(booking.getClient().getPhone());
        dto.setServiceId(booking.getService().getId());
        dto.setServiceName(booking.getService().getName());
        dto.setDurationMin(booking.getService().getDurationMin());
        dto.setPriceKzt(booking.getPriceKzt());
        dto.setStartTime(Formats.dateTime(booking.getStartTime()));
        dto.setEndTime(Formats.dateTime(booking.getEndTime()));
        dto.setStatus(status.name());
        dto.setComment(booking.getComment());
        dto.setCanCancel(active && beforeDeadline);
        dto.setCanReschedule(active && beforeDeadline);
        dto.setCanReview(status == BookingStatus.COMPLETED && review.isEmpty());
        dto.setCanComplete(status == BookingStatus.CONFIRMED && !booking.getStartTime().isAfter(now));
        dto.setRating(review.map(Review::getRating).orElse(null));
        return dto;
    }

    // "Assem Makhatova" -> "Assem M."
    public String shortName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length < 2) {
            return parts[0];
        }
        String last = parts[1];
        if (last.endsWith(".")) {
            return parts[0] + " " + last;
        }
        return parts[0] + " " + last.charAt(0) + ".";
    }
}
