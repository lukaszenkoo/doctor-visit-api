# Doctor Visit API

REST API for booking medical appointments in a multi-location clinic ("Dr Now Praxis Group"). Patients can book visits online with or without an account, reception staff can register patients and book visits for them on site, doctors can view their schedules and manage their profiles, and administrators can manage doctors and assign them to locations.

The backend is the focus of this project. A simple HTML/JavaScript frontend in German, designed for a Swiss clinic, is included so the whole flow can be tried in a browser.

## Key features

- Appointment booking for registered and unregistered patients
- Doctor availability and free time slot lookup
- Prevention of double booking using pessimistic locking
- Stateless JWT authentication and role-based access control
- Support for multiple clinic locations
- Optimistic locking for concurrent profile updates
- Patient self-service area (profile, password change, own visits)
- Filtering, pagination and DTO projections
- Centralized exception handling with meaningful HTTP status codes
- Automated database migrations with Liquibase
- Unit, integration and concurrency tests

## Tech stack

- Java 17, Spring Boot 3.5
- Spring Web, Spring Data JPA / Hibernate, Bean Validation
- Spring Security with stateless JWT (OAuth2 Resource Server)
- Liquibase (schema and seed data)
- H2 database (file-based for the app, in-memory for tests)
- JUnit 5, Mockito, AssertJ, MockMvc, `@DataJpaTest`
- Maven

## Roles and features

| Role | What they can do |
| --- | --- |
| **Anonymous user** | Book a visit without an account (identified by personal data), browse locations, doctors and free time slots, register as a patient |
| **Patient** | Book visits, see their visits, edit their personal data, change their password |
| **Doctor** | See their visits, edit their own first and last name |
| **Reception** | Search patients, register new patients, book visits for patients |
| **Admin** | Manage doctors (create, edit, deactivate, assign to a location) |

## Getting started

Requirements: Java 17. Maven is not required – the project includes the Maven Wrapper.

```bash
git clone https://github.com/lukaszenkoo/doctor-visit-api.git
cd doctor-visit-api
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`. You can also run `DoctorVisitApplication` from your IDE.

Then open [http://localhost:8080/login.html](http://localhost:8080/login.html). After logging in, each user is redirected to the area of their role.

- Data is stored in an H2 file database in `./data` (created on first start, ignored by Git). Liquibase creates the schema and inserts demo data automatically.
- H2 console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) – JDBC URL `jdbc:h2:file:./data/doctor_visits_db`, user `sa`, empty password.
- The JWT secret has a development default. For anything beyond local use, configure a strong, randomly generated `JWT_SECRET` (at least 32 bytes) and disable the H2 console and demo accounts. This project is a portfolio demo, not a production medical system.

### Test accounts

All demo accounts use the password **`password123`**.

| Role | E-mail |
| --- | --- |
| Patient | `lukas.meier@drnow-test.ch` |
| Doctor | `michael.baumann@drnow.ch` |
| Reception | `anna.mueller@drnow.ch` |
| Admin | `admin@drnow.ch` |

Booking without an account is available at [http://localhost:8080/unlogged-visit-form.html](http://localhost:8080/unlogged-visit-form.html).

### Frontend pages

| Page | Who uses it | Purpose |
| --- | --- | --- |
| `login.html` | everyone | Login, redirects to the area of the user's role |
| `register.html` | anonymous user | Patient registration |
| `unlogged-visit-form.html` | anonymous user | Book a visit without an account |
| `patient-panel.html` | patient | Patient area: personal data, password change, links to booking and visits (start page after login) |
| `edit-patient.html` | patient | Edit personal data |
| `visit-form.html` | patient | Book a visit |
| `my-visits.html` | patient | List of the patient's visits |
| `doctor-panel.html` | doctor | See the doctor's visits, edit own first and last name |
| `reception-panel.html` | reception | Search and register patients, book visits for them |
| `admin-panel.html` | admin | Admin dashboard |
| `admin-doctors.html` | admin | Manage doctors (create, edit, deactivate, assign to a location) |

## Technical decisions

**Preventing double booking – pessimistic locking.** Before a visit is created, the doctor row and the patient row are locked with `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`). Locking, collision checking and saving take place within one transaction. The doctor lock protects the doctor's time slot, while the patient lock prevents a patient from booking overlapping appointments with different doctors. Both scenarios are covered by automated concurrency tests with 10 concurrent booking requests.

**Optimistic locking for edits.** Doctors and patients have a `@Version` field to protect against conflicting updates. Optimistic locking failures are handled as `409 Conflict` responses so clients can refresh their data and retry.

**No hard deletes.** Doctors are deactivated instead of deleted, preserving their visit history. An inactive doctor disappears from the public doctor list, cannot be booked and cannot log in. Patients cannot be deleted at all, because their visit history must be kept.

**Query optimization and N+1 prevention.** `@ManyToOne` associations in `Visit` use lazy loading. Visit lists are retrieved directly as DTO projections using JPQL constructor expressions, avoiding unnecessary entity loading and additional queries for related entities.

**Database constraints and indexes.** E-mails are `UNIQUE` (and `NOT NULL` for doctors), and visits have an index on `(doctor_id, start_date)` to support collision checks. The database schema and initial data are managed by Liquibase.

**Booking without an account.** A patient without an account is identified by first name, last name, birth date and insurance number. A returning patient is matched to their existing record instead of creating a duplicate during guest booking.

**Security.** Stateless JWT authentication with role-based rules. Endpoints needed by the booking forms (locations, doctors, free time slots) are public and read-only. Everything that is not explicitly allowed is denied (`anyRequest().denyAll()`). Public endpoints return DTOs without e-mails or passwords. The frontend never sends a token to public endpoints, so an expired session cannot break the booking forms.

**Transactions.** Write operations use `@Transactional`, read operations use `@Transactional(readOnly = true)`.

**Centralized exception handling.** `@RestControllerAdvice` maps validation errors, missing resources and business conflicts to appropriate HTTP status codes. Bean Validation errors are returned in a `ValidationErrorResponse` containing an error code, a combined message and field-level details, so every error response has a top-level `message`. Rejected field values are omitted to avoid echoing sensitive input such as passwords. Business errors use `FieldValidationError`, with an error code and message.

### HTTP status codes

| Status | Meaning | Examples |
| --- | --- | --- |
| `400 Bad Request` | Invalid request data or violated validation rules | Missing required fields, appointment in the past, invalid working hours or date range |
| `401 Unauthorized` | Authentication required | Accessing a protected endpoint without authentication or with an expired token |
| `403 Forbidden` | Insufficient permissions | A patient attempting to access an admin endpoint |
| `404 Not Found` | Requested resource does not exist | Doctor, patient, visit or location not found |
| `409 Conflict` | Request conflicts with the current state | Occupied appointment slot, duplicate e-mail, inactive doctor, doctor unavailable at the selected location, optimistic locking failure |

## Tests

```bash
./mvnw test
```

On Windows use `mvnw.cmd test`.

Tests run on a separate in-memory H2 database (`test` profile), so they do not use the application's file-based database.

| Test class | What it covers |
| --- | --- |
| `VisitCreateValidatorTest` | Unit tests (Mockito) of booking rules: doctor location, visits in the past, working hours, doctor and patient availability |
| `VisitRepositoryTest` | `@DataJpaTest` tests of visit queries and DTO projections |
| `SecurityConfigTest` | Role-based access rules, 401 for unauthenticated access, 403 for insufficient permissions, public endpoints and `denyAll` for unknown endpoints |
| `VisitServiceConcurrencyTest` | Two scenarios with 10 concurrent booking attempts: multiple patients booking the same doctor, and one patient booking different doctors for the same time slot |

In each concurrency scenario, exactly one booking is expected to succeed, nine attempts must fail with the appropriate business exception, and exactly one visit must be found in the tested slot.

The concurrency test is deliberately **not** `@Transactional`: each booking runs in its own transaction, as with concurrent requests. The test explicitly cleans up the data it creates.

## Main endpoints

| Method | Endpoint | Access |
| --- | --- | --- |
| `POST` | `/api/v1/auth/**` | public (login, registration) |
| `GET` | `/api/v1/locations` | public |
| `GET` | `/api/v1/doctors` | public (active doctors only) |
| `GET` | `/api/v1/doctors/{id}/available-slots?date=` | public |
| `POST` | `/api/v1/visits/unlogged` | public (booking without an account) |
| `POST` | `/api/v1/visits` | patient |
| `GET/PUT` | `/api/v1/patients/me/**` | patient (own profile, password, visits) |
| `GET/PUT` | `/api/v1/doctors/**` | doctor (own visits and profile) |
| `GET` | `/api/v1/visits` | reception, admin |
| `GET/POST` | `/api/v1/receptions/patients` | reception, admin |
| `POST` | `/api/v1/receptions/patients/{id}/visits` | reception, admin |
| `GET/POST/PUT/PATCH` | `/api/v1/admins/doctors/**` | admin |
| `GET` | `/api/v1/admins/patients` | admin |

## Known limitations

- Date pickers allow past dates, and free time slots for **today** may include hours that have already passed. Booking them is rejected by the validator.
- Backend validation messages are in English, while the UI is in German.
- When a patient who booked without an account registers later, a second patient record is created. Linking guest records to registered accounts will require appropriate identity verification.
- Reception cannot edit patient data yet; patients edit their own data.
- E-mail addresses (logins) cannot be changed yet, neither by patients nor by the admin for doctors. The e-mail is the login (JWT subject), so a change needs a separate flow.
- E-mail uniqueness is checked only within the account table of a given role (`UNIQUE` constraints, `existsByMail`). An e-mail used by a staff account can still be used for a patient account, which blocks the staff login, because patients are looked up first during authentication.

## Roadmap

- [ ] Exclude past dates and time slots from the booking forms and today's availability results
- [ ] Edit patient data by reception (`PUT /api/v1/receptions/patients/{id}`, reusing the patient update logic)
- [ ] Patient and visit overview in the admin panel (API already available)
- [ ] E-mail uniqueness across all roles (`MailAvailabilityService` used for registration, guest booking, reception and admin)
- [ ] Change of e-mail: patients through a separate endpoint with password confirmation and a new JWT, doctors by the admin with a uniqueness check
- [ ] Link guest patient records to registered accounts with appropriate identity verification and e-mail confirmation
- [ ] SMS confirmation for guest bookings through a `VisitNotificationSender` interface, with a logging implementation for the demo
- [ ] Swagger / OpenAPI documentation
- [ ] PostgreSQL in Docker
- [ ] CI with GitHub Actions
