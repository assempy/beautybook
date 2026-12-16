# BeautyBook

Online booking platform for independent beauty professionals and their clients (Almaty).
A client finds a master, chooses a service and a free time slot and books it without writing a message.
A master manages services, working hours and requests in one place.

Team: Assem Makhatova, Dadenov Abulkhair (IT3-2403CS)

## Technology stack

| Part | Technology |
|---|---|
| Backend | Java 17+, Spring Boot 3.2, Spring Web, Spring Data JPA (Hibernate), Validation |
| Security | Spring Security, JWT (jjwt), BCrypt password hashing, roles CLIENT / MASTER / ADMIN |
| Database | PostgreSQL |
| Frontend | React 18, React Router, Vite |
| Tests | JUnit 5 (slot generation and phone format), Postman collection |

## Functional requirements

| ID | Requirement | Where |
|---|---|---|
| FR1 | Registration by phone and password, login, logout, BCrypt hash, roles | `AuthService`, `SecurityConfig`, `JwtAuthFilter`, Login/Register pages |
| FR2 | Master mode in the same account, master profile, switch between client and master views | `MasterService.createProfile`, Become a master page, account menu |
| FR3 | Services: create, edit, delete (name, duration, price) | `MasterService`, Services page |
| FR4 | Working hours per day, days off, exceptions; free slots are generated | `SlotService`, `SlotCalculator`, Schedule page |
| FR5 | Public catalog with search and filters, readable master URL `/masters/zulfiya-k` | `CatalogService`, Catalog and Master pages |
| FR6 | Booking with double booking protection | `BookingService.create` |
| FR7 | Confirmation workflow: PENDING, CONFIRMED, DECLINED, CANCELLED, COMPLETED | `BookingService`, Dashboard, Bookings pages |
| FR8 | Cancel and reschedule up to 12 hours before the start | `BookingService.cancel / reschedule`, My bookings page |
| FR9 | Reminders 24 hours before (scheduled task) | `BookingScheduler`, `BookingService.runScheduledJobs`, Notifications page |
| FR10 | Master dashboard: today, pending requests, free slots, history | `BookingService.getDashboard`, Dashboard page |
| FR11 | Reviews after a completed appointment | `ReviewService`, My bookings and Master pages |
| FR12 | Administration: hide master profiles, statistics | `AdminService`, Admin page |

## Architecture

```
React (localhost:5173) --fetch + JWT--> Controller --> Service --> Repository --> PostgreSQL
                                        (localhost:8080)
```

```
backend/src/main/java/app
  config/       SecurityConfig, WebConfig (uploads), DataSeeder (demo data, double booking index)
  security/     JwtService, JwtAuthFilter, AppUserDetailsService
  controller/   AuthController, CatalogController, BookingController, MasterController,
                NotificationController, AdminController
  service/      AuthService, CatalogService, SlotService, BookingService, MasterService,
                ReviewService, NotificationService, AdminService, BookingScheduler,
                FileStorageService, CurrentUserService, DtoMapper
  repository/   Spring Data JPA interfaces
  entity/       User, MasterProfile, ServiceItem, WorkingHours, DayOff, Booking, Review, Notification
  dto/          request and response classes (entities are never returned to the client)
  exception/    GlobalExceptionHandler (@RestControllerAdvice), NotFound/BadRequest/Conflict/Forbidden
  util/         SlotCalculator, PhoneUtil, SlugUtil, Formats

frontend/src
  api.js              all HTTP requests
  context/            AuthContext (user, JWT, client/master mode)
  components/         Navbar, SlotPicker, Modal, Toast, RequireAuth, ...
  pages/              Catalog, Master, BookingConfirm, MyBookings, Login, Register, HowItWorks,
                      Notifications, BecomeMaster
  pages/master/       Dashboard, Schedule, Services, MasterBookings, Profile
  pages/admin/        AdminPage
```

### Security
- Passwords are stored only as BCrypt hashes.
- After login the server returns a JWT. React sends it in `Authorization: Bearer <token>`.
- `JwtAuthFilter` checks the token on every request and loads the user's roles.
- Access rules in `SecurityConfig`: catalog is public, `/api/master/**` needs ROLE_MASTER,
  `/api/admin/**` needs ROLE_ADMIN, everything else needs login.

### Double booking protection
1. `BookingService` locks the master row (`SELECT ... FOR UPDATE`), so two requests for one master are processed one after another.
2. Inside the same transaction it checks that the slot is still free (working hours, days off, other bookings).
3. A partial unique index `(master_id, start_time) WHERE status IN ('PENDING','CONFIRMED')` is the last line of defence in PostgreSQL. Cancelled bookings do not block the slot.

## How to run

### 1. Database
Create the database in pgAdmin (Query Tool on `postgres`):
```sql
CREATE DATABASE beautybook;
```
Tables are created by Hibernate. Demo data is added on the first start.

### 2. Backend
1. Open the `backend` folder in IntelliJ IDEA (File > Open), wait for Maven.
2. Run > Edit Configurations > Application > Environment variables: `DB_PASSWORD=your_postgres_password`
3. Run `Application.java`. The API starts on http://localhost:8080

### 3. Frontend
Requires Node.js LTS.
```
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

## Demo accounts

| Role | Phone | Password |
|---|---|---|
| Client | +7 701 234 56 78 | password1 |
| Master (Zulfiya K.) | +7 701 111 00 01 | password1 |
| Master (Roza A.) | +7 701 111 00 02 | password1 |
| Admin | +7 700 000 00 00 | admin123 |

## Main endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Registration and login (returns JWT) |
| GET | /api/masters?q=&category=&district= | Catalog with search and filters |
| GET | /api/masters/{slug} | Public master page |
| GET | /api/masters/{slug}/days, /slots | Free days and free time slots |
| POST | /api/bookings | Create a booking request |
| GET | /api/bookings/my | My bookings |
| POST | /api/bookings/{id}/cancel, /reschedule, /review | Client actions |
| POST | /api/master/profile | Turn on master mode |
| GET/PUT | /api/master/schedule, /api/master/days-off | Working hours and days off |
| GET/POST/PUT/DELETE | /api/master/services | Services |
| GET | /api/master/dashboard, /api/master/bookings | Dashboard and history |
| POST | /api/master/bookings/{id}/confirm, /decline, /complete | Master actions |
| GET | /api/notifications | Notifications and reminders |
| GET/POST | /api/admin/stats, /api/admin/masters/{id}/hide | Administration |

Error responses: 400 (validation), 401 (not logged in / wrong password), 403 (no access),
404 (not found), 409 (slot taken, duplicate phone, duplicate review).

The Postman collection is in `postman/BeautyBook.postman_collection.json`.
