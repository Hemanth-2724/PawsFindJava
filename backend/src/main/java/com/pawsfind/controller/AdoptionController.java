package com.pawsfind.controller;

import com.pawsfind.dto.AdoptionResponseDto;
import com.pawsfind.entity.Adoption;
import com.pawsfind.service.AdoptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    @Autowired
    private AdoptionService adoptionService;

    @PostMapping
    public ResponseEntity<?> apply(@RequestBody Adoption adoption) {
        try {
            Adoption created = adoptionService.apply(adoption);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/adopter/{adopterId}")
    public ResponseEntity<List<AdoptionResponseDto>> getByAdopter(@PathVariable Long adopterId) {
        return ResponseEntity.ok(adoptionService.getByAdopter(adopterId));
    }

    @GetMapping("/shelter/{shelterId}")
    public ResponseEntity<List<AdoptionResponseDto>> getByShelter(@PathVariable Long shelterId) {
        return ResponseEntity.ok(adoptionService.getByShelter(shelterId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null || status.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Status is required"));
        }
        try {
            Adoption updated = adoptionService.updateStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        try {
            adoptionService.cancel(id);
            return ResponseEntity.ok(Map.of("message", "Adoption request cancelled successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
