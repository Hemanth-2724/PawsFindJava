package com.pawsfind.dto;

import com.pawsfind.entity.MedicalHistory;
import com.pawsfind.entity.Pet;
import com.pawsfind.entity.Vaccination;

import java.util.List;

public class PetResponseDto {
    private Pet pet;
    private Object shelter;
    private List<Vaccination> vaccinations;
    private List<MedicalHistory> medicalHistory;

    public PetResponseDto() {}

    public PetResponseDto(Pet pet, Object shelter, List<Vaccination> vaccinations, List<MedicalHistory> medicalHistory) {
        this.pet = pet;
        this.shelter = shelter;
        this.vaccinations = vaccinations;
        this.medicalHistory = medicalHistory;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Object getShelter() {
        return shelter;
    }

    public void setShelter(Object shelter) {
        this.shelter = shelter;
    }

    public List<Vaccination> getVaccinations() {
        return vaccinations;
    }

    public void setVaccinations(List<Vaccination> vaccinations) {
        this.vaccinations = vaccinations;
    }

    public List<MedicalHistory> getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(List<MedicalHistory> medicalHistory) {
        this.medicalHistory = medicalHistory;
    }
}
