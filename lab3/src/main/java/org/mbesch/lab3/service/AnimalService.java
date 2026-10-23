package org.mbesch.lab3.service;

import org.mbesch.lab3.dto.AnimalRequest;
import org.mbesch.lab3.entity.Animal;
import org.mbesch.lab3.repository.AnimalRepository;
import org.mbesch.lab3.repository.EnclosureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnimalService {
    private final AnimalRepository repository;
    private final EnclosureRepository enclosures;

    public AnimalService(AnimalRepository repository, EnclosureRepository enclosures) {
        this.repository = repository;
        this.enclosures = enclosures;
    }

    public List<Animal> findAll() {
        return repository.findAll();
    }

    public Animal find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + id + " не найдено"));
    }

    public Animal create(AnimalRequest request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getSpecies() == null || request.getSpecies().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Кличка и вид животного обязательны");
        }
        int age = request.getAge() == null ? 0 : request.getAge();
        if (age < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Возраст не может быть отрицательным");
        }
        if (request.getEnclosureId() != null && !enclosures.existsById(request.getEnclosureId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Вольер с id=" + request.getEnclosureId() + " не найден");
        }
        String status = request.getPlacementStatus() == null || request.getPlacementStatus().isBlank()
                ? "IN_SHELTER"
                : request.getPlacementStatus();
        Animal animal = new Animal(request.getName(), request.getSpecies(), age, status, request.getEnclosureId());
        return repository.save(animal);
    }

    public Animal patch(long id, AnimalRequest request) {
        Animal animal = find(id);
        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Кличка не может быть пустой");
            }
            animal.setName(request.getName());
        }
        if (request.getSpecies() != null) {
            if (request.getSpecies().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вид животного не может быть пустым");
            }
            animal.setSpecies(request.getSpecies());
        }
        if (request.getAge() != null) {
            if (request.getAge() < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Возраст не может быть отрицательным");
            }
            animal.setAge(request.getAge());
        }
        if (request.getPlacementStatus() != null && !request.getPlacementStatus().isBlank()) {
            animal.setPlacementStatus(request.getPlacementStatus());
        }
        if (request.getEnclosureId() != null) {
            if (!enclosures.existsById(request.getEnclosureId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Вольер с id=" + request.getEnclosureId() + " не найден");
            }
            animal.setEnclosureId(request.getEnclosureId());
        }
        return repository.save(animal);
    }

    public void delete(long id) {
        find(id);
        repository.deleteById(id);
    }
}
