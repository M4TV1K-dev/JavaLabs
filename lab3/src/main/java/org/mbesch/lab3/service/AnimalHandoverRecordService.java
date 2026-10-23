package org.mbesch.lab3.service;

import org.mbesch.lab3.dto.HandoverRecordRequest;
import org.mbesch.lab3.entity.AnimalHandoverRecord;
import org.mbesch.lab3.repository.AdoptionApplicationRepository;
import org.mbesch.lab3.repository.AnimalHandoverRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnimalHandoverRecordService {
    private final AnimalHandoverRecordRepository repository;
    private final AdoptionApplicationRepository applications;

    public AnimalHandoverRecordService(
            AnimalHandoverRecordRepository repository,
            AdoptionApplicationRepository applications) {
        this.repository = repository;
        this.applications = applications;
    }

    public List<AnimalHandoverRecord> findAll() {
        return repository.findAll();
    }

    public AnimalHandoverRecord find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акт передачи с id=" + id + " не найден"));
    }

    public AnimalHandoverRecord create(HandoverRecordRequest request) {
        if (request.getApplicationId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "applicationId обязателен");
        }
        if (!applications.existsById(request.getApplicationId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка с id=" + request.getApplicationId() + " не найдена");
        }
        String status = request.getStatus() == null || request.getStatus().isBlank() ? "PREPARED" : request.getStatus();
        AnimalHandoverRecord record = new AnimalHandoverRecord(request.getApplicationId(), LocalDateTime.now(), null, status);
        return repository.save(record);
    }

    public AnimalHandoverRecord patch(long id, HandoverRecordRequest request) {
        AnimalHandoverRecord record = find(id);
        if (request.getApplicationId() != null) {
            if (!applications.existsById(request.getApplicationId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка с id=" + request.getApplicationId() + " не найдена");
            }
            record.setApplicationId(request.getApplicationId());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            record.setStatus(request.getStatus());
            if ("CONFIRMED".equalsIgnoreCase(request.getStatus()) && record.getConfirmationDate() == null) {
                record.setConfirmationDate(LocalDateTime.now());
            }
        }
        return repository.save(record);
    }

    public void delete(long id) {
        find(id);
        repository.deleteById(id);
    }
}
