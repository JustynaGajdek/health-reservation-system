# Health Reservation System API

Paths are relative to the backend (locally `http://localhost:8080`). Send JSON for request bodies and use `Authorization: Bearer <token>` for authenticated requests. Each section links to its Spring controller. See [Swagger UI](http://localhost:8080/swagger-ui/index.html) for the running application’s schemas.

## [Auth](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/AuthController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| POST | `/auth/login` | `LoginDto` | Authenticate user |
| POST | `/auth/register` | `SignUpDto` | Register user |
| GET | `/auth/me` | — | Get current user |

### `POST /auth/login`
Authenticate user and return JWT token.

**Request body `LoginDto`:**
```json
{
  "email": "user@example.com",
  "password": "string"
}
```
**Response:**
```json
{
  "token": "<JWT_TOKEN>"
}
```
**Access:** Public

---

### `POST /auth/register`
Register a new user with role (default: `PATIENT`). User starts with status `PENDING`.

**Request body:** `SignUpDto`
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phone": "123456789",
  "password": "pass123",
  "role": "PATIENT"
}
```
**Response:**
```text
Account created. Waiting for admin approval.
```
**Access:** Public

## [Appointment](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/AppointmentController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| POST | `/appointments/request` | `AppointmentRequestDto` | Request appointment |
| GET | `/appointments/mine` | — | Get my appointments |
| PATCH | `/appointments/{id}/cancel-request` | — | Request cancellation |

### Request a visit

Use an existing doctor ID and a future local date and time. The appointment type is either `STATIONARY` or `TELECONSULTATION`.

```json
{
  "preferredDateTime": "2030-05-21T09:30:00",
  "appointmentType": "TELECONSULTATION",
  "doctorId": 42
}
```

A successful request returns **201 Created** and an `AppointmentDto`. Patients and doctors can retrieve their own appointments with `GET /appointments/mine`. Patients can request cancellation with `PATCH /appointments/{id}/cancel-request`. The controller returns **204 No Content** when the request succeeds. Reception staff have a separate cancellation endpoint under `/reception`.

## [Receptionist](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/ReceptionistController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| GET | `/reception/appointments/unassigned` | — | Get unassigned appointments |
| PUT | `/reception/appointments/{id}/assign` | `AssignAppointmentDto` | Assign appointment |
| POST | `/reception/appointments` | `AppointmentCreationDto` | Create appointment on site |
| DELETE | `/reception/appointments/{id}` | — | Cancel appointment |
| PUT | `/reception/receptionist/users/reject/{id}` | — | Reject user |
| GET | `/reception/users/pending` | — | Get pending users |
| POST | `/reception/patients` | `PatientDto` | Create patient |
| GET | `/reception/patients` | — | Get all patients |
| GET | `/reception/patients/{id}` | — | Get patient |

## [Patient](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/PatientController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| GET | `/patient/profile` | — | Get profile |
| PUT | `/patient/profile` | `UserDto` | Update profile |
| GET | `/patient/by-pesel/{pesel}` | — | Find patient by PESEL |

## [Doctor](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/DoctorController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| GET | `/doctor/profile` | — | Get my profile |
| GET | `/doctor/patients/{id}` | — | Get patient by ID |

## [Prescription](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/PrescriptionController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| POST | `/prescriptions` | `PrescriptionDto` | Create prescription |
| GET | `/prescriptions/by-appointment` | `appointmentId` (query) | Get prescriptions for appointment |
| GET | `/prescriptions/my` | — | Get my prescriptions |
| GET | `/prescriptions/by-patient` | `patientId` (query) | Get prescriptions by patient |

## [Vaccination](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/VaccinationController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| POST | `/vaccinations/patient/{id}` | `VaccinationDto` | Add vaccination |
| GET | `/vaccinations/patient` | — | Get my vaccinations |

## [Admin](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/AdminController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| GET | `/admin/dashboard` | — | Admin dashboard |
| GET | `/admin/users` | — | Get all users |
| DELETE | `/admin/users/{id}` | — | Delete user |
| GET | `/admin/users/pending` | — | Get pending users |
| PUT | `/admin/users/{id}/approve` | — | Approve user |
| POST | `/admin/staff/registerDoctor` | `SignUpDto` | Register doctor |
| POST | `/admin/staff/registerReceptionist` | `SignUpDto` | Register receptionist |
| POST | `/admin/staff/registerNurse` | `SignUpDto` | Register nurse |

## [Public information](../backend/src/main/java/com/justynagajdek/healthreservationsystem/controller/PublicInfoController.java)

| Method | Path | Body or query parameter | Operation |
| --- | --- | --- | --- |
| GET | `/api/info` | — | Get welcome message |
