package app.service;

import app.dto.DayAvailabilityDto;
import app.dto.MasterCardDto;
import app.dto.MasterDetailDto;
import app.entity.MasterProfile;
import app.entity.ServiceItem;
import app.exception.NotFoundException;
import app.repository.MasterProfileRepository;
import app.repository.ReviewRepository;
import app.repository.ServiceItemRepository;
import app.util.Formats;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

// Public part: catalog with search and filters, master page, free slots
@Service
public class CatalogService {

    private final MasterProfileRepository masterProfileRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ReviewRepository reviewRepository;
    private final SlotService slotService;
    private final DtoMapper mapper;

    public CatalogService(MasterProfileRepository masterProfileRepository, ServiceItemRepository serviceItemRepository,
                          ReviewRepository reviewRepository, SlotService slotService, DtoMapper mapper) {
        this.masterProfileRepository = masterProfileRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.reviewRepository = reviewRepository;
        this.slotService = slotService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<MasterCardDto> search(String query, String category, String district) {
        String text = query == null ? "" : query.trim().toLowerCase();
        return masterProfileRepository.findVisible().stream()
                .filter(m -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || m.getCategory().name().equalsIgnoreCase(category))
                .filter(m -> district == null || district.isBlank() || m.getDistrict().equalsIgnoreCase(district))
                .filter(m -> text.isEmpty() || matches(m, text))
                .map(mapper::toCard)
                .sorted(Comparator.comparing((MasterCardDto c) -> c.getRating() == null ? 0.0 : c.getRating()).reversed()
                        .thenComparing(MasterCardDto::getFullName))
                .toList();
    }

    @Transactional(readOnly = true)
    public MasterDetailDto getBySlug(String slug) {
        MasterProfile master = findVisible(slug);
        MasterDetailDto dto = new MasterDetailDto();
        dto.setId(master.getId());
        dto.setSlug(master.getSlug());
        dto.setFullName(master.getUser().getFullName());
        dto.setInitials(Formats.initials(master.getUser().getFullName()));
        dto.setCategory(master.getCategory().name());
        dto.setTitle(master.getCategory().getTitle());
        dto.setCity(master.getCity());
        dto.setDistrict(master.getDistrict());
        dto.setAddress(master.getAddress());
        dto.setBio(master.getBio());
        dto.setPhotoUrl(master.getPhotoUrl());
        dto.setRating(mapper.rating(master.getId()));
        dto.setReviewsCount(reviewRepository.countByMasterId(master.getId()));
        dto.setServices(serviceItemRepository.findByMasterIdAndActiveTrueOrderByPriceKztAsc(master.getId())
                .stream().map(mapper::toServiceDto).toList());
        dto.setReviews(reviewRepository.findByMasterIdOrderByCreatedAtDesc(master.getId())
                .stream().map(mapper::toReviewDto).toList());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<DayAvailabilityDto> days(String slug, Long serviceId, Long excludeBookingId) {
        MasterProfile master = findVisible(slug);
        ServiceItem service = findService(master, serviceId);
        return slotService.days(master, service.getDurationMin(), excludeBookingId);
    }

    @Transactional(readOnly = true)
    public List<String> slots(String slug, Long serviceId, LocalDate date, Long excludeBookingId) {
        MasterProfile master = findVisible(slug);
        ServiceItem service = findService(master, serviceId);
        List<LocalTime> slots = slotService.freeSlots(master, service.getDurationMin(), date, excludeBookingId);
        return slots.stream().map(Formats::time).toList();
    }

    private boolean matches(MasterProfile master, String text) {
        if (master.getUser().getFullName().toLowerCase().contains(text)
                || master.getDistrict().toLowerCase().contains(text)
                || master.getCategory().getLabel().toLowerCase().contains(text)
                || master.getCategory().getTitle().toLowerCase().contains(text)) {
            return true;
        }
        return serviceItemRepository.findByMasterIdAndActiveTrueOrderByPriceKztAsc(master.getId()).stream()
                .anyMatch(s -> s.getName().toLowerCase().contains(text));
    }

    private MasterProfile findVisible(String slug) {
        MasterProfile master = masterProfileRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Master not found"));
        if (master.isHidden() || !master.getUser().isMasterMode()) {
            throw new NotFoundException("Master not found");
        }
        return master;
    }

    private ServiceItem findService(MasterProfile master, Long serviceId) {
        ServiceItem service = serviceItemRepository.findByIdAndMasterId(serviceId, master.getId())
                .orElseThrow(() -> new NotFoundException("Service not found"));
        if (!service.isActive()) {
            throw new NotFoundException("Service not found");
        }
        return service;
    }
}
