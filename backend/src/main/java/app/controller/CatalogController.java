package app.controller;

import app.dto.DayAvailabilityDto;
import app.dto.MasterCardDto;
import app.dto.MasterDetailDto;
import app.service.CatalogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// Public endpoints: available without login
@RestController
@RequestMapping("/api/masters")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<MasterCardDto> search(@RequestParam(required = false) String q,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) String district) {
        return catalogService.search(q, category, district);
    }

    @GetMapping("/{slug}")
    public MasterDetailDto getBySlug(@PathVariable String slug) {
        return catalogService.getBySlug(slug);
    }

    @GetMapping("/{slug}/days")
    public List<DayAvailabilityDto> days(@PathVariable String slug,
                                         @RequestParam Long serviceId,
                                         @RequestParam(required = false) Long excludeBookingId) {
        return catalogService.days(slug, serviceId, excludeBookingId);
    }

    @GetMapping("/{slug}/slots")
    public List<String> slots(@PathVariable String slug,
                              @RequestParam Long serviceId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              @RequestParam(required = false) Long excludeBookingId) {
        return catalogService.slots(slug, serviceId, date, excludeBookingId);
    }
}
