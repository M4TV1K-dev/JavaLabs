package org.mbesch.lab3.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "animal_handover_records")
public class AnimalHandoverRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "preparation_date")
    private LocalDateTime preparationDate;

    @Column(name = "confirmation_date")
    private LocalDateTime confirmationDate;

    @Column(nullable = false, length = 50)
    private String status;

    public AnimalHandoverRecord() {
    }

    public AnimalHandoverRecord(Long applicationId, LocalDateTime preparationDate, LocalDateTime confirmationDate, String status) {
        this.applicationId = applicationId;
        this.preparationDate = preparationDate;
        this.confirmationDate = confirmationDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public LocalDateTime getPreparationDate() {
        return preparationDate;
    }

    public void setPreparationDate(LocalDateTime preparationDate) {
        this.preparationDate = preparationDate;
    }

    public LocalDateTime getConfirmationDate() {
        return confirmationDate;
    }

    public void setConfirmationDate(LocalDateTime confirmationDate) {
        this.confirmationDate = confirmationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
