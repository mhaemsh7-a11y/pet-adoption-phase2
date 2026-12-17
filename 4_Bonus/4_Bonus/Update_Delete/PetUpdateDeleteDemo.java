package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.HashMap;
import java.util.Map;

/**
 * Bonus part: an update and a delete performed with EntityManager.
 * Run it with the PostgreSQL password as the first argument,
 * or set it in the PGPASSWORD environment variable.
 */
public class PetUpdateDeleteDemo {

    public static void main(String[] args) {
        String password = resolvePassword(args);
        if (password == null || password.isEmpty()) {
            System.err.println("PostgreSQL password missing. Pass it as the first argument or set PGPASSWORD.");
            System.exit(2);
        }

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.password", password);

        EntityManagerFactory emf = JpaUtil.createEntityManagerFactory(properties);
        EntityManager em = emf.createEntityManager();
        try {
            // 1) INSERT a pet so there is a row to work on
            em.getTransaction().begin();
            Pet pet = new Pet("Bonus Test Pet", "Cat");
            pet.setBreed("Siamese");
            em.persist(pet);
            em.getTransaction().commit();
            Long id = pet.getId();
            System.out.println("=== After INSERT ===");
            System.out.println(describe(pet));

            // 2) UPDATE the row: health and adoption status
            em.getTransaction().begin();
            Pet toUpdate = em.find(Pet.class, id);
            toUpdate.setHealthStatus("healthy");
            toUpdate.setAdoptionStatus("on_hold");
            em.getTransaction().commit();
            em.clear();
            System.out.println("=== After UPDATE ===");
            System.out.println(describe(em.find(Pet.class, id)));

            // 3) DELETE the row and prove it is gone
            em.getTransaction().begin();
            Pet toDelete = em.find(Pet.class, id);
            em.remove(toDelete);
            em.getTransaction().commit();
            em.clear();
            System.out.println("=== After DELETE ===");
            System.out.println("Pet with id " + id + " = " + em.find(Pet.class, id));
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
            emf.close();
        }
    }

    private static String describe(Pet pet) {
        return "Pet{id=" + pet.getId()
                + ", name=" + pet.getName()
                + ", species=" + pet.getSpecies()
                + ", health=" + pet.getHealthStatus()
                + ", adoption=" + pet.getAdoptionStatus() + "}";
    }

    private static String resolvePassword(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) {
            return args[0];
        }
        return System.getenv("PGPASSWORD");
    }
}
