package com.pawsfind.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "medicalhistory")
public class MedicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pet_id", nullable = false)
    private Long petID;

    @Column(name = "medical_condition", nullable = false)
    private String medicalCondition;

    private String treatment;

    public MedicalHistory() {}

    public MedicalHistory(Long petID, String medicalCondition, String treatment) {
        this.petID = petID;
        this.medicalCondition = medicalCondition;
        this.treatment = treatment;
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

    public String getMedicalCondition() {
        return medicalCondition;
    }

    public void setMedicalCondition(String medicalCondition) {
        this.medicalCondition = medicalCondition;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }
}
