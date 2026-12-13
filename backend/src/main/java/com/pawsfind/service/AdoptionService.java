package com.pawsfind.service;

import com.pawsfind.dto.AdoptionResponseDto;
import com.pawsfind.entity.Adoption;
import com.pawsfind.entity.Pet;
import com.pawsfind.repository.AdoptionRepository;
import com.pawsfind.repository.PetRepository;
import com.pawsfind.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdoptionService {

    @Autowired
    private AdoptionRepository adoptionRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserRepository userRepository;

    public Adoption apply(Adoption adoption) {
        if (adoption.getPetID() != null) {
            petRepository.findById(adoption.getPetID()).ifPresent(pet -> {
                if (adoption.getPetName() == null) adoption.setPetName(pet.getName());
                if (adoption.getShelterID() == null) adoption.setShelterID(pet.getShelterID());
            });
        }
        if (adoption.getAdopterID() != null && adoption.getAdopterEmail() == null) {
            userRepository.findById(adoption.getAdopterID()).ifPresent(u -> {
                adoption.setAdopterEmail(u.getEmail());
                if (adoption.getAdopterName() == null) adoption.setAdopterName(u.getName());
            });
        }
        return adoptionRepository.save(adoption);
    }

    public List<AdoptionResponseDto> getByAdopter(Long adopterId) {
        List<Adoption> adoptions = adoptionRepository.findByAdopterID(adopterId);
        List<AdoptionResponseDto> response = new ArrayList<>();
        for (Adoption ad : adoptions) {
            Pet pet = null;
            if (ad.getPetID() != null) {
                pet = petRepository.findById(ad.getPetID()).orElse(null);
            }
            response.add(new AdoptionResponseDto(ad, pet));
        }
        return response;
    }

    public List<AdoptionResponseDto> getByShelter(Long shelterId) {
        List<Adoption> adoptions = adoptionRepository.findByShelterID(shelterId);
        List<AdoptionResponseDto> response = new ArrayList<>();
        for (Adoption ad : adoptions) {
            Pet pet = null;
            if (ad.getPetID() != null) {
                pet = petRepository.findById(ad.getPetID()).orElse(null);
            }
            response.add(new AdoptionResponseDto(ad, pet));
        }
        return response;
    }

    @Transactional
    public Adoption updateStatus(Long id, String status) {
        Adoption ad = adoptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Adoption not found with ID: " + id));

        ad.setStatus(status);
        Adoption updated = adoptionRepository.save(ad);

        if ("Approved".equalsIgnoreCase(status) && ad.getPetID() != null) {
            // Mark pet as adopted
            petRepository.findById(ad.getPetID()).ifPresent(p -> {
                p.setStatus("Adopted");
                petRepository.save(p);
            });

            // Mark other pending requests for this pet as Rejected
            List<Adoption> others = adoptionRepository.findByPetIDAndStatusNot(ad.getPetID(), "Rejected");
            for (Adoption other : others) {
                if (!other.getId().equals(ad.getId())) {
                    other.setStatus("Rejected");
                    adoptionRepository.save(other);
                }
            }
        }

        return updated;
    }

    public void cancel(Long id) {
        adoptionRepository.deleteById(id);
    }
}
