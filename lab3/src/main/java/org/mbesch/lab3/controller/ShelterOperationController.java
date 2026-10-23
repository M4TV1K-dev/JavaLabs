package org.mbesch.lab3.controller;

import org.mbesch.lab3.entity.AdoptionApplication;
import org.mbesch.lab3.entity.Animal;
import org.mbesch.lab3.entity.AnimalHandoverRecord;
import org.mbesch.lab3.service.ShelterOperationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operations")
public class ShelterOperationController {
    private final ShelterOperationService operations;

    public ShelterOperationController(ShelterOperationService operations) {
        this.operations = operations;
    }

    @PostMapping("/assign-enclosure/{animalId}/{enclosureId}")
    public ResponseEntity<Animal> assignEnclosure(
            @PathVariable Long animalId,
            @PathVariable Long enclosureId) {
        return ResponseEntity.ok(operations.assignEnclosure(animalId, enclosureId));
    }

    @PostMapping("/submit-application/{animalId}/{applicantId}")
    public ResponseEntity<AdoptionApplication> submitApplication(
            @PathVariable Long animalId,
            @PathVariable Long applicantId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(operations.submitApplication(animalId, applicantId));
    }

    @PostMapping("/approve-application/{applicationId}")
    public ResponseEntity<AnimalHandoverRecord> approveApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(operations.approveApplication(applicationId));
    }

    @PostMapping("/confirm-handover/{recordId}")
    public ResponseEntity<AnimalHandoverRecord> confirmHandover(
            @PathVariable Long recordId) {
        return ResponseEntity.ok(operations.confirmHandover(recordId));
    }

    @PostMapping("/quarantine-animal/{animalId}")
    public ResponseEntity<Animal> quarantineAnimal(
            @PathVariable Long animalId) {
        return ResponseEntity.ok(operations.quarantineAnimal(animalId));
    }
}
