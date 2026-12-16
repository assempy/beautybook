package app.controller;

import app.dto.AdminMasterDto;
import app.dto.AdminStatsDto;
import app.service.AdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Only for ROLE_ADMIN (see SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStatsDto stats() {
        return adminService.getStats();
    }

    @GetMapping("/masters")
    public List<AdminMasterDto> masters() {
        return adminService.getMasters();
    }

    @PostMapping("/masters/{id}/hide")
    public AdminMasterDto hide(@PathVariable Long id) {
        return adminService.setHidden(id, true);
    }

    @PostMapping("/masters/{id}/show")
    public AdminMasterDto show(@PathVariable Long id) {
        return adminService.setHidden(id, false);
    }
}
