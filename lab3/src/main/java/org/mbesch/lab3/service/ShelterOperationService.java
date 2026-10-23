package org.mbesch.lab3.service;

import org.mbesch.lab3.entity.*;
import org.mbesch.lab3.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShelterOperationService {
    private final AnimalRepository animals;
    private final EnclosureRepository enclosures;
    private final UserRepository users;
    private final AdoptionApplicationRepository applications;
    private final AnimalHandoverRecordRepository records;

    public ShelterOperationService(
            AnimalRepository animals,
            EnclosureRepository enclosures,
            UserRepository users,
            AdoptionApplicationRepository applications,
            AnimalHandoverRecordRepository records) {
        this.animals = animals;
        this.enclosures = enclosures;
        this.users = users;
        this.applications = applications;
        this.records = records;
    }

    @Transactional
    public Animal assignEnclosure(Long animalId, Long enclosureId) {
        Animal animal = animals.findById(animalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + animalId + " не найдено"));
        Enclosure enclosure = enclosures.findById(enclosureId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вольер с id=" + enclosureId + " не найден"));

        if ("ADOPTED".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя заселить в вольер уже усыновленное животное");
        }
        if ("QUARANTINE".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Животное на карантине нельзя перевести в общий вольер");
        }
        if ("ADOPTION_IN_PROGRESS".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя переселить животное, по которому идет процесс усыновления");
        }
        if (enclosureId.equals(animal.getEnclosureId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Животное уже находится в этом вольере");
        }

        if (!isSpeciesAllowed(enclosure.getAllowedAnimalTypes(), animal.getSpecies())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Вольер '" + enclosure.getName() + "' не подходит для вида: " + animal.getSpecies());
        }

        long currentOccupants = animals.countByEnclosureId(enclosureId);
        if (currentOccupants >= enclosure.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Вольер заполнен: максимум " + enclosure.getCapacity());
        }

        animal.setEnclosureId(enclosureId);
        animal.setPlacementStatus("IN_SHELTER");
        return animals.save(animal);
    }

    @Transactional
    public AdoptionApplication submitApplication(Long animalId, Long applicantId) {
        if (!users.existsById(applicantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с id=" + applicantId + " не найден");
        }
        Animal animal = animals.findById(animalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + animalId + " не найдено"));

        if (!"IN_SHELTER".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Животное недоступно для усыновления (статус: " + animal.getPlacementStatus() + ")");
        }

        List<AdoptionApplication> existingApps = applications.findByAnimalId(animalId);
        for (AdoptionApplication app : existingApps) {
            boolean sameUser = applicantId.equals(app.getApplicantId());
            boolean activeStatus = "SUBMITTED".equalsIgnoreCase(app.getStatus())
                    || "APPROVED".equalsIgnoreCase(app.getStatus());
            if (sameUser && activeStatus) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "У заявителя уже есть активная заявка на это животное");
            }
        }

        animal.setPlacementStatus("ADOPTION_IN_PROGRESS");
        animals.save(animal);

        AdoptionApplication application = new AdoptionApplication(animalId, applicantId, "SUBMITTED", LocalDateTime.now());
        return applications.save(application);
    }

    @Transactional
    public AnimalHandoverRecord approveApplication(Long applicationId) {
        AdoptionApplication app = applications.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка с id=" + applicationId + " не найдена"));

        if (!"SUBMITTED".equalsIgnoreCase(app.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Одобрить можно только заявку в статусе SUBMITTED. Текущий статус: " + app.getStatus());
        }

        app.setStatus("APPROVED");
        applications.save(app);

        AnimalHandoverRecord record = new AnimalHandoverRecord(applicationId, LocalDateTime.now(), null, "PREPARED");
        return records.save(record);
    }

    @Transactional
    public AnimalHandoverRecord confirmHandover(Long recordId) {
        AnimalHandoverRecord record = records.findById(recordId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Акт передачи с id=" + recordId + " не найден"));

        if (!"PREPARED".equalsIgnoreCase(record.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Подтвердить можно только акт в статусе PREPARED. Текущий статус: " + record.getStatus());
        }

        AdoptionApplication app = applications.findById(record.getApplicationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка с id=" + record.getApplicationId() + " не найдена"));
        if (!"APPROVED".equalsIgnoreCase(app.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Связанная заявка должна быть в статусе APPROVED");
        }

        Animal animal = animals.findById(app.getAnimalId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + app.getAnimalId() + " не найдено"));

        record.setStatus("CONFIRMED");
        record.setConfirmationDate(LocalDateTime.now());
        records.save(record);

        app.setStatus("COMPLETED");
        applications.save(app);

        animal.setPlacementStatus("ADOPTED");
        animal.setEnclosureId(null);
        animals.save(animal);

        return record;
    }

    @Transactional
    public Animal quarantineAnimal(Long animalId) {
        Animal animal = animals.findById(animalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Животное с id=" + animalId + " не найдено"));

        if ("ADOPTED".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Усыновленное животное уже не находится в приюте");
        }
        if ("QUARANTINE".equalsIgnoreCase(animal.getPlacementStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Животное уже находится на карантине");
        }

        animal.setPlacementStatus("QUARANTINE");
        animal.setEnclosureId(null);
        animals.save(animal);

        List<AdoptionApplication> animalApps = applications.findByAnimalId(animalId);
        for (AdoptionApplication app : animalApps) {
            if ("SUBMITTED".equalsIgnoreCase(app.getStatus()) || "APPROVED".equalsIgnoreCase(app.getStatus())) {
                app.setStatus("REJECTED_QUARANTINE");
                applications.save(app);

                List<AnimalHandoverRecord> appRecords = records.findByApplicationId(app.getId());
                for (AnimalHandoverRecord record : appRecords) {
                    if ("PREPARED".equalsIgnoreCase(record.getStatus())) {
                        record.setStatus("CANCELLED");
                        records.save(record);
                    }
                }
            }
        }

        return animal;
    }

    private boolean isSpeciesAllowed(String allowedAnimalTypes, String species) {
        if (allowedAnimalTypes == null || species == null) {
            return false;
        }
        String[] types = allowedAnimalTypes.split(",");
        for (String type : types) {
            if (type.trim().equalsIgnoreCase(species.trim())) {
                return true;
            }
        }
        return false;
    }
}
