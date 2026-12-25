package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

/** Creates the application's JPA factory using runtime connection properties. */
public final class JpaUtil {
    private static final String PERSISTENCE_UNIT = "petAdoptionPU";

    private JpaUtil() {
    }

    public static EntityManagerFactory createEntityManagerFactory(Map<String, Object> properties) {
        return Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, properties);
    }
}
