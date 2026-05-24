
package com.clinic.service;

import com.clinic.entity.QueueEntry;
import com.clinic.repository.QueueRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueueService {

    private final QueueRepository repository;
    public QueueService(QueueRepository repository) {
        this.repository = repository;
    }

    public QueueEntry joinQueue(String patientName, String patientPhone, String patientCity,String patientCategory,String patientDescription) {
        validateJoinPayload(patientName, patientPhone, patientCity);

        int token = repository.findAll().size() + 1;

        QueueEntry entry = new QueueEntry();
        entry.setTokenNumber(token);
        entry.setPatientName(patientName.trim());
        entry.setPatientPhone(normalizePhone(patientPhone));
        entry.setPatientCity(patientCity.trim());
        entry.setPatientCategory(patientCategory.trim());
        entry.setPatientDescription(patientDescription);
        if(repository.count() == 0) {
        entry.setStatus("READY");
        }else{
            entry.setStatus("WAITING");
        }
        return repository.save(entry);
    }

    private void validateJoinPayload(String patientName, String patientPhone, String patientCity) {
        if (patientName == null || patientName.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name is required");
        }
        if (patientName.trim().length() < 2) {
            throw new IllegalArgumentException("Patient name is too short");
        }
        if (!patientName.trim().matches("^[a-zA-Z ]+$")) {
            throw new IllegalArgumentException("Patient name can contain only letters and spaces");
        }

        if (patientPhone == null || patientPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        String normalized = normalizePhone(patientPhone);
        if (!normalized.matches("^\\d{10,15}$")) {
            throw new IllegalArgumentException("Phone number must be 10 to 15 digits");
        }

        if (patientCity == null || patientCity.trim().isEmpty()) {
            throw new IllegalArgumentException("City is required");
        }
        if (patientCity.trim().length() < 2) {
            throw new IllegalArgumentException("City is too short");
        }
    }

    private String normalizePhone(String phone) {
        // Remove spaces, dashes, parentheses. If starts with +, drop it.
        String p = phone.trim().replaceAll("[\\s\\-\\(\\)]", "");
        if (p.startsWith("+")) {
            p = p.substring(1);
        }
        return p.replaceAll("\\D", "");
    }

    public List<QueueEntry> getQueue() {
        return repository.findAll();
    }

   public void nextPatient() {
    List<QueueEntry> queue = repository.findAll();

    QueueEntry completed = null;
    QueueEntry ready = null;

    boolean foundCompleted = false;

    for (QueueEntry q : queue) {
        if (!foundCompleted && "READY".equals(q.getStatus())) {
            // First Ready becomes COMPLETED
            q.setStatus("COMPLETED");
            repository.save(q);
            completed = q;
            foundCompleted = true;
        } else if (ready == null && "WAITING".equals(q.getStatus())) {
            // Next waiting becomes READY
            q.setStatus("READY");
            repository.save(q);
            ready = q;
            break;
        } 
    }

    if (completed == null) return;
}
}

