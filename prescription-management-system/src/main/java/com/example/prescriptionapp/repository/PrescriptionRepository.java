package com.example.prescriptionapp.repository;

import com.example.prescriptionapp.model.Prescription;
import com.example.prescriptionapp.web.SimplePage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository {
    Prescription save(Prescription prescription);
    Optional<Prescription> findById(Long id);
    void deleteById(Long id);
    SimplePage<Prescription> findByCreatedByAndPrescriptionDateBetween(
            String createdBy, LocalDate start, LocalDate end, int page, int size);
    List<Prescription> findByCreatedByAndPrescriptionDateBetweenOrderByPrescriptionDateDesc(
            String createdBy, LocalDate start, LocalDate end);
    long countByCreatedByAndPrescriptionDateBetween(String createdBy, LocalDate start, LocalDate end);
    SimplePage<Prescription> findByCreatedByAndPatientNameContainingIgnoreCase(
            String createdBy, String name, int page, int size);
    List<DateCount> countByDateBetweenForUser(String createdBy, LocalDate start, LocalDate end);
}
