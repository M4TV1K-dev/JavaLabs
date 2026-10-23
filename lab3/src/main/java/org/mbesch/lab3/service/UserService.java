package org.mbesch.lab3.service;

import org.mbesch.lab3.dto.UserRequest;
import org.mbesch.lab3.entity.User;
import org.mbesch.lab3.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public User find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с id=" + id + " не найден"));
    }

    public User create(UserRequest request) {
        validate(request.getName(), request.getEmail());
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пользователь с таким email уже существует");
        }
        String role = request.getRole() == null || request.getRole().isBlank() ? "ADOPTER" : request.getRole();
        User user = new User(request.getName(), request.getEmail(), request.getPhone(), role, LocalDateTime.now());
        return repository.save(user);
    }

    public User patch(long id, UserRequest request) {
        User user = find(id);
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null) {
            Optional<User> existing = repository.findByEmail(request.getEmail());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пользователь с таким email уже существует");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(request.getRole());
        }
        validate(user.getName(), user.getEmail());
        return repository.save(user);
    }

    public void delete(long id) {
        find(id);
        repository.deleteById(id);
    }

    private void validate(String name, String email) {
        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Имя и email обязательны");
        }
    }
}
