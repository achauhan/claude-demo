package com.example.prescriptionapp.repository;

import com.example.prescriptionapp.model.Prescription;
import com.example.prescriptionapp.web.SimplePage;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryPrescriptionRepository implements PrescriptionRepository {
    private final Map<Long, Prescription> store = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public Prescription save(Prescription p) {
        if (p.getId() == null) {
            p.setId(idCounter.getAndIncrement());
            p.setCreatedAt(OffsetDateTime.now());
        }
        store.put(p.getId(), p);
        return p;
    }

    @Override
    public Optional<Prescription> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void deleteById(Long id) {
        if (!store.containsKey(id)) {
            throw new IllegalArgumentException("Prescription not found with id: " + id);
        }
        store.remove(id);
    }

    @Override
    public SimplePage<Prescription> findByCreatedByAndPrescriptionDateBetween(
            String createdBy, LocalDate start, LocalDate end, int page, int size) {
        List<Prescription> filtered = store.values().stream()
                .filter(p -> createdBy.equals(p.getCreatedBy()))
                .filter(p -> !p.getPrescriptionDate().isBefore(start) && !p.getPrescriptionDate().isAfter(end))
                .sorted(Comparator.comparing(Prescription::getPrescriptionDate).reversed())
                .collect(Collectors.toList());
        return paginate(filtered, page, size);
    }

    @Override
    public List<Prescription> findByCreatedByAndPrescriptionDateBetweenOrderByPrescriptionDateDesc(
            String createdBy, LocalDate start, LocalDate end) {
        return store.values().stream()
                .filter(p -> createdBy.equals(p.getCreatedBy()))
                .filter(p -> !p.getPrescriptionDate().isBefore(start) && !p.getPrescriptionDate().isAfter(end))
                .sorted(Comparator.comparing(Prescription::getPrescriptionDate).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public long countByCreatedByAndPrescriptionDateBetween(String createdBy, LocalDate start, LocalDate end) {
        return store.values().stream()
                .filter(p -> createdBy.equals(p.getCreatedBy()))
                .filter(p -> !p.getPrescriptionDate().isBefore(start) && !p.getPrescriptionDate().isAfter(end))
                .count();
    }

    @Override
    public SimplePage<Prescription> findByCreatedByAndPatientNameContainingIgnoreCase(
            String createdBy, String name, int page, int size) {
        String lower = name == null ? "" : name.toLowerCase();
        List<Prescription> filtered = store.values().stream()
                .filter(p -> createdBy.equals(p.getCreatedBy()))
                .filter(p -> p.getPatientName() != null && p.getPatientName().toLowerCase().contains(lower))
                .sorted(Comparator.comparing(Prescription::getPrescriptionDate).reversed())
                .collect(Collectors.toList());
        return paginate(filtered, page, size);
    }

    @Override
    public List<DateCount> countByDateBetweenForUser(String createdBy, LocalDate start, LocalDate end) {
        Map<LocalDate, Long> counts = store.values().stream()
                .filter(p -> createdBy.equals(p.getCreatedBy()))
                .filter(p -> !p.getPrescriptionDate().isBefore(start) && !p.getPrescriptionDate().isAfter(end))
                .collect(Collectors.groupingBy(Prescription::getPrescriptionDate, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new DateCount() {
                    @Override public LocalDate getDate() { return e.getKey(); }
                    @Override public Long getCnt() { return e.getValue(); }
                })
                .collect(Collectors.toList());
    }

    private SimplePage<Prescription> paginate(List<Prescription> all, int page, int size) {
        int safeSize = Math.max(size, 1);
        int safePage = Math.max(page, 0);
        int from = safePage * safeSize;
        int to = Math.min(from + safeSize, all.size());
        List<Prescription> slice = from >= all.size() ? Collections.emptyList() : all.subList(from, to);
        return new SimplePage<>(slice, safePage, safeSize, all.size());
    }
}
