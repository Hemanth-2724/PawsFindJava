package com.pawsfind.controller;

import com.pawsfind.entity.Adopter;
import com.pawsfind.repository.AdopterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adopters")
public class AdopterController {

    @Autowired
    private AdopterRepository adopterRepository;

    // match /adopters/{uid} { allow read: if request.auth != null; }
    @GetMapping("/{id}")
    public ResponseEntity<?> getAdopterById(@PathVariable Long id) {
        return adopterRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
