package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "medical_record")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(name = "checkup_date", nullable = false)
    private LocalDate checkupDate;

    @Column(name = "diagnosis", nullable = false)
    private String diagnosis;

    @ElementCollection
    @CollectionTable(
            name = "medical_record_vaccine",
            joinColumns = @JoinColumn(name = "record_id")
    )
    @Column(name = "vaccine_name", length = 120, nullable = false)
    private Set<String> vaccines = new HashSet<>();
    public MedicalRecord() {
    }
    public Long getRecordId() {
        return recordId;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public LocalDate getCheckupDate() {
        return checkupDate;
    }

    public void setCheckupDate(LocalDate checkupDate) {
        this.checkupDate = checkupDate;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Set<String> getVaccines() {
        return vaccines;
    }

    public void setVaccines(Set<String> vaccines) {
        this.vaccines = vaccines;
    }
}

