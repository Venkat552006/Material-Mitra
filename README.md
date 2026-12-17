# Material-Mitra

Material-Mitra is a B2B marketplace for reusable materials. Suppliers list reusable
materials, buyers request them, and verifiers check listings, handovers and disputes.

## Folder structure

```
Material-Mitra/
├── backend/         # Backend API (Spring Boot)
├── frontend/        # Web app (React + Vite)
├── database/        # Database schema and seed data
├── documentation/   # Use case, ER, architecture and workflow diagrams
├── README.md
└── .gitignore
```

## Roles

| Role | Main actions |
| --- | --- |
| Supplier | Create and update listings, accept or reject requests, make counter offers, schedule pickups, confirm handover |
| Buyer | Search and filter materials, request a quantity, reply to counter offers, report listings, confirm handover |
| Verifier | Review flagged listings, approve or reject listings, verify exchanges, resolve disputes, view reports |

## Documentation

| File | Content |
| --- | --- |
| `documentation/Use-Case.png` | Use case diagram (source: `Use-Case.puml`) |
| `documentation/ER-Diagram.png` | Entity relationship diagram (source: `ER-Diagram.puml`) |
| `documentation/Architecture.png` | Logical system architecture (source: `Architecture.drawio`) |
| `documentation/Workflow.png` | Exchange workflow from listing to completion |

## Next steps

1. Read `backend/README.md`, `frontend/README.md` and `database/README.md`.
2. Set up the database from the schema in `database/`.
3. Run the backend API, then run the frontend app.
