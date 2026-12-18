# Database

MariaDB / MySQL schema for ReLoop Market (Material-Mitra).

## Files

| File | Purpose |
| --- | --- |
| `schema.sql` | Full relational schema (tables, keys, indexes, FK constraints). |
| `seed.sql` | Representative demo accounts and listings. Demo password: `Demo@1234`. |

The Spring Boot app also runs with `spring.jpa.hibernate.ddl-auto=update`, so
the new tables and columns are created automatically on startup.

## Tables

| Table | Purpose |
| --- | --- |
| `users` | Accounts with role: `SUPPLIER`, `BUYER` or `VERIFIER`. |
| `business_profiles` | Organisation details for a user (1:1). |
| `materials` | Material listings: category, composition, dimensions, quantity, unit, condition grade, pickup window, status, available and reserved quantity. |
| `exchange_requests` | Buyer requests and negotiation state (`PENDING`, `COUNTERED`, `ACCEPTED`, `REJECTED`, `CANCELLED`). |
| `request_events` | Audit history of each request action (created, counter, accepted, rejected, cancelled). |
| `exchanges` | Accepted requests with agreed quantity, pickup slot, handover status and both parties' quantity confirmations. |
| `handover_proofs` | Handover proof with final quantity and verifier review fields. |
| `listing_flags` | Reports on listings (`OPEN`, `APPROVED`, `DISMISSED`). |
| `notifications` | In-app alerts for request, exchange, moderation and verification events. |

## Key relations

- One user has zero or one business profile.
- One supplier has many material listings.
- One listing has many exchange requests, flags and notifications via request events.
- One exchange request has zero or one exchange (unique `request_id`).
- One exchange has zero or one handover proof (unique `exchange_id`).

## Business rules enforced in the database layer

- `available_quantity` + `reserved_quantity` is kept in sync with `quantity`.
- Accepting a request locks quantity with a row-level `SELECT ... FOR UPDATE`
  on the listing, so two buyers cannot reserve the same remaining quantity.
- A listing with reserved quantity cannot be deleted or have its quantity changed.
- Verified exchanged quantity is only recorded on `handover_proofs` after a
  verifier review.

## Reset for a clean demo

```sql
DROP DATABASE IF EXISTS material_mitra;
CREATE DATABASE material_mitra CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- then run schema.sql, seed.sql
```
