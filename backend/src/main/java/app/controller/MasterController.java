package app.controller;

import app.dto.BookingDto;
import app.dto.DashboardDto;
import app.dto.DayOffDto;
import app.dto.DayOffRequest;
import app.dto.MasterProfileDto;
import app.dto.MasterProfileRequest;
import app.dto.ScheduleRequest;
import app.dto.ServiceDto;
import app.dto.ServiceRequest;
import app.dto.UserDto;
import app.dto.WorkingDayDto;
import app.service.BookingService;
import app.service.MasterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Master mode. Every endpoint except POST /profile needs ROLE_MASTER (see SecurityConfig)
@RestController
@RequestMapping("/api/master")
public class MasterController {

    private final MasterService masterService;
    private final BookingService bookingService;

    public MasterController(MasterService masterService, BookingService bookingService) {
        this.masterService = masterService;
        this.bookingService = bookingService;
    }

    // ---------- profile ----------

    @PostMapping("/profile")
    public ResponseEntity<UserDto> createProfile(@Valid @RequestBody MasterProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masterService.createProfile(request));
    }

    @GetMapping("/profile")
    public MasterProfileDto getProfile() {
        return masterService.getProfile();
    }

    @PutMapping("/profile")
    public MasterProfileDto updateProfile(@Valid @RequestBody MasterProfileRequest request) {
        return masterService.updateProfile(request);
    }

    @PostMapping(value = "/profile/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MasterProfileDto uploadPhoto(@RequestPart("photo") MultipartFile photo) {
        return masterService.uploadPhoto(photo);
    }

    // ---------- services ----------

    @GetMapping("/services")
    public List<ServiceDto> getServices() {
        return masterService.getServices();
    }

    @PostMapping("/services")
    public ResponseEntity<ServiceDto> createService(@Valid @RequestBody ServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masterService.createService(request));
    }

    @PutMapping("/services/{id}")
    public ServiceDto updateService(@PathVariable Long id, @Valid @RequestBody ServiceRequest request) {
        return masterService.updateService(id, request);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        masterService.deleteService(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- schedule ----------

    @GetMapping("/schedule")
    public List<WorkingDayDto> getSchedule() {
        return masterService.getSchedule();
    }

    @PutMapping("/schedule")
    public List<WorkingDayDto> updateSchedule(@Valid @RequestBody ScheduleRequest request) {
        return masterService.updateSchedule(request);
    }

    @GetMapping("/days-off")
    public List<DayOffDto> getDaysOff() {
        return masterService.getDaysOff();
    }

    @PostMapping("/days-off")
    public ResponseEntity<DayOffDto> addDayOff(@Valid @RequestBody DayOffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masterService.addDayOff(request));
    }

    @DeleteMapping("/days-off/{id}")
    public ResponseEntity<Void> deleteDayOff(@PathVariable Long id) {
        masterService.deleteDayOff(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- bookings ----------

    @GetMapping("/dashboard")
    public DashboardDto dashboard() {
        return bookingService.getDashboard();
    }

    @GetMapping("/bookings")
    public List<BookingDto> bookings(@RequestParam(required = false) String status) {
        return bookingService.getMasterBookings(status);
    }

    @PostMapping("/bookings/{id}/confirm")
    public BookingDto confirm(@PathVariable Long id) {
        return bookingService.confirm(id);
    }

    @PostMapping("/bookings/{id}/decline")
    public BookingDto decline(@PathVariable Long id) {
        return bookingService.decline(id);
    }

    @PostMapping("/bookings/{id}/complete")
    public BookingDto complete(@PathVariable Long id) {
        return bookingService.complete(id);
    }
}
