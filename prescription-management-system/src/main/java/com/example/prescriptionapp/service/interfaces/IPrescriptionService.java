package com.example.prescriptionapp.service.interfaces;

import com.example.prescriptionapp.model.Prescription;
import com.example.prescriptionapp.repository.DateCount;
import com.example.prescriptionapp.web.SimplePage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IPrescriptionService {
    Prescription saveForUser(Prescription prescription, String username);
    Optional<Prescription> findByIdForUser(Long id, String username);
    void deleteByIdForUser(Long id, String username);
    SimplePage<Prescription> findByDateRangeForUser(String username, LocalDate start, LocalDate end, int page, int size);
    List<Prescription> findByDateRangeForUser(String username, LocalDate start, LocalDate end);
    SimplePage<Prescription> searchByPatientNameForUser(String username, String name, int page, int size);
    long countByDateRangeForUser(String username, LocalDate start, LocalDate end);
    List<DateCount> dayWiseCountsForUser(String username, LocalDate start, LocalDate end);
}
