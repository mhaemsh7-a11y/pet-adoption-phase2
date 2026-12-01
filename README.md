# Pet Adoption Center Management System - Phase 2 Leader Starter

This is the leader's Maven/Hibernate starter project, prepared as a safe working copy.

## Included

- Maven configuration for Hibernate, Jakarta Persistence, and the PostgreSQL JDBC driver.
- A `Pet` entity mapped to the `pets` table.
- A `petAdoptionPU` persistence unit for the local `pet_adoption` database.
- A masked password prompt at runtime. The database password is not stored in the project.
- A Phase 2 cover page based on the team's Phase 1 cover.

## Run in NetBeans

1. Open this folder as a Maven project.
2. Choose **Clean and Build**.
3. Run `PetAdoptionSystem` and enter the current PostgreSQL password in the prompt.

The database connection requires a valid PostgreSQL login. This project does not reset or bypass database authentication.

## Scope and remaining team work

This package covers the leader's starter skeleton only. The other Phase 2 work (the remaining entities and relationships, seed data, SQL objects, and database screenshots) is not included. GitHub publishing and course submission also remain pending because the team's repository and submission destination were not provided here.

Do not put database passwords in source files, this README, or the ZIP.
