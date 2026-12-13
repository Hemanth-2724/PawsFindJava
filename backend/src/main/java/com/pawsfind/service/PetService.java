package com.pawsfind.service;

import com.pawsfind.dto.PetResponseDto;
import com.pawsfind.entity.*;
import com.pawsfind.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicalHistoryRepository medicalHistoryRepository;

    @Autowired
    private VaccinationRepository vaccinationRepository;

    @Autowired
    private AdoptionRepository adoptionRepository;

    public List<Pet> getAllPets(String species, String search) {
        List<Pet> pets = petRepository.findAll();
        if (species != null && !species.trim().isEmpty() && !species.equalsIgnoreCase("All")) {
            pets = pets.stream()
                    .filter(p -> p.getSpecies() != null && p.getSpecies().equalsIgnoreCase(species))
                    .collect(Collectors.toList());
        }
        if (search != null && !search.trim().isEmpty()) {
            String q = search.toLowerCase();
            pets = pets.stream()
                    .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(q)) ||
                                 (p.getBreed() != null && p.getBreed().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }
        return pets;
    }

    public PetResponseDto getPetDetails(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet not found with ID: " + id));

        Object shelter = null;
        if (pet.getShelterID() != null) {
            shelter = shelterRepository.findById(pet.getShelterID())
                    .map(Object.class::cast)
                    .orElseGet(() -> userRepository.findById(pet.getShelterID()).orElse(null));
        }

        List<Vaccination> vaccinations = vaccinationRepository.findByPetID(id);
        List<MedicalHistory> medicalHistory = medicalHistoryRepository.findByPetID(id);

        return new PetResponseDto(pet, shelter, vaccinations, medicalHistory);
    }

    public List<Pet> getPetsByShelter(Long shelterId) {
        List<Pet> pets = petRepository.findByShelterID(shelterId);
        if (pets.isEmpty()) {
            return pets;
        }
        List<Long> petIds = pets.stream().map(Pet::getId).collect(Collectors.toList());
        Map<Long, List<Vaccination>> vaccinationsByPet = vaccinationRepository.findByPetIDIn(petIds)
                .stream()
                .collect(Collectors.groupingBy(Vaccination::getPetID));
        for (Pet pet : pets) {
            pet.setVaccinations(vaccinationsByPet.getOrDefault(pet.getId(), Collections.emptyList()));
        }
        return pets;
    }

    @Transactional
    public Pet createPet(Pet pet) {
        if (pet.getShelterID() != null) {
            shelterRepository.findById(pet.getShelterID()).ifPresent(sh -> {
                if (pet.getShelterName() == null || pet.getShelterName().isEmpty()) {
                    pet.setShelterName(sh.getName());
                }
                if (pet.getShelterCity() == null || pet.getShelterCity().isEmpty()) {
                    pet.setShelterCity(sh.getCity());
                }
                if (pet.getShelterOwnerName() == null || pet.getShelterOwnerName().isEmpty()) {
                    pet.setShelterOwnerName(sh.getOwnerName());
                }
            });
        }
        List<Vaccination> incomingVaccinations = pet.getVaccinations();
        Pet savedPet = petRepository.save(pet);
        if (incomingVaccinations != null) {
            savedPet.setVaccinations(saveVaccinations(savedPet.getId(), incomingVaccinations));
        } else {
            savedPet.setVaccinations(Collections.emptyList());
        }
        return savedPet;
    }

    @Transactional
    public Pet updatePet(Long id, Pet details) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pet not found with ID: " + id));

        if (details.getName() != null) pet.setName(details.getName());
        if (details.getSpecies() != null) pet.setSpecies(details.getSpecies());
        if (details.getBreed() != null) pet.setBreed(details.getBreed());
        if (details.getAge() != null) pet.setAge(details.getAge());
        if (details.getWeight() != null) pet.setWeight(details.getWeight());
        if (details.getGender() != null) pet.setGender(details.getGender());
        if (details.getDescription() != null) pet.setDescription(details.getDescription());
        if (details.getPhotoURL() != null) pet.setPhotoURL(details.getPhotoURL());
        if (details.getStatus() != null) pet.setStatus(details.getStatus());

        Pet savedPet = petRepository.save(pet);
        if (details.getVaccinations() != null) {
            vaccinationRepository.deleteAll(vaccinationRepository.findByPetID(id));
            savedPet.setVaccinations(saveVaccinations(id, details.getVaccinations()));
        } else {
            savedPet.setVaccinations(vaccinationRepository.findByPetID(id));
        }
        return savedPet;
    }

    private List<Vaccination> saveVaccinations(Long petId, List<Vaccination> vaccinations) {
        List<Vaccination> toSave = vaccinations.stream()
                .filter(v -> v != null && v.getVaccinType() != null && !v.getVaccinType().trim().isEmpty())
                .map(v -> new Vaccination(petId, v.getVaccinType().trim(), v.getDate()))
                .collect(Collectors.toList());
        if (toSave.isEmpty()) {
            return Collections.emptyList();
        }
        return vaccinationRepository.saveAll(toSave);
    }

    @Transactional
    public void deletePet(Long id) {
        List<Adoption> adoptions = adoptionRepository.findByPetID(id);
        adoptionRepository.deleteAll(adoptions);
        vaccinationRepository.deleteAll(vaccinationRepository.findByPetID(id));
        medicalHistoryRepository.deleteAll(medicalHistoryRepository.findByPetID(id));
        petRepository.deleteById(id);
    }
}
