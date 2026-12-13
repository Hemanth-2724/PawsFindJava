package com.pawsfind.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "vaccination")
public class Vaccination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pet_id", nullable = false)
    private Long petID;

    @Column(name = "vaccin_type", nullable = false)
    private String vaccinType;

    private LocalDate date;

    public Vaccination() {}

    public Vaccination(Long petID, String vaccinType, LocalDate date) {
        this.petID = petID;
        this.vaccinType = vaccinType;
        this.date = date;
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

    public String getVaccinType() {
        return vaccinType;
    }

    public void setVaccinType(String vaccinType) {
        this.vaccinType = vaccinType;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
