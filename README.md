# Pet Adoption Center Management System — Phase 2 Starter

This is the team's Maven/Hibernate starter project for Phase 2. It provides the leader's shared setup so the remaining team members can add their assigned entities and code.

## Included

- Maven dependencies for Java 21, Hibernate ORM, Jakarta Persistence, and PostgreSQL JDBC.
- `Pet` entity mapped to the `pet` table.
- `JpaUtil` factory and `petAdoptionPU` configuration in `src/main/resources/META-INF/persistence.xml`.
- A masked password prompt at startup. No PostgreSQL password is stored in the repository.

## Run in NetBeans

1. Make sure PostgreSQL is running and the `pet_adoption` database exists on `localhost:5432`.
2. Open this folder as a Maven project.
3. Choose **Clean and Build**.
4. Run `PetAdoptionSystem` and enter your PostgreSQL password in the popup.

Hibernate uses `hbm2ddl.auto=update` to create or update mapped tables when the application connects. The application requires a valid PostgreSQL login and does not change database passwords.

## Phase 2 team work remaining

This starter contains the project configuration and the initial `Pet` entity. The team still needs to add the other required entities and relationships, seed data, SQL objects, and database screenshots from the Phase 2 requirements.

The repository is private. Teammates can be invited by GitHub username from **Settings → Collaborators**.

## Security

Enter the PostgreSQL password only in the runtime popup. Do not add it to source files, README, or GitHub. The cover page PDF is kept out of this repository because it contains team details.
