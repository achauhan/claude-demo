package com.example.prescriptionapp.api;

import com.example.prescriptionapp.model.Prescription;
import com.example.prescriptionapp.service.interfaces.IPrescriptionService;
import com.example.prescriptionapp.web.SimplePage;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionApiController {
    private final IPrescriptionService prescriptionService;

    @Autowired
    public PrescriptionApiController(IPrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public SimplePage<Prescription> getPrescriptions(
            HttpSession session,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String username = (String) session.getAttribute("username");
        if (username == null) throw new RuntimeException("User not authenticated");
        if (startDate == null || endDate == null) {
            YearMonth currentMonth = YearMonth.now();
            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();
        }
        return prescriptionService.findByDateRangeForUser(username, startDate, endDate, page, size);
    }
}
