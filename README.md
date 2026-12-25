# Pet Adoption Center Management System

DBMS Project — Phase 2
Team 108 — Assigned TA: Eng. Menna Marawan

A Java (Hibernate / JPA) application that maps the Phase 1 database design to entity
classes, creates the schema in PostgreSQL, seeds sample data, and ships the advanced
database objects (view, materialized view, function, stored procedure, index) plus the
bonus work (Flyway migrations, Update/Delete demo).

## Contents of the submission

| Folder | What is inside |
| --- | --- |
| `1_Cover_Page/` | `Mainstream_108_Cover_Page.pdf` — the cover page, with the same team data as Phase 1. |
| `2_Codefirst_Schema/` | The Maven project (`pom.xml`, `src/`) plus pgAdmin screenshots: the 8 tables created by Hibernate and a `SELECT` result for each table. |
| `3_Advanced_DB_Objects/` | `SQL_Scripts/` (view, materialized view, index, function and procedure) and `Screenshots/` proving they were executed. |
| `4_Bonus/` | Flyway migrations (`Migration/`), the Update/Delete demo (`Update_Delete/`) and their screenshots. See `4_Bonus/README.txt`. |

## Database schema

Eight tables, mapped one-to-one to the Phase 1 DDL:

`pet`, `adopter`, `adopter_phone`, `staff`, `medical_record`,
`medical_record_vaccine`, `adoption_application`, `staff_cares_for_pet`.

Entity classes in `2_Codefirst_Schema/src/main/java/com/team108/petadoption/pet/adoption/system/`:
`Pet`, `Adopter`, `Staff`, `MedicalRecord`, `AdoptionApplication`.
Every class uses `@Table(name = ...)` and `@Column(name = ...)` so the generated schema
matches the Phase 1 names exactly.

Relationships:

- `adopter` 1 : N `adopter_phone` (multivalued attribute, `@ElementCollection`).
- `pet` 1 : N `medical_record`, and `medical_record` 1 : N `medical_record_vaccine`.
- `adopter` 1 : N `adoption_application`, `pet` 1 : N `adoption_application`.
- `staff` 1 : N `adoption_application` — the column is nullable, and the foreign key is
  `ON DELETE SET NULL`, so an application survives if its staff member is removed.
- `staff` N : M `pet` through `staff_cares_for_pet`.

## How to run

Requirements: JDK 21, Maven, and PostgreSQL running on `localhost:5432`.

1. Create the database once:

   ```sql
   CREATE DATABASE pet_adoption;
   ```

2. Open the `2_Codefirst_Schema` folder in NetBeans as a Maven project and choose **Clean and Build**.

3. Run `PetAdoptionSystem` (the main class). Hibernate is configured with
   `hbm2ddl.auto = update`, so the 8 tables and their constraints are created on the
   first connection. Enter the PostgreSQL password in the popup.

4. Run `DataSeeder` to insert the sample data (4 pets, 3 adopters with phone numbers,
   2 staff members, 4 medical records with vaccines, 2 adoption applications, and the
   staff/pet care links). It inserts at least two rows per table and skips the seed if
   the `pet` table already has rows.

5. To run the Update/Delete demo, copy `4_Bonus/Update_Delete/PetUpdateDeleteDemo.java`
   into `2_Codefirst_Schema/src/main/java/com/team108/petadoption/pet/adoption/system/` and run it (see
   `4_Bonus/README.txt`).

The PostgreSQL password is never stored in the repository: both programs ask for it in a
masked popup at runtime.

## Advanced database objects

Scripts in `3_Advanced_DB_Objects/SQL_Scripts/`, each with a screenshot of its result in
`3_Advanced_DB_Objects/Screenshots/`:

| Object | Name | Script |
| --- | --- | --- |
| View | `application_details` | `01_view_application_details.sql` |
| Materialized view | `pet_stats` | `02_materialized_view_pet_stats.sql` |
| Index | `idx_app_status` | `05_index_idx_app_status.sql` |
| Function | `count_pet_medical_records(pet_id)` | `07_Function_Procedure.sql` |
| Stored procedure | `submit_adoption_application(adopter_id, pet_id, staff_id)` | `07_Function_Procedure.sql` |

Run them in pgAdmin on the `pet_adoption` database, or through the Flyway migration
below, which creates the same objects.

## Bonus: Flyway migrations

`4_Bonus/Migration/` holds three versioned migrations that rebuild the whole database
from an empty one:

- `V1__init_schema.sql` — the 8 tables, their constraints, the indexes, and the
  `pet_with_age` view.
- `V2__add_views_functions.sql` — `application_details`, `pet_stats`, `idx_app_status`,
  `count_pet_medical_records` and `submit_adoption_application`.
- `V3__add_microchip_to_pet.sql` — adds `pet.microchip_id` with a unique index, as an
  example of a later schema change tracked by a migration.

From the Maven project folder (`2_Codefirst_Schema`, the one that contains `pom.xml`):

```
mvn flyway:migrate -Dflyway.password=YOUR_PASSWORD
```

The Flyway plugin (URL, user, and the `../4_Bonus/Migration` location) is configured in `2_Codefirst_Schema/pom.xml`.

Run it against an empty database: the project uses `hbm2ddl.auto = update`, so mixing
the migrations with an already-created schema causes checksum conflicts.

## Notes

- The screenshots in `4_Bonus/Migration/Screenshots/` come from a real run of all three migrations on an empty database.
- The repository is private and the PostgreSQL password is kept out of it.
