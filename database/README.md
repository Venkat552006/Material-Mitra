# Database

Database layer for Material-Mitra. The design uses MySQL.

## Main tables

| Table | Purpose |
| --- | --- |
| `users` | User accounts and roles (Supplier, Buyer, Verifier) |
| `business_profiles` | Company details for a user |
| `material_listings` | Materials offered by suppliers |
| `listing_images` | Images for a listing |
| `listing_flags` | Reports on a listing |
| `exchange_requests` | Buyer requests and their status |
| `exchanges` | Accepted requests with pickup slot and status |
| `handover_proofs` | Handover confirmation from both parties |
| `disputes` | Exchange disputes and their resolution |

## Key relations

- One user has one business profile.
- One supplier user has many material listings.
- One listing has many images and many exchange requests.
- One exchange request creates zero or one exchange.
- One exchange has zero or one handover proof and many disputes.

## Status

The schema, migrations and seed data are not added yet. The full entity design
is in `documentation/ER-Diagram.png`.
