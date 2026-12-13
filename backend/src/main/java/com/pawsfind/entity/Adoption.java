package com.pawsfind.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "adoptions")
public class Adoption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pet_id", nullable = false)
    private Long petID;

    @Column(name = "pet_name")
    private String petName;

    @Column(name = "adopter_id", nullable = false)
    private Long adopterID;

    @Column(name = "adopter_name")
    private String adopterName;

    @Column(name = "adopter_email")
    private String adopterEmail;

    @Column(name = "shelter_id")
    private Long shelterID;

    @Column(nullable = false)
    private String status = "Pending"; // "Pending", "Approved", "Rejected"

    private LocalDateTime date = LocalDateTime.now();

    public Adoption() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPetID() {
        return petID;
    }

    public void setPetID(Long petID) {
        this.petID = petID;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public Long getAdopterID() {
        return adopterID;
    }

    public void setAdopterID(Long adopterID) {
        this.adopterID = adopterID;
    }

    public String getAdopterName() {
        return adopterName;
    }

    public void setAdopterName(String adopterName) {
        this.adopterName = adopterName;
    }

    public String getAdopterEmail() {
        return adopterEmail;
    }

    public void setAdopterEmail(String adopterEmail) {
        this.adopterEmail = adopterEmail;
    }

    public Long getShelterID() {
        return shelterID;
    }

    public void setShelterID(Long shelterID) {
        this.shelterID = shelterID;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
