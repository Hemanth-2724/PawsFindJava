package com.pawsfind.dto;

import com.pawsfind.entity.Adoption;
import com.pawsfind.entity.Pet;

public class AdoptionResponseDto {
    private Long id;
    private Long petID;
    private String petName;
    private Long adopterID;
    private String adopterName;
    private String adopterEmail;
    private Long shelterID;
    private String status;
    private Object date;
    private Pet pet;

    public AdoptionResponseDto() {}

    public AdoptionResponseDto(Adoption adoption, Pet pet) {
        this.id = adoption.getId();
        this.petID = adoption.getPetID();
        this.petName = adoption.getPetName();
        this.adopterID = adoption.getAdopterID();
        this.adopterName = adoption.getAdopterName();
        this.adopterEmail = adoption.getAdopterEmail();
        this.shelterID = adoption.getShelterID();
        this.status = adoption.getStatus();
        this.date = adoption.getDate();
        this.pet = pet;
    }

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

    public Object getDate() {
        return date;
    }

    public void setDate(Object date) {
        this.date = date;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }
}
