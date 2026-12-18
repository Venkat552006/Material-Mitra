# ReLoop Market (Material-Mitra)

A B2B-style circular-economy marketplace for reusable materials. Suppliers list
offcuts, packaging, fixtures and equipment. Buyers request quantities, negotiate,
reserve stock, schedule pickups and confirm handovers. Verifiers review flagged
listings and disputed handovers. Reports separate listed, reserved, exchanged and
verified quantities.

**Tagline:** Give reusable materials a second life through trusted local exchange.

## Features

- JWT authentication and role-based access (`SUPPLIER`, `BUYER`, `VERIFIER`).
- Structured listings: category, composition, dimensions, quantity + unit,
  condition grade, photos (image URL), location, pickup window, availability.
- Server-side search, filters, sorting and pagination.
- Request negotiation: request, counter offer, accept, reject, cancel, with full history.
- Transaction-safe quantity reservation. Accepted requests lock the agreed quantity.
- Exchange scheduling and two-party handover confirmation. Quantity mismatch goes
  to `DISPUTED` for verifier review.
- Moderation: flag listings, verifier approves (removes listing) or dismisses.
- Circularity reports by date, category and status, with CSV exports.
- In-app notifications, role-aware dashboards, business profile, audit timestamps.
- Global JSON error handling and Bean Validation with field-level errors.
- Animated responsive UI with React + React Router + Axios.

## Tech stack

- Backend: Java 21, Spring Boot 4.2.1, Spring Web, Spring Security, JWT (jjwt),
  Spring Data JPA / Hibernate, Bean Validation, MariaDB/MySQL.
- Frontend: React 19, Vite, React Router 7, Axios, custom animated CSS.
- Database: MariaDB 11 (`material_mitra`).

## Project structure

```
├── backend/         # Spring Boot API
├── frontend/        # React + Vite web app
├── database/        # schema.sql, seed.sql, README
├── documentation/   # ER, use case, architecture, workflow, API.md, Postman collection
└── README.md
```

## Run locally

### 1. Database

MariaDB must run on `localhost:3306` with the `material_mitra` database.
Connection settings are in `backend/material-mitra-backend/src/main/resources/application.properties`.

Optional clean setup:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p material_mitra < database/seed.sql
```

Seed demo accounts (password `Demo@1234`): `supplier@reloop.local`,
`buyer@reloop.local`, `verifier@reloop.local`.

### 2. Backend (port 8080)

```bash
cd backend/material-mitra-backend
./mvnw spring-boot:run
```

### 3. Frontend (port 5173)

```bash
cd frontend
npm run dev
# if npm is unavailable: ./node_modules/.bin/vite
```

Open `http://localhost:5173`. The API base URL defaults to
`http://localhost:8080/api`; override it with `VITE_API_URL` in `frontend/.env`.

## Main screens

| Route | Screen |
| --- | --- |
| `/login`, `/register` | Authentication with role selection |
| `/dashboard` | Role-aware dashboard with live totals |
| `/browse-materials` | Marketplace search, filters, pagination, request and flag forms |
| `/add-material`, `/edit-material/:id` | Supplier listing editor |
| `/my-listings` | Supplier listing management |
| `/orders` | Incoming/outgoing requests, negotiation, exchanges, pickup, handover |
| `/moderation` | Verifier flag queue and disputed handover review |
| `/reports` | Circularity report with category bars and CSV export |
| `/profile` | Account and business profile, role switch |

## Business rules implemented

- Listing requires unit, condition grade and positive quantity.
- Buyer cannot request or reserve more than available quantity.
- Only the supplier can edit or delete a listing; accepted quantity locks quantity.
- Accepting a request locks quantity in a transaction with a row lock, so two
  buyers cannot reserve the same remaining quantity.
- Completed exchange requires both parties' confirmation or verifier review.
- Hazardous/restricted material keywords are rejected (422).
- Reports count only completed exchanges in exchanged quantity and only
  verifier-confirmed completions in verified quantity.

## API documentation

- `documentation/API.md` — endpoints, roles, request/response behaviour and status codes.
- `documentation/ReLoop-Market.postman_collection.json` — Postman collection with error cases.
- `GET /api/health` — health check.

## Test summary

- Backend compiles offline: `./mvnw -o -q compile` (exit 0).
- Frontend production build: `./node_modules/.bin/vite build` (exit 0).
- API workflow script on test port 8081: 51 checks passed (auth, roles, validation,
  negotiation, over-allocation, handover mismatch, moderation, reports, CSV,
  dashboard, notifications, profile). Test data was removed afterwards.
- Maven unit tests could not run offline because the local Maven cache is missing
  surefire plugin dependencies.

## Notes and limitations

- Notifications update within 20–15 seconds by polling; the prototype does not use
  WebSocket push.
- No payment gateway. Not a regulated waste-disposal service.
- Distance-based filtering is not implemented; location and pickup filters are
  text based.
- Reports count platform records only and do not claim lifecycle emissions savings.
- Image upload is by URL; no external file-storage adapter is configured.
