البونص - Flyway Migrations + Update / Delete
============================================

المحتوى
-------

4_Bonus/
  README.txt                        الملف ده
  Migration/
    V1__init_schema.sql             إنشاء الجداول والفهارس والـ view الأولى
    V2__add_views_functions.sql     الـ view والـ materialized view والـ index والـ function والـ procedure
    V3__add_microchip_to_pet.sql    عمود microchip_id على جدول pet
    Screenshots/                    لوج تشغيل الميجريشنز التلاتة وصورة flyway_schema_history
  Update_Delete/
    PetUpdateDeleteDemo.java        كلاس الـ update والـ delete بـ EntityManager
    Screenshots/                    صور تشغيل الكلاس


الميجريشنز
----------

V1__init_schema.sql
  بينشئ كل جداول المشروع: pet, adopter, adopter_phone, staff,
  medical_record, medical_record_vaccine, adoption_application,
  staff_cares_for_pet، ومعاهم الفهارس والـ unique index
  one_active_application_per_pet_uq والـ view pet_with_age.
  عمود staff_id في adoption_application نوعه BIGINT ويقبل NULL،
  والـ foreign key application_staff_fk معمولة ON DELETE SET NULL،
  يعني لو موظف اتمسح الطلب بيفضل موجود و staff_id بيبقى NULL.

V2__add_views_functions.sql
  منقولة بالحرف من 3_Advanced_DB_Objects/SQL_Scripts وبنفس الترتيب:
    01_view_application_details.sql     -> view application_details
    02_materialized_view_pet_stats.sql  -> materialized view pet_stats
    05_index_idx_app_status.sql         -> index idx_app_status
    07_Function_Procedure.sql           -> function count_pet_medical_records
                                           و procedure submit_adoption_application

V3__add_microchip_to_pet.sql
  نفس ميجريشن الـ microchip القديم: ALTER TABLE pet ADD COLUMN
  microchip_id VARCHAR(30)، مع unique index pet_microchip_id_uq
  على microchip_id لما تكون مش NULL.


Update_Delete
-------------

PetUpdateDeleteDemo.java كلاس بيشتغل بـ EntityManager: بيعمل insert
لـ pet تجريبي، بعد كده update للصف (health_status و adoption_status)،
بعد كده delete، وبيطبع الناتج في كل خطوة.
الكلاس جوه package com.team108.petadoption.pet.adoption.system.
للتشغيل: باسورد PostgreSQL يتدخل كأول argument أو في PGPASSWORD.


مكان الملفات في المشروع
-----------------------

فولدر 4_Bonus جنب فولدر المشروع (مش جوه src)، وملفات
الميجريشن بتفضل في 4_Bonus/Migration. Flyway بيقرأ من المكان اللي
بتحدده في flyway.locations، فمش لازم تنقلهم.

لو عايز الكلاس يشتغل، حط PetUpdateDeleteDemo.java في:
  2_Codefirst_Schema/src/main/java/com/team108/petadoption/pet/adoption/system/

ملحوظة: متحطش ملفات الميجريشن في src/main/resources/db/migration،
لأن المشروع شغال بـ hbm2ddl.auto=update، وخلط الاتنين على نفس
الجداول بيعمل تعارض.


التشغيل على قاعدة بيانات فاضية
------------------------------

1) اعمل database فاضي:
     CREATE DATABASE pet_adoption;

2) من فولدر المشروع 2_Codefirst_Schema (الفولدر اللي فيه pom.xml) شغل الأمر ده كله
   في سطر واحد:

   mvn flyway:migrate -Dflyway.password=YOUR_PASSWORD

   أول مرة Flyway هيعمل جدول flyway_schema_history، وبعد كده ينفذ
   V1 وبعده V2 وبعده V3 بالترتيب.

   النسخة 10.20.1 هي نفس النسخة اللي اشتغلت قبل كده في الصور،
   فمفيش حاجة تتغير. لو ظهرت رسالة إن PostgreSQL أحدث من نسخة Flyway
   دي مجرد تحذير ومش بيمنع التشغيل.

3) إعدادات Flyway (الـ URL والـ user ومكان الـ migrations) موجودة في pom.xml
   بتاع 2_Codefirst_Schema، فالأمر قصير. الباسورد ميتحفظش في أي ملف.

4) للتأكد إن التلاتة اشتغلوا:
     SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;

   المفروض تلاقي 1 init_schema و 2 add_views_functions
   و 3 add_microchip_to_pet.


ملاحظة عن الصور
----------------

الصور اللي في 4_Bonus/Migration/Screenshots اتاخدت من تشغيل حقيقي على
قاعدة بيانات فاضية اسمها pet_adoption_flyway:

- flyway_migrate.jpg: لوج التشغيل، وفيه Successfully validated 3 migrations،
  و Current version of schema << Empty Schema >>، و Migrating schema to
  version 1 ثم 2 ثم 3، و Successfully applied 3 migrations now at version v3،
  و BUILD SUCCESS.

- flyway_schema_history.jpg: نتيجة SELECT من flyway_schema_history، وفيه
  تلات صفوف version 1 و 2 و 3، والـ type بتاعهم SQL، و success = true.

لوج التشغيل بيقول إن PostgreSQL 18.7 أحدث من النسخة اللي Flyway متأكد منها،
بس الميجريشن اتنفذ بنجاح على أي حال.

ملاحظة على النسخة
-----------------

Flyway 10 محتاج موديول flyway-database-postgresql جنب الـ plugin. لو ظهر
خطأ No database found to handle jdbc:postgresql، فمعناه إن الموديول ده مش
موجود، وبيتحل بإضافته في dependencies بتاعة الـ plugin.
