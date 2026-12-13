package com.pawsfind.controller;

import com.pawsfind.entity.Shelter;
import com.pawsfind.repository.ShelterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shelters")
public class ShelterController {

    @Autowired
    private ShelterRepository shelterRepository;

    // match /shelters/{uid} { allow read: if true; }
    @GetMapping("/{id}")
    public ResponseEntity<?> getShelterById(@PathVariable Long id) {
        return shelterRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
