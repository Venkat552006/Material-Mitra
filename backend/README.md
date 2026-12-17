# Backend

Backend API for Material-Mitra. It handles users, roles, listings, exchange
requests, exchanges, handovers, flags, disputes and reports.

## Planned stack

- Java 21 + Spring Boot
- Spring Security with JWT authentication
- Spring Data JPA + Hibernate
- MySQL database
- Maven

## Planned modules

| Module | Responsibility |
| --- | --- |
| Auth | Register, login, issue and check JWT tokens |
| Users | User profile and business profile |
| Listings | Create, update, list, search and flag material listings |
| Requests | Exchange request, counter offer, accept and reject |
| Exchanges | Exchange record, pickup slot and status changes |
| Handover | Handover proof from both parties and verifier confirmation |
| Verification | Approve or reject listings, verify exchanges, resolve disputes |
| Reports | Counts, totals and charts for circularity reports |

## Role rules

- Only a **Supplier** can create and update listings.
- Only a **Buyer** can send an exchange request.
- Only the **Supplier** of a listing can accept or reject its requests.
- Only a **Verifier** can approve listings, verify exchanges and resolve disputes.

## Security

- All endpoints except register and login need a valid JWT token.
- Secrets and service keys stay on the server.
- The server checks identity, role and input on every request.

## Status

No backend code is written yet. This folder is a placeholder for the API.
