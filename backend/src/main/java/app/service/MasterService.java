package app.service;

import app.dto.DayOffDto;
import app.dto.DayOffRequest;
import app.dto.MasterProfileDto;
import app.dto.MasterProfileRequest;
import app.dto.ScheduleRequest;
import app.dto.ServiceDto;
import app.dto.ServiceRequest;
import app.dto.UserDto;
import app.dto.WorkingDayDto;
import app.dto.WorkingDayRequest;
import app.entity.DayOff;
import app.entity.MasterProfile;
import app.entity.ServiceItem;
import app.entity.User;
import app.entity.WorkingHours;
import app.exception.BadRequestException;
import app.exception.ConflictException;
import app.exception.NotFoundException;
import app.repository.BookingRepository;
import app.repository.DayOffRepository;
import app.repository.MasterProfileRepository;
import app.repository.ServiceItemRepository;
import app.repository.UserRepository;
import app.repository.WorkingHoursRepository;
import app.util.Formats;
import app.util.SlugUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Everything the master manages: profile (master mode), services, working schedule, days off
@Service
public class MasterService {

    private final MasterProfileRepository masterProfileRepository;
    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final WorkingHoursRepository workingHoursRepository;
    private final DayOffRepository dayOffRepository;
    private final BookingRepository bookingRepository;
    private final CurrentUserService currentUserService;
    private final FileStorageService fileStorageService;
    private final DtoMapper mapper;

    public MasterService(MasterProfileRepository masterProfileRepository, UserRepository userRepository,
                         ServiceItemRepository serviceItemRepository, WorkingHoursRepository workingHoursRepository,
                         DayOffRepository dayOffRepository, BookingRepository bookingRepository,
                         CurrentUserService currentUserService, FileStorageService fileStorageService,
                         DtoMapper mapper) {
        this.masterProfileRepository = masterProfileRepository;
        this.userRepository = userRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.workingHoursRepository = workingHoursRepository;
        this.dayOffRepository = dayOffRepository;
        this.bookingRepository = bookingRepository;
        this.currentUserService = currentUserService;
        this.fileStorageService = fileStorageService;
        this.mapper = mapper;
    }

    // ---------- profile / master mode ----------

    @Transactional
    public UserDto createProfile(MasterProfileRequest request) {
        User user = currentUserService.get();
        if (masterProfileRepository.findByUserId(user.getId()).isPresent()) {
            throw new ConflictException("You already have a master profile");
        }
        MasterProfile profile = new MasterProfile();
        profile.setUser(user);
        profile.setSlug(uniqueSlug(user.getFullName()));
        fillProfile(profile, request);
        profile.setHidden(false);
        profile.setCreatedAt(LocalDateTime.now());
        masterProfileRepository.save(profile);

        // Default schedule: Mon-Sat 10:00-19:00, Sunday off. The master can change it on the Schedule page.
        for (DayOfWeek day : DayOfWeek.values()) {
            WorkingHours hours = new WorkingHours();
            hours.setMaster(profile);
            hours.setDayOfWeek(day);
            hours.setStartTime(LocalTime.of(10, 0));
            hours.setEndTime(LocalTime.of(19, 0));
            hours.setDayOff(day == DayOfWeek.SUNDAY);
            workingHoursRepository.save(hours);
        }

        user.setMasterMode(true);
        userRepository.save(user);
        return mapper.toUserDto(user);
    }

    @Transactional(readOnly = true)
    public MasterProfileDto getProfile() {
        return mapper.toProfileDto(myProfile());
    }

    @Transactional
    public MasterProfileDto updateProfile(MasterProfileRequest request) {
        MasterProfile profile = myProfile();
        fillProfile(profile, request);
        return mapper.toProfileDto(masterProfileRepository.save(profile));
    }

    @Transactional
    public MasterProfileDto uploadPhoto(MultipartFile photo) {
        MasterProfile profile = myProfile();
        String oldPhoto = profile.getPhotoUrl();
        profile.setPhotoUrl(fileStorageService.save(photo));
        masterProfileRepository.save(profile);
        fileStorageService.delete(oldPhoto);
        return mapper.toProfileDto(profile);
    }

    // ---------- services ----------

    @Transactional(readOnly = true)
    public List<ServiceDto> getServices() {
        return serviceItemRepository.findByMasterIdAndActiveTrueOrderByPriceKztAsc(myProfile().getId())
                .stream().map(mapper::toServiceDto).toList();
    }

    @Transactional
    public ServiceDto createService(ServiceRequest request) {
        ServiceItem service = new ServiceItem();
        service.setMaster(myProfile());
        service.setActive(true);
        fillService(service, request);
        return mapper.toServiceDto(serviceItemRepository.save(service));
    }

    @Transactional
    public ServiceDto updateService(Long id, ServiceRequest request) {
        ServiceItem service = myService(id);
        fillService(service, request);
        return mapper.toServiceDto(serviceItemRepository.save(service));
    }

    @Transactional
    public void deleteService(Long id) {
        ServiceItem service = myService(id);
        // Old bookings refer to the service, so it is switched off instead of being removed
        service.setActive(false);
        serviceItemRepository.save(service);
    }

    // ---------- working schedule ----------

    @Transactional(readOnly = true)
    public List<WorkingDayDto> getSchedule() {
        MasterProfile profile = myProfile();
        List<WorkingDayDto> result = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            Optional<WorkingHours> hours = workingHoursRepository.findByMasterIdAndDayOfWeek(profile.getId(), day);
            WorkingDayDto dto = new WorkingDayDto();
            dto.setDayOfWeek(day.name());
            dto.setDayOff(hours.map(WorkingHours::isDayOff).orElse(true));
            dto.setStartTime(Formats.time(hours.map(WorkingHours::getStartTime).orElse(LocalTime.of(10, 0))));
            dto.setEndTime(Formats.time(hours.map(WorkingHours::getEndTime).orElse(LocalTime.of(19, 0))));
            result.add(dto);
        }
        return result;
    }

    @Transactional
    public List<WorkingDayDto> updateSchedule(ScheduleRequest request) {
        MasterProfile profile = myProfile();
        for (WorkingDayRequest day : request.getDays()) {
            if (!day.isDayOff()) {
                if (day.getStartTime() == null || day.getEndTime() == null) {
                    throw new BadRequestException(dayName(day.getDayOfWeek()) + ": enter start and end time");
                }
                if (!day.getStartTime().isBefore(day.getEndTime())) {
                    throw new BadRequestException(dayName(day.getDayOfWeek()) + ": start must be before end");
                }
            }
            WorkingHours hours = workingHoursRepository.findByMasterIdAndDayOfWeek(profile.getId(), day.getDayOfWeek())
                    .orElseGet(WorkingHours::new);
            hours.setMaster(profile);
            hours.setDayOfWeek(day.getDayOfWeek());
            hours.setDayOff(day.isDayOff());
            hours.setStartTime(day.getStartTime() != null ? day.getStartTime() : LocalTime.of(10, 0));
            hours.setEndTime(day.getEndTime() != null ? day.getEndTime() : LocalTime.of(19, 0));
            workingHoursRepository.save(hours);
        }
        return getSchedule();
    }

    // ---------- days off (exceptions) ----------

    @Transactional(readOnly = true)
    public List<DayOffDto> getDaysOff() {
        return dayOffRepository.findByMasterIdAndDateGreaterThanEqualOrderByDateAsc(myProfile().getId(), LocalDate.now())
                .stream().map(this::toDayOffDto).toList();
    }

    @Transactional
    public DayOffDto addDayOff(DayOffRequest request) {
        MasterProfile profile = myProfile();
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Choose today or a future date");
        }
        if (dayOffRepository.existsByMasterIdAndDate(profile.getId(), request.getDate())) {
            throw new ConflictException("This date is already a day off");
        }
        boolean hasBookings = !bookingRepository.findActiveBetween(profile.getId(), SlotService.ACTIVE,
                request.getDate().atStartOfDay(), request.getDate().plusDays(1).atStartOfDay(), -1L).isEmpty();
        if (hasBookings) {
            throw new ConflictException("You have active bookings on this date. Decline or complete them first");
        }
        DayOff dayOff = new DayOff();
        dayOff.setMaster(profile);
        dayOff.setDate(request.getDate());
        dayOff.setReason(request.getReason() == null ? null : request.getReason().trim());
        return toDayOffDto(dayOffRepository.save(dayOff));
    }

    @Transactional
    public void deleteDayOff(Long id) {
        DayOff dayOff = dayOffRepository.findByIdAndMasterId(id, myProfile().getId())
                .orElseThrow(() -> new NotFoundException("Day off not found"));
        dayOffRepository.delete(dayOff);
    }

    // ---------- helpers ----------

    public MasterProfile myProfile() {
        User user = currentUserService.get();
        return masterProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Create your master profile first"));
    }

    private ServiceItem myService(Long id) {
        ServiceItem service = serviceItemRepository.findByIdAndMasterId(id, myProfile().getId())
                .orElseThrow(() -> new NotFoundException("Service not found"));
        if (!service.isActive()) {
            throw new NotFoundException("Service not found");
        }
        return service;
    }

    private void fillProfile(MasterProfile profile, MasterProfileRequest request) {
        profile.setCategory(request.getCategory());
        profile.setCity(request.getCity().trim());
        profile.setDistrict(request.getDistrict().trim());
        profile.setAddress(request.getAddress() == null ? null : request.getAddress().trim());
        profile.setBio(request.getBio() == null ? null : request.getBio().trim());
    }

    private void fillService(ServiceItem service, ServiceRequest request) {
        service.setName(request.getName().trim());
        service.setDurationMin(request.getDurationMin());
        service.setPriceKzt(request.getPriceKzt());
    }

    private String uniqueSlug(String fullName) {
        String base = SlugUtil.toSlug(fullName);
        String slug = base;
        int number = 2;
        while (masterProfileRepository.existsBySlug(slug)) {
            slug = base + "-" + number;
            number++;
        }
        return slug;
    }

    private String dayName(DayOfWeek day) {
        String name = day.name();
        return name.charAt(0) + name.substring(1, 3).toLowerCase();
    }

    private DayOffDto toDayOffDto(DayOff dayOff) {
        DayOffDto dto = new DayOffDto();
        dto.setId(dayOff.getId());
        dto.setDate(dayOff.getDate().toString());
        dto.setReason(dayOff.getReason());
        return dto;
    }
}
