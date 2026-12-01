package com.team108.petadoption.pet.adoption.system;

import jakarta.persistence.EntityManagerFactory;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;

public class PetAdoptionSystem {
    public static void main(String[] args) {
        char[] password = requestPassword();
        if (password == null || password.length == 0) {
            System.err.println("No password entered; connection was not attempted.");
            System.exit(2);
        }

        EntityManagerFactory emf = null;
        try {
            Map<String, Object> properties = new HashMap<>();
            properties.put("jakarta.persistence.jdbc.password", new String(password));
            emf = JpaUtil.createEntityManagerFactory(properties);
            System.out.println("Hibernate initialized and connected to pet_adoption.");
        } catch (RuntimeException e) {
            System.err.println("Database connection failed. Check PostgreSQL is running, the database exists, and the password is correct.");
            e.printStackTrace();
            System.exit(1);
        } finally {
            Arrays.fill(password, (char) 0);
            if (emf != null) {
                emf.close();
            }
        }
    }

    private static char[] requestPassword() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Run this application in a graphical session to enter the PostgreSQL password securely.");
            return null;
        }
        JPasswordField field = new JPasswordField(24);
        int result = JOptionPane.showConfirmDialog(
                null,
                field,
                "PostgreSQL password (not saved)",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        char[] value = field.getPassword();
        field.setText("");
        return value;
    }
}

