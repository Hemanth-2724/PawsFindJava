package com.pawsfind.repository;

import com.pawsfind.entity.Adoption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdoptionRepository extends JpaRepository<Adoption, Long> {
    List<Adoption> findByAdopterID(Long adopterID);
    List<Adoption> findByShelterID(Long shelterID);
    List<Adoption> findByPetID(Long petID);
    List<Adoption> findByPetIDAndStatusNot(Long petID, String status);
}
