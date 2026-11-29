# Clinic office frontend

Start the Spring Boot API in the workspace's `clinic-27962/clinic` directory with `mvn "-Dmaven.compiler.fork=true" spring-boot:run` (Java 17). The configured PostgreSQL database is `postgres` on `localhost:5432`. If your PostgreSQL credentials differ from the backend configuration, set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in the backend terminal before starting it.

Run `npm install` (if dependencies are missing) and `npm run dev` from this frontend directory. Open http://127.0.0.1:5177. Use **Refresh offices** to see changes made in Postman or pgAdmin.

## Postman

Import `clinic-crud.postman_collection.json`. Run individual requests against `http://127.0.0.1:8081`.

1. Choose an unused `officeNumber` and your own `testSuffix` in collection variables.
2. For each resource, send **Create** and then **List**. Copy your test record's `id` into its corresponding collection variable before sending **Get by ID**, **Update**, or **Delete**.
3. For linked examples, create the office before the doctor and the doctor and patient before the appointment. Delete the appointment before the doctor or patient, and delete the doctor before its assigned office. Unlink specialization assignments before deleting a linked doctor.

## pgAdmin

Connect to the same database the API uses and expand **Schemas → public → Tables**. The main tables are `office`, `doctor`, `patient`, `specialization`, and `appointment`. Right-click a table and open **View/Edit Data** to inspect records. PostgreSQL foreign keys require referenced records to be unlinked before deletion.

To try all four SQL operations on a temporary office, open **Query Tool** and run the entire block together.

```sql
BEGIN;
CREATE TEMP TABLE demo_office_id ON COMMIT DROP AS SELECT gen_random_uuid() AS id;
INSERT INTO public.office (id, name, office_number)
SELECT id, 'Temporary pgAdmin office', 9002 FROM demo_office_id
RETURNING *;
SELECT id, name, office_number FROM public.office
WHERE id = (SELECT id FROM demo_office_id);
UPDATE public.office SET name = 'Updated pgAdmin office'
WHERE id = (SELECT id FROM demo_office_id)
RETURNING *;
DELETE FROM public.office
WHERE id = (SELECT id FROM demo_office_id)
RETURNING *;
ROLLBACK;
```

Choose an unused office number before running the example. For a permanent edit or deletion, target the row by its UUID and commit the transaction.
