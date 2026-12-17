# Frontend

Web app for Material-Mitra. It has one dashboard for each role: Supplier, Buyer
and Verifier.

## Planned stack

- React + Vite
- React Router
- Tailwind CSS
- Lucide React icons
- Recharts charts

## Pages

| Page | Roles |
| --- | --- |
| Dashboard | All |
| Material Listings | All |
| Search Materials | Supplier, Buyer |
| Exchange Requests | Supplier, Buyer |
| Exchanges | All |
| Pickup Scheduling | Supplier, Buyer |
| Handover Confirmation | Supplier, Buyer |
| Verification | Verifier |
| Reports and Analytics | All |
| Settings | All |

## Main flow

1. Supplier creates a listing. It starts as "Pending Verification".
2. Verifier approves the listing.
3. Buyer finds the listing and sends an exchange request.
4. Supplier accepts the request. This creates an exchange and a pickup.
5. Buyer and Supplier confirm the handover.
6. Verifier verifies the exchange and completes it.

## Run locally

```bash
npm install
npm run dev
```

## Status

The current UI demo is in the `Hackathon/` folder at the repository root. It
uses sample data in memory. Move it here and connect it to the backend API when
the API is ready.
