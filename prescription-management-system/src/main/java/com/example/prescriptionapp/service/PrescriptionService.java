package com.example.prescriptionapp.service;

import com.example.prescriptionapp.model.Prescription;
import com.example.prescriptionapp.repository.DateCount;
import com.example.prescriptionapp.repository.PrescriptionRepository;
import com.example.prescriptionapp.service.interfaces.IPrescriptionService;
import com.example.prescriptionapp.web.SimplePage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PrescriptionService implements IPrescriptionService {
    private final PrescriptionRepository repository;

    @Autowired
    public PrescriptionService(PrescriptionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Prescription saveForUser(Prescription prescription, String username) {
        if (prescription == null) throw new IllegalArgumentException("prescription must not be null");
        if (prescription.getId() == null) {
            prescription.setCreatedBy(username);
            return repository.save(prescription);
        } else {
            Prescription existing = repository.findById(prescription.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + prescription.getId()));
            if (!username.equals(existing.getCreatedBy())) {
                throw new IllegalStateException("Not authorized to update this prescription");
            }
            prescription.setCreatedBy(existing.getCreatedBy());
            prescription.setCreatedAt(existing.getCreatedAt());
            return repository.save(prescription);
        }
    }

    @Override
    public Optional<Prescription> findByIdForUser(Long id, String username) {
        return repository.findById(id).filter(p -> username.equals(p.getCreatedBy()));
    }

    @Override
    public void deleteByIdForUser(Long id, String username) {
        Prescription p = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + id));
        if (!username.equals(p.getCreatedBy())) {
            throw new IllegalStateException("Not authorized to delete this prescription");
        }
        repository.deleteById(id);
    }

    @Override
    public SimplePage<Prescription> findByDateRangeForUser(String username, LocalDate start, LocalDate end, int page, int size) {
        if (start == null || end == null) throw new IllegalArgumentException("start and end dates must be provided");
        return repository.findByCreatedByAndPrescriptionDateBetween(username, start, end, page, size);
    }

    @Override
    public List<Prescription> findByDateRangeForUser(String username, LocalDate start, LocalDate end) {
        if (start == null || end == null) throw new IllegalArgumentException("start and end dates must be provided");
        return repository.findByCreatedByAndPrescriptionDateBetweenOrderByPrescriptionDateDesc(username, start, end);
    }

    @Override
    public SimplePage<Prescription> searchByPatientNameForUser(String username, String name, int page, int size) {
        return repository.findByCreatedByAndPatientNameContainingIgnoreCase(username, name == null ? "" : name, page, size);
    }

    @Override
    public long countByDateRangeForUser(String username, LocalDate start, LocalDate end) {
        if (start == null || end == null) throw new IllegalArgumentException("start and end dates must be provided");
        return repository.countByCreatedByAndPrescriptionDateBetween(username, start, end);
    }

    @Override
    public List<DateCount> dayWiseCountsForUser(String username, LocalDate start, LocalDate end) {
        if (start == null || end == null) throw new IllegalArgumentException("start and end dates must be provided");
        return repository.countByDateBetweenForUser(username, start, end);
    }
}
