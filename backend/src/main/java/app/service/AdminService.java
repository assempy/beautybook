package app.service;

import app.dto.AdminMasterDto;
import app.dto.AdminStatsDto;
import app.entity.BookingStatus;
import app.entity.MasterProfile;
import app.exception.NotFoundException;
import app.repository.BookingRepository;
import app.repository.MasterProfileRepository;
import app.repository.ReviewRepository;
import app.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final MasterProfileRepository masterProfileRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;
    private final DtoMapper mapper;

    public AdminService(UserRepository userRepository, MasterProfileRepository masterProfileRepository,
                        BookingRepository bookingRepository, ReviewRepository reviewRepository,
                        NotificationService notificationService, DtoMapper mapper) {
        this.userRepository = userRepository;
        this.masterProfileRepository = masterProfileRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getStats() {
        AdminStatsDto dto = new AdminStatsDto();
        dto.setUsersCount(userRepository.count());
        dto.setMastersCount(userRepository.countByMasterModeTrue());
        dto.setHiddenMastersCount(masterProfileRepository.countByHiddenTrue());
        dto.setBookingsTotal(bookingRepository.count());
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (BookingStatus status : BookingStatus.values()) {
            byStatus.put(status.name(), bookingRepository.countByStatus(status));
        }
        dto.setBookingsByStatus(byStatus);
        dto.setReviewsCount(reviewRepository.count());
        Double average = reviewRepository.averageRatingAll();
        dto.setAverageRating(average == null ? null : Math.round(average * 10) / 10.0);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<AdminMasterDto> getMasters() {
        return masterProfileRepository.findAllWithUser().stream().map(this::toDto).toList();
    }

    @Transactional
    public AdminMasterDto setHidden(Long id, boolean hidden) {
        MasterProfile master = masterProfileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Master not found"));
        master.setHidden(hidden);
        notificationService.notify(master.getUser(), hidden
                ? "Your public profile was hidden by the administrator"
                : "Your public profile is visible in the catalog again", null);
        return toDto(master);
    }

    private AdminMasterDto toDto(MasterProfile master) {
        AdminMasterDto dto = new AdminMasterDto();
        dto.setId(master.getId());
        dto.setSlug(master.getSlug());
        dto.setFullName(master.getUser().getFullName());
        dto.setPhone(master.getUser().getPhone());
        dto.setCategory(master.getCategory().getTitle());
        dto.setDistrict(master.getDistrict());
        dto.setHidden(master.isHidden());
        dto.setBookingsCount(bookingRepository.countByMasterId(master.getId()));
        dto.setRating(mapper.rating(master.getId()));
        return dto;
    }
}
