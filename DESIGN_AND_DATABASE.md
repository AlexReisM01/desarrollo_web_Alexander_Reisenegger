# Bird-sighting system: design and database decisions

This document describes the current Flask application, its MySQL schema, and the reasoning behind the choices visible in the implementation. Where the source does not establish why a decision was made, the rationale is described as a likely benefit rather than as a confirmed requirement.

## 1. Purpose and user workflow

The application supports a small bird-observation workflow:

1. Register a volunteer.
2. Record a sighting made by that volunteer, including its place, time, and evidence.
3. Browse recent sightings and open an individual sighting.
4. Provide a place for statistics, which is currently a placeholder.

The home page shows the two latest sightings. The list is ordered newest first and paginated, with ten records per page. The detail page shows the selected observation and any associated media.

## 2. Page and visual design

### Shared layout

`templates/base.html` is the common shell for the Flask-rendered pages. It provides the Spanish-language document metadata, shared navigation, and a centered content area. Other templates extend it and supply their own title and content. This avoids repeating navigation and document structure on every page.

### Visual system

`static/css/styles.css` defines shared color variables, typography, spacing, cards, buttons, form controls, and table styles. The teal palette is used for navigation and primary actions; pale backgrounds and white cards separate content without relying on heavy decoration. The common styles make the different pages feel like one application.

The content container has a maximum width, form fields use a two-column grid on wider screens, and a media query switches forms to one column on narrow screens. Navigation can also wrap or stack. These choices keep forms readable across desktop and mobile layouts.

### Page-specific choices

- **Home:** introduces the service and highlights recent activity instead of presenting a large dashboard before the user has context.
- **Volunteer registration:** groups personal/contact and location fields in one form. Required fields are marked, while age and postal address are optional in the interface.
- **Sighting report:** groups the reporter, bird, date/time, location, description, and evidence. The visual evidence field is presented as required.
- **Sighting list:** uses a table to compare records and pagination to avoid displaying every record at once. Rows are keyboard-focusable and open a detail page on Enter or Space as well as on click.
- **Sighting detail:** presents the main facts first, then optional description and attached media.
- **Statistics:** currently communicates the intended area of the site, but has no metrics or charts implemented yet.

## 3. SQL entity-relationship diagram

The diagram reflects the tables and foreign keys in `tarea2.sql`. `||` means exactly one parent is required for a child record; `o{` means a parent may have zero or many child records.

```mermaid
erDiagram
    REGION ||--o{ COMUNA : contains
    COMUNA ||--o{ VOLUNTARIO : locates
    VOLUNTARIO ||--o{ AVISTAMIENTO : reports
    AVE ||--o{ AVISTAMIENTO : identifies
    AVISTAMIENTO ||--o{ REGISTRO : has_evidence

    REGION {
        int id PK
        varchar nombre
    }
    COMUNA {
        int id PK
        varchar nombre
        int region_id FK
    }
    VOLUNTARIO {
        int id PK
        varchar nombre
        varchar email
        varchar telefono
        datetime fecha_registro
        int comuna_id FK
    }
    AVE {
        int id PK
        varchar nombre
    }
    AVISTAMIENTO {
        int id PK
        int voluntario_id FK
        int ave_id FK
        datetime fecha_hora
        varchar lugar
        text descripcion
    }
    REGISTRO {
        int id PK
        varchar ruta_archivo
        varchar nombre_archivo
        int avistamiento_id FK
    }
```

## 4. Tables and foreign-key decisions

### `region` and `comuna`

`region` is the parent lookup table for Chilean regions. `comuna` stores localities and has `region_id` as a foreign key to `region.id`. This represents the geographic hierarchy once, rather than repeating a region name in every comuna row.

The form uses this relationship to populate a comuna selector based on the selected region. The browser filters the available options, and the server independently checks that the submitted comuna belongs to the submitted region. The second check matters because browser-side controls can be bypassed.

### `voluntario`

Each volunteer has a generated integer `id` and a required `comuna_id`. The foreign key to `comuna.id` ensures that a volunteer cannot refer to a nonexistent comuna. `fecha_registro` records when the volunteer was created; email and telephone are stored as strings because they are contact values, not quantities for arithmetic.

The current application combines first name and surnames into the single `nombre` database column. The form also asks for an identity document, age, and postal address, but these are not represented in the current table or saved by the route. That is a mismatch between the form and persistence, not a feature of the schema.

### `ave`

Birds are stored separately so a sighting refers to a bird row through `ave_id`, instead of repeating a bird name in every observation. The application looks up a bird by exact common name and creates it if no matching row exists.

The schema does not enforce uniqueness on `ave.nombre`. Consequently, concurrent requests or differently formatted names could create duplicate bird rows. The form also asks for bird category and scientific name, but the current table stores only `nombre`.

### `avistamiento`

This is the central fact table for an observation. It has required foreign keys to both `voluntario` and `ave`, so each observation has one reporter and one bird. The reverse relationships are one-to-many: a volunteer can report multiple sightings, and a bird can appear in multiple sightings.

`fecha_hora` stores the observation date and time together as one `DATETIME`. `lugar` stores the entered location text, and `descripcion` is nullable so a report can be submitted without additional notes.

The report form also collects region and comuna. At present, those values are checked during submission, but they are not saved as sighting columns or foreign keys. The stored location is the free-text `lugar` value. A future requirement to search or aggregate sightings by geography would need a schema change, for example a comuna foreign key on `avistamiento`.

### `registro`

Each `registro` row represents one uploaded evidence file and points to its parent observation through `avistamiento_id`. The one-to-many relationship permits an observation to have multiple files, while the application currently requires at least one uploaded file before accepting a sighting.

The database stores a path and generated filename, while the actual file bytes are written to the server's `uploads` directory. Keeping binary files outside the relational database avoids making database rows carry the full media payload; the tradeoff is that database transactions cannot automatically roll back filesystem writes.

### Primary keys, indexes, and delete behavior

All tables use integer primary keys, generated automatically for most records. These compact identifiers give other tables stable references even if display names change.

The foreign-key columns are indexed in the SQL script, supporting joins and lookups and satisfying the database's indexing needs for these relationships. The declared foreign keys use `ON DELETE NO ACTION` and `ON UPDATE NO ACTION`: the database prevents deleting or changing a referenced parent key while dependent records still exist. This protects referential integrity, but the application does not currently implement a coordinated deletion workflow.

The schema uses InnoDB, which supports transactions and foreign-key enforcement. The database is configured with `utf8mb4`, and the schema and seed scripts set the connection character set to `utf8mb4`; this supports Spanish names, accented characters, and the full Unicode range.

## 5. Frameworks and tools by application layer

This section identifies the technologies visible in the current implementation and why they are useful for this particular project. It distinguishes frameworks from plain web standards and project tools.

| Layer | Framework or tool | Role in this project | Benefit here |
|---|---|---|---|
| Web server and routes | Flask | Maps URLs and HTTP methods to Python functions, processes form submissions, and returns rendered pages or redirects. | Its small, direct routing model fits a compact multi-page application without requiring a larger application framework. |
| HTML templating | Jinja2, through Flask templates | Builds pages from shared `base.html` and page-specific templates, inserting queried records, form values, and validation messages. | Shared layout and reusable loops/conditions reduce duplicated markup and make database-backed pages straightforward to render. |
| Database access | SQLAlchemy ORM | Maps Python classes to MySQL tables and builds queries with `select`, joins, and sessions. | The models make relationships and database operations explicit in Python, while sessions provide a clear boundary for each read or write operation. |
| Relational database | MySQL with InnoDB | Persists volunteers, locations, birds, sightings, and evidence metadata; enforces the declared foreign keys. | Relational constraints fit the connected data, prevent references to missing parent rows, and InnoDB supports transactions for grouped database writes. |
| Page structure | HTML5 | Defines navigation, forms, labels, tables, media, and document structure. | Native controls such as date, time, email, and file inputs are a practical fit for data entry and work without a front-end framework. |
| Presentation | Custom CSS3 | Defines the color palette, cards, form/table styling, spacing, and responsive layout in `static/css/styles.css`. | A small project-specific stylesheet avoids adding a CSS framework dependency and keeps the visual rules in one place. |
| Browser behavior | Vanilla JavaScript | Filters comuna options after a region is selected and checks forms before submission. | These interactions are modest, so plain JavaScript provides immediate feedback without the setup and runtime cost of a larger client-side framework. Server-side validation remains authoritative. |
| Media storage | Server filesystem plus MySQL metadata | Stores uploaded image/video files in `uploads`; stores their generated names and paths in `registro`. | This keeps large media bytes out of relational rows while allowing each file to be found through its sighting. It is simple for a local or small prototype, though it requires separate backup and cleanup handling. |
| Schema setup | MySQL Workbench-generated SQL script | `tarea2.sql` contains the schema definition; its header identifies it as generated by MySQL Workbench. `region-comuna.sql` and `aves.sql` supply location and bird data. The scripts explicitly use `utf8mb4`. | A SQL script makes the schema and relationships explicit and repeatable when initializing a compatible MySQL database. The schema script drops and recreates the database, so it must be used cautiously. |
| Local execution | Flask development server | `app.run(...)` starts the application locally, with debug mode enabled in the current entry point. | Convenient for development and demonstration; it is not a production deployment server and debug mode should not be exposed in production. |

### Technologies not currently used

The rendered pages do not use a client-side framework such as React, Vue, or Angular, nor a CSS framework such as Bootstrap. There is also no charting library or implemented statistics pipeline yet. This keeps the current application relatively small, but interactive features and analytics must be implemented directly or introduced with additional tooling if the project grows.

## 6. Application and coding decisions

### Server-rendered Flask and Jinja

Flask routes handle GET and POST requests, query the database, and render Jinja templates. This is a straightforward fit for a server-rendered, multi-page application: browser navigation corresponds to routes, and template context supplies database results and validation messages.

The SQLAlchemy ORM classes in `app.py` map Python objects to the existing tables. The application uses SQLAlchemy `Session` blocks around database operations, which scopes each unit of work and closes the session afterward. The schema is also provided as a standalone MySQL script; the ORM mappings reflect that schema rather than replacing it with a different data model.

### Validation in the browser and on the server

The volunteer and sighting scripts provide immediate feedback before submitting. Server-side validation runs again in Flask, since client-side JavaScript cannot be trusted as the enforcement boundary.

Examples of current checks include required fields, length limits, Chilean RUN formatting, email and mobile-phone formats, a valid date that is not in the future, a comuna belonging to the selected region, and image/video evidence. Failed server validation re-renders the form with submitted values and field-specific messages, avoiding the need for the user to re-enter everything.

The forms use `novalidate`; this makes the application's own JavaScript and server messages the primary validation experience rather than mixing them with browser-native validation popups.

### File handling

The sighting form uses `multipart/form-data` so the browser can submit files along with text fields. The server checks the submitted MIME type, creates a timestamp-prefixed filename, saves the file under the uploads directory, and records its metadata in `registro`. The detail page uses the generated filename to serve images or videos.

This is a simple local-storage design for a prototype. A production deployment would also need explicit upload size limits, stronger content verification than a client-provided MIME type, a retention/deletion policy, and a strategy for keeping filesystem and database state consistent when one operation fails.

### Query and presentation flow

The home page and sighting list join `avistamiento` to `ave` and `voluntario` to display names alongside observations. The list counts matching sightings, applies a date-descending order, and uses `LIMIT`/`OFFSET` for ten-record pages. The detail route retrieves the selected sighting, its bird and volunteer, and all associated evidence rows.

## 7. Current limitations and cautions

These are observable gaps in the current implementation and should not be read as intentional design decisions:

1. The volunteer form accepts identity document, age, and postal address, but the database and save route do not persist them.
2. The report form accepts bird category, scientific name, and sighting region/comuna, but those values are not stored. The database's bird record contains only a common name, and the sighting stores free-text place.
3. The listing's “Tipo” and “Nombre” columns currently both render the bird name.
4. The statistics page is only a placeholder.
5. Uploaded media files and their database rows are not one atomic transaction. A database error after saving a file can leave an unreferenced file on disk.
6. `tarea2.sql` drops and recreates the `tarea2` schema. It is a destructive setup script and should only be used when intentionally initializing a fresh database, not as a routine update against data that must be preserved.
7. `README.md` describes an earlier static prototype and is out of sync with the current Flask/MySQL application.

## 8. Files to consult

- `app.py`: SQLAlchemy models, validation, routes, queries, and upload handling.
- `tarea2.sql`: MySQL schema and foreign-key definitions.
- `region-comuna.sql`: region and comuna seed data.
- `templates/`: shared layout and page templates.
- `static/css/styles.css`: shared visual system and responsive rules.
- `static/js/voluntario.js` and `static/js/avistamiento.js`: browser-side form behavior.
