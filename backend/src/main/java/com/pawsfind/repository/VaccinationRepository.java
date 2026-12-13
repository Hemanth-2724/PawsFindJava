package com.pawsfind.repository;

import com.pawsfind.entity.Vaccination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {
    List<Vaccination> findByPetID(Long petID);
    List<Vaccination> findByPetIDIn(List<Long> petIDs);
}
