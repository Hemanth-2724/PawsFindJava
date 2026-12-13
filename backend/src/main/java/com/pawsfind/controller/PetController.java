package com.pawsfind.controller;

import com.pawsfind.dto.PetResponseDto;
import com.pawsfind.entity.Pet;
import com.pawsfind.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    public ResponseEntity<List<Pet>> getAllPets(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(petService.getAllPets(species, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPetById(@PathVariable Long id) {
        try {
            PetResponseDto petDetails = petService.getPetDetails(id);
            // Flatten slightly so pet properties are at root for frontend convenience
            Map<String, Object> map = new java.util.HashMap<>();
            Pet p = petDetails.getPet();
            map.put("id", p.getId());
            map.put("name", p.getName());
            map.put("species", p.getSpecies());
            map.put("breed", p.getBreed());
            map.put("age", p.getAge());
            map.put("weight", p.getWeight());
            map.put("gender", p.getGender());
            map.put("description", p.getDescription());
            map.put("photoURL", p.getPhotoURL());
            map.put("status", p.getStatus());
            map.put("shelterID", p.getShelterID());
            map.put("shelterName", p.getShelterName());
            map.put("shelterCity", p.getShelterCity());
            map.put("shelterOwnerName", p.getShelterOwnerName());
            map.put("createdAt", p.getCreatedAt());
            map.put("shelter", petDetails.getShelter());
            map.put("vaccinations", petDetails.getVaccinations());
            map.put("medicalHistory", petDetails.getMedicalHistory());
            return ResponseEntity.ok(map);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/shelter/{shelterId}")
    public ResponseEntity<List<Pet>> getPetsByShelter(@PathVariable Long shelterId) {
        return ResponseEntity.ok(petService.getPetsByShelter(shelterId));
    }

    @PostMapping
    public ResponseEntity<Pet> createPet(@RequestBody Pet pet) {
        return ResponseEntity.ok(petService.createPet(pet));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable Long id, @RequestBody Pet pet) {
        return ResponseEntity.ok(petService.updatePet(id, pet));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePet(@PathVariable Long id) {
        try {
            petService.deletePet(id);
            return ResponseEntity.ok(Map.of("message", "Pet deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
