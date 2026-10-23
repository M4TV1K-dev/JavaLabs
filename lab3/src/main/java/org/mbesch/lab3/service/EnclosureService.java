package org.mbesch.lab3.service;

import org.mbesch.lab3.dto.EnclosureRequest;
import org.mbesch.lab3.entity.Enclosure;
import org.mbesch.lab3.repository.EnclosureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnclosureService {
    private final EnclosureRepository repository;

    public EnclosureService(EnclosureRepository repository) {
        this.repository = repository;
    }

    public List<Enclosure> findAll() {
        return repository.findAll();
    }

    public Enclosure find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вольер с id=" + id + " не найден"));
    }

    public Enclosure create(EnclosureRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название вольера обязательно");
        }
        if (request.getAllowedAnimalTypes() == null || request.getAllowedAnimalTypes().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Список допустимых видов обязателен");
        }
        if (request.getCapacity() == null || request.getCapacity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вместимость вольера должна быть больше 0");
        }
        Enclosure enclosure = new Enclosure(request.getName(), request.getAllowedAnimalTypes(), request.getCapacity());
        return repository.save(enclosure);
    }

    public Enclosure patch(long id, EnclosureRequest request) {
        Enclosure enclosure = find(id);
        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название вольера не может быть пустым");
            }
            enclosure.setName(request.getName());
        }
        if (request.getAllowedAnimalTypes() != null) {
            if (request.getAllowedAnimalTypes().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Список допустимых видов не может быть пустым");
            }
            enclosure.setAllowedAnimalTypes(request.getAllowedAnimalTypes());
        }
        if (request.getCapacity() != null) {
            if (request.getCapacity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вместимость вольера должна быть больше 0");
            }
            enclosure.setCapacity(request.getCapacity());
        }
        return repository.save(enclosure);
    }

    public void delete(long id) {
        find(id);
        repository.deleteById(id);
    }
}
