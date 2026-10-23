package org.mbesch.lab3.repository;

import org.mbesch.lab3.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {
    long countByEnclosureId(Long enclosureId);
}
