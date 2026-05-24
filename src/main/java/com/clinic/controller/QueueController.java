
package com.clinic.controller;

import com.clinic.entity.QueueEntry;
import com.clinic.service.QueueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/queue")
@CrossOrigin("*")
public class QueueController {

    private final QueueService service;

    public QueueController(QueueService service) {
        this.service = service;
    }

    // Patient join: send { "patientName": "John", "patientPhone": "...", "patientCity": "..." }
    @PostMapping("/join")
    public QueueEntry joinQueue(@RequestBody Map<String, String> body) {
        String patientName = body.get("patientName");
        String patientPhone = body.get("patientPhone");
        String patientCity = body.get("patientCity");
        String patientCategory = body.get("patientCategory");
        String patientDescription = body.get("patientDescription");

        try {
            return service.joinQueue(patientName, patientPhone, patientCity,patientCategory,patientDescription);
        } catch (IllegalArgumentException ex) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    ex.getMessage(),
                    ex
            );
        }
    }


    @GetMapping
    public List<QueueEntry> getQueue() {
        return service.getQueue();
    }

    @PostMapping("/next")
    public void nextPatient() {
        service.nextPatient();
    }
}
