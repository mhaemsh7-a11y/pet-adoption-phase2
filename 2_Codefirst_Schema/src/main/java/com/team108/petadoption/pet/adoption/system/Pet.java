package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pet")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "species", nullable = false, length = 50)
    private String species;

    @Column(name = "breed", length = 100)
    private String breed;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "health_status", nullable = false, length = 30)
    private String healthStatus = "unknown";

    @Column(name = "adoption_status", nullable = false, length = 20)
    private String adoptionStatus = "available";
    
    @OneToMany(mappedBy = "pet")
    private List<MedicalRecord> medicalRecords = new ArrayList<>();
    
    @OneToMany(mappedBy = "pet")
    private List<AdoptionApplication> adoptionApplications = new ArrayList<>();


    
    @ManyToMany(mappedBy = "caredPets")
    private Set<Staff> caretakers = new HashSet<>();
    
    public Pet() {}
    
    public List<AdoptionApplication> getAdoptionApplications() {
    return adoptionApplications;
}

    public void setAdoptionApplications(List<AdoptionApplication> adoptionApplications) {
        this.adoptionApplications = adoptionApplications;
    }
    
    public List<MedicalRecord> getMedicalRecords() {
        return medicalRecords;
    }

    public void setMedicalRecords(List<MedicalRecord> medicalRecords) {
        this.medicalRecords = medicalRecords;
    }
    
    public Pet(String name, String species) {
        this.name = name;
        this.species = species;
    }
    
    public void setCaretakers(Set<Staff> caretakers) {
        this.caretakers = caretakers;
    }
    
    public Set<Staff> getCaretakers() {
        return caretakers;}

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getAdoptionStatus() { return adoptionStatus; }
    public void setAdoptionStatus(String adoptionStatus) { this.adoptionStatus = adoptionStatus; }
}
