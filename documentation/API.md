# ReLoop Market API

Base URL: `http://localhost:8080/api`

All request and response bodies are JSON. Send the JWT as
`Authorization: Bearer <token>`. Errors return `{ "message": "..." }`.
Validation errors return HTTP 400 with `{ "message": "Validation failed", "errors": { "field": "reason" } }`.

| Status | Meaning |
| --- | --- |
| 400 | Invalid input / validation error |
| 401 | Missing or invalid token |
| 403 | Wrong role or not the owner / party |
| 404 | Record not found |
| 409 | Conflicting state or quantity |
| 422 | Semantically invalid business operation |

## Auth

| Method | Endpoint | Body | Notes |
| --- | --- | --- | --- |
| POST | `/auth/register` | `{ name, email, password, role }` | `role` is `SUPPLIER`, `BUYER` or `VERIFIER`. Returns `{ token, id, name, email, role }`. |
| POST | `/auth/login` | `{ email, password }` | Returns JWT and user info. Wrong password → 401. |

## Listings

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| GET | `/materials` | Public | Query: `q, category, type, condition, minQuantity, location, pickup, sort (newest\|oldest\|quantity\|relevance), page, size`. Returns `{ content, totalElements, totalPages, number, size }`. Only shows `ACTIVE`/`RESERVED` listings. |
| GET | `/materials/{id}` | Public | Listing details. 404 when missing. |
| GET | `/materials/my-listings` | Authenticated | All listings owned by the signed-in user. |
| POST | `/materials` | SUPPLIER | Creates a listing (201). Requires `name, category, type, quantity > 0, unit, condition`; `price > 0` when `type=SELL`. Hazardous keywords → 422. |
| PUT | `/materials/{id}` | Owner | Updates listing. 403 if not owner, 409 if quantity is locked by accepted requests or listing is flagged/removed. |
| DELETE | `/materials/{id}` | Owner | Deletes a listing with no history; otherwise removes it from the marketplace and cancels open requests. 409 if quantity is reserved. |
| POST | `/materials/{id}/flags` | Authenticated (not owner) | Body `{ reason, details }`. Creates flag (201), hides listing as `FLAGGED`. |

Listing fields: `name, description, category, type (SELL|DONATE), price, quantity, unit, condition (NEW|GOOD|FAIR|POOR|RECYCLED), composition, dimensions, pickupWindow, location, imageUrl`.
Response also has `availableQuantity, reservedQuantity, status (ACTIVE|RESERVED|FLAGGED|REMOVED), ownerId, ownerName, createdAt, updatedAt`.
Categories: `WOOD, METAL, PLASTIC, TEXTILE, PACKAGING, EQUIPMENT, FIXTURES, PAPER, GLASS, OTHER`.

## Requests and negotiation

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| POST | `/materials/{id}/requests` | Authenticated (not owner) | Body `{ requestedQty, proposedTerms }` (201). 422 when quantity exceeds available quantity. |
| GET | `/requests` | Authenticated | `{ incoming, outgoing }` request lists with history. |
| GET | `/requests/incoming` | Authenticated | Requests on your listings. |
| GET | `/requests/outgoing` | Authenticated | Requests you created. |
| PATCH | `/exchange-requests/{id}` | Supplier or Buyer | Body `{ action, quantity?, terms?, note? }`. Supplier: `ACCEPT`, `REJECT`, `COUNTER`. Buyer: `ACCEPT_COUNTER`, `CANCEL`. 403 if not a party, 409 on invalid state or locked quantity. |

Request lifecycle: `PENDING → COUNTERED → ACCEPTED | REJECTED | CANCELLED`.
Accepting locks the agreed quantity (`availableQuantity -= agreedQty`, `reservedQuantity += agreedQty`) inside a transaction with a row lock, and creates an exchange. Counter offers and all actions are kept in `history` (`request_events`).

## Exchanges and handover

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| GET | `/exchanges` | Authenticated | Exchanges where you are buyer or supplier. |
| GET | `/exchanges/{id}` | Party or VERIFIER | One exchange. |
| POST | `/exchanges/{id}/schedule` | Buyer or Supplier | Body `{ pickupSlot }`. 409 unless status is `SCHEDULED`. |
| POST | `/exchanges/{id}/handover` | Buyer or Supplier | Body `{ quantity, proofUrl?, note? }` (201). Requires a pickup slot (422). Each party confirms their quantity. Equal quantities → `COMPLETED`; different quantities → `DISPUTED`. |
| POST | `/exchanges/{id}/verify` | VERIFIER | Body `{ quantity, note? }`. Resolves `DISPUTED` or `HANDOVER_PENDING` exchanges to `COMPLETED` and records verified quantity. |

Exchange lifecycle: `SCHEDULED → HANDOVER_PENDING → COMPLETED | DISPUTED → COMPLETED` (after verifier review).

## Moderation (VERIFIER only)

| Method | Endpoint | Notes |
| --- | --- | --- |
| GET | `/moderation/flags?status=OPEN` | List flags. Non-verifier → 403. |
| PATCH | `/moderation/flags/{id}` | Body `{ action: APPROVE\|DISMISS, note }`. APPROVE removes the listing and cancels open requests; DISMISS restores the listing. |
| GET | `/moderation/exchanges` | Disputed and pending-handover exchanges. |

## Reports

| Method | Endpoint | Notes |
| --- | --- | --- |
| GET | `/reports/circularity?from=YYYY-MM-DD&to=YYYY-MM-DD&category=WOOD` | Totals, per-category rows, status counts and daily timeline. Only completed exchanges count in `exchangedQty`; only verifier-confirmed completions count in `verifiedQty`. |
| GET | `/reports/circularity.csv` | CSV export of the category table. |
| GET | `/reports/exchanges.csv` | CSV export of exchange records. |

Reports contain platform records only. They do not claim lifecycle emissions savings.

## Issue reports

All endpoints need a JWT. `POST` is for a buyer or supplier who is part of the exchange; `GET /reports/issues` and `PUT .../status` are for VERIFIER only.

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| POST | `/reports/issues` | Buyer or Supplier (party) | Body `{ exchangeId, type, receivedQuantity?, description, evidenceImageUrl? }` (201). `type`: `SHORT_QUANTITY`, `POOR_QUALITY`, `WRONG_MATERIAL`, `NOT_DELIVERED`, `NO_SHOW`, `BUYER_NO_PAYMENT_OR_NO_PICKUP`, `MISBEHAVIOUR`, `OTHER`. One open report per exchange per reporter (409). `SHORT_QUANTITY` and `NOT_DELIVERED` mark the exchange `DISPUTED`. |
| GET | `/reports/issues/mine` | Authenticated | Reports you filed. |
| GET | `/reports/issues/against-me` | Authenticated | Reports filed against you. |
| GET | `/reports/issues?status=OPEN` | VERIFIER | All issue reports, optional status filter (`OPEN`, `UNDER_REVIEW`, `RESOLVED`, `REJECTED`). |
| PUT | `/reports/issues/{id}/status` | VERIFIER | Body `{ status, note? }`. Status: `UNDER_REVIEW`, `RESOLVED` or `REJECTED`. |

Filing a report or changing its status creates notifications for the other party and for verifiers. `GET /dashboard` now also returns `totals.openIssueReports`.

## Uploads

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| POST | `/uploads/images` | Authenticated | Multipart field `file` (max 5 MB, JPG/PNG/WEBP). Returns `{ url }` for use as `imageUrl`. Files are served at `/uploads/{filename}`. |

## Broadcast requests

All endpoints need a JWT. `GET /broadcasts/suppliers-preview`, `POST /broadcasts`, `GET /broadcasts/mine` and `POST /broadcasts/recipients/{id}/select` are for BUYER. `GET /broadcasts/incoming` and `PUT /broadcasts/recipients/{id}/respond` are for SUPPLIER.

| Method | Endpoint | Role | Notes |
| --- | --- | --- | --- |
| GET | `/broadcasts/suppliers-preview?category=&location=&area=` | BUYER | Matching suppliers (name, business, location, active listing count). |
| POST | `/broadcasts` | BUYER | Body `{ materialName, category, quantity, unit, conditionGrade?, location, areaFilter?, neededBy?, note?, supplierIds? }` (201). Auto-selects matching suppliers unless `supplierIds` given. Notifies each supplier. 422 if no matching or selected supplier. |
| GET | `/broadcasts/mine` | BUYER | Own broadcasts with per-supplier responses. |
| GET | `/broadcasts/incoming` | SUPPLIER | Requests sent to this supplier. |
| PUT | `/broadcasts/recipients/{id}/respond` | SUPPLIER | Body `{ status: ACCEPTED|DECLINED, quoteQuantity?, note? }`. Notifies the buyer. |
| POST | `/broadcasts/recipients/{id}/select` | BUYER | Picks an accepted supplier and creates an exchange (reserves quantity with row lock). Marks broadcast FULFILLED and other recipients DECLINED. |

`GET /dashboard` now also returns `totals.openBroadcasts`.

## Profile, dashboard and notifications

| Method | Endpoint | Notes |
| --- | --- | --- |
| GET | `/profile` | User + business profile. |
| PUT | `/profile` | Body `{ name, organizationName, businessType, serviceArea, contactPhone, role? }`. Role can switch between `SUPPLIER` and `BUYER`; verifier stays verifier. |
| GET | `/dashboard` | Role-aware totals and recent listings. |
| GET | `/notifications` | `{ unread, items }` (latest 50). |
| PATCH | `/notifications/{id}/read` | Mark one as read. |
| PATCH | `/notifications/read-all` | Mark all as read. |

## Health

`GET /api/health` returns `200` with `Material-Mitra Backend is Running!`.
