package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class DataSeeder {

    public static void main(String[] args) {
        char[] password = requestPassword();
        if (password == null || password.length == 0) {
            System.err.println("No password entered; seeding was not attempted.");
            System.exit(2);
        }

        EntityManagerFactory emf = null;
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("jakarta.persistence.jdbc.password", new String(password));
            emf = JpaUtil.createEntityManagerFactory(properties);
            seed(emf);
            System.out.println("Database seeding completed successfully.");
        } catch (RuntimeException e) {
            System.err.println("Database seeding failed.");
            e.printStackTrace();
            System.exit(1);
        } finally {
            Arrays.fill(password, (char) 0);
            if (emf != null) {
                emf.close();
            }
        }
    }

    public static void seed(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Long existingPets = em.createQuery("SELECT COUNT(p) FROM Pet p", Long.class)
                    .getSingleResult();
            if (existingPets != null && existingPets > 0) {
                System.out.println("Pet table already contains " + existingPets + " row(s); skipping duplicate seed.");
                tx.commit();
                return;
            }

            
            Pet rex = new Pet("Rex", "Dog");
            rex.setBreed("German Shepherd");
            rex.setBirthDate(LocalDate.of(2022, 4, 12));
            rex.setHealthStatus("healthy");
            rex.setAdoptionStatus("under_review");

            Pet coco = new Pet("Coco", "Cat");
            coco.setBreed("Domestic Shorthair");
            coco.setBirthDate(LocalDate.of(2023, 7, 3));
            coco.setHealthStatus("healthy");
            coco.setAdoptionStatus("adopted");

            Pet buddy = new Pet("Buddy", "Dog");
            buddy.setBreed("Golden Retriever");
            buddy.setBirthDate(LocalDate.of(2024, 1, 20));
            buddy.setHealthStatus("healthy");
            buddy.setAdoptionStatus("available");

            Pet luna = new Pet("Luna", "Cat");
            luna.setBreed("Siamese");
            luna.setBirthDate(LocalDate.of(2023, 11, 8));
            luna.setHealthStatus("recovering");
            luna.setAdoptionStatus("available");

            List<Pet> pets = List.of(rex, coco, buddy, luna);
            for (Pet pet : pets) {
                em.persist(pet);
            }

            
            Adopter ali = new Adopter(
                    "Ali",
                    "Hassan",
                    "ali.hassan@example.com",
                    "14 Tahrir St, Cairo",
                    Set.of("+201001112233", "+201001112244")
            );

            Adopter nour = new Adopter(
                    "Nour",
                    "Samir",
                    "nour.samir@example.com",
                    "28 Nile Corniche, Maadi",
                    Set.of("+201112223344")
            );

            Adopter sara = new Adopter(
                    "Sara",
                    "Mahmoud",
                    "sara.mahmoud@example.com",
                    "9 Nasr Rd, Nasr City",
                    Set.of("+201223334455")
            );

            em.persist(ali);
            em.persist(nour);
            em.persist(sara);

            
            Staff saraVet = new Staff(
                    "Sara",
                    "Mansour",
                    "Veterinarian",
                    new BigDecimal("18500.00"),
                    LocalDate.of(2023, 3, 15)
            );
            saraVet.getCaredPets().addAll(Set.of(rex, coco, buddy));

            Staff omarCoord = new Staff(
                    "Omar",
                    "Tarek",
                    "Adoption Coordinator",
                    new BigDecimal("14000.00"),
                    LocalDate.of(2024, 2, 1)
            );
            omarCoord.getCaredPets().addAll(Set.of(buddy, luna));

            em.persist(saraVet);
            em.persist(omarCoord);

            
            MedicalRecord rexRecord = new MedicalRecord();
            rexRecord.setPet(rex);
            rexRecord.setCheckupDate(LocalDate.of(2026, 10, 15));
            rexRecord.setDiagnosis("Routine wellness checkup");
            rexRecord.getVaccines().addAll(Set.of("Rabies", "DHPP"));

            MedicalRecord cocoRecord = new MedicalRecord();
            cocoRecord.setPet(coco);
            cocoRecord.setCheckupDate(LocalDate.of(2026, 9, 22));
            cocoRecord.setDiagnosis("Annual checkup cleared");
            cocoRecord.getVaccines().addAll(Set.of("FVRCP"));

            MedicalRecord buddyRecord = new MedicalRecord();
            buddyRecord.setPet(buddy);
            buddyRecord.setCheckupDate(LocalDate.of(2026, 11, 5));
            buddyRecord.setDiagnosis("Healthy and vaccinated");
            buddyRecord.getVaccines().addAll(Set.of("Rabies", "Bordetella"));

            MedicalRecord lunaRecord = new MedicalRecord();
            lunaRecord.setPet(luna);
            lunaRecord.setCheckupDate(LocalDate.of(2026, 11, 18));
            lunaRecord.setDiagnosis("Mild dental cleaning recovery");
            lunaRecord.getVaccines().addAll(Set.of("FVRCP"));

            em.persist(rexRecord);
            em.persist(cocoRecord);
            em.persist(buddyRecord);
            em.persist(lunaRecord);

            
            AdoptionApplication app1 = new AdoptionApplication();
            app1.setPet(rex);
            app1.setAdopter(ali);
            app1.setStaff(saraVet);
            app1.setApplicationDate(LocalDate.of(2026, 12, 2));
            app1.setApplicationStatus("under_review");

            AdoptionApplication app2 = new AdoptionApplication();
            app2.setPet(coco);
            app2.setAdopter(nour);
            app2.setStaff(omarCoord);
            app2.setApplicationDate(LocalDate.of(2026, 12, 2));
            app2.setApplicationStatus("completed");

            em.persist(app1);
            em.persist(app2);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    private static char[] requestPassword() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Run this application in a graphical session to enter the PostgreSQL password securely.");
            return null;
        }
        JPasswordField field = new JPasswordField(24);
        int result = JPasswordPaneConfirm(field);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        char[] value = field.getPassword();
        field.setText("");
        return value;
    }

    private static int JPasswordPaneConfirm(JPasswordField field) {
        return JOptionPane.showConfirmDialog(
                null,
                field,
                "PostgreSQL password (not saved)",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
    }
}
