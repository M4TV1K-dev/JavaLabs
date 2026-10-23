package org.mbesch.lab3.service;

import org.mbesch.lab3.dto.ApplicationRequest;
import org.mbesch.lab3.entity.AdoptionApplication;
import org.mbesch.lab3.repository.AdoptionApplicationRepository;
import org.mbesch.lab3.repository.AnimalRepository;
import org.mbesch.lab3.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdoptionApplicationService {
    private final AdoptionApplicationRepository repository;
    private final AnimalRepository animals;
    private final UserRepository users;

    public AdoptionApplicationService(
            AdoptionApplicationRepository repository,
            AnimalRepository animals,
            UserRepository users) {
        this.repository = repository;
        this.animals = animals;
        this.users = users;
    }

    public List<AdoptionApplication> findAll() {
        return repository.findAll();
    }

    public AdoptionApplication find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка с id=" + id + " не найдена"));
    }

    public AdoptionApplication create(ApplicationRequest request) {
        if (request.getAnimalId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "animalId обязателен");
        }
        if (request.getApplicantId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "applicantId обязателен");
        }
        if (!animals.existsById(request.getAnimalId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + request.getAnimalId() + " не найдено");
        }
        if (!users.existsById(request.getApplicantId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с id=" + request.getApplicantId() + " не найден");
        }
        String status = request.getStatus() == null || request.getStatus().isBlank() ? "SUBMITTED" : request.getStatus();
        AdoptionApplication app = new AdoptionApplication(request.getAnimalId(), request.getApplicantId(), status, LocalDateTime.now());
        return repository.save(app);
    }

    public AdoptionApplication patch(long id, ApplicationRequest request) {
        AdoptionApplication app = find(id);
        if (request.getAnimalId() != null) {
            if (!animals.existsById(request.getAnimalId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + request.getAnimalId() + " не найдено");
            }
            app.setAnimalId(request.getAnimalId());
        }
        if (request.getApplicantId() != null) {
            if (!users.existsById(request.getApplicantId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с id=" + request.getApplicantId() + " не найден");
            }
            app.setApplicantId(request.getApplicantId());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            app.setStatus(request.getStatus());
        }
        return repository.save(app);
    }

    public void delete(long id) {
        find(id);
        repository.deleteById(id);
    }
}
