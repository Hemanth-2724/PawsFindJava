package com.pawsfind.repository;

import com.pawsfind.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByShelterID(Long shelterID);
    List<Pet> findByStatus(String status);
    List<Pet> findBySpeciesIgnoreCase(String species);
}
