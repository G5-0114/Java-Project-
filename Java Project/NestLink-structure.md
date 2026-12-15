# Structure

## Folders
```
NestLink/
├── src/        16 Java files
├── database/   schema and sample data (19 tables)
└── docs/       report, diagrams, prototype
```

## Architecture
```mermaid
flowchart TD
  U([Resident]) --> M[Main: login and menus]
  M --> A[AccountDAO]
  M --> MM[ModuleMenu: forms and checks]
  M --> R[ReportService]
  MM --> C[ModuleConfig and ModuleField]
  MM --> D[DatabaseOperations]
  D --> RD[ResidentDAO]
  D --> MD[MaintenanceRequestDAO]
  R --> MD
  RD -. implements .-> I["CrudDAO#lt;T#gt;"]
  MD -. implements .-> I
  A --> DB[DBConnection]
  D --> DB
  RD --> DB
  MD --> DB
  DB --> S[(MySQL)]
```

## Database relationships
```mermaid
erDiagram
  residents ||--o| user_accounts : has
  residents ||--o{ notices : posts
  residents ||--o{ maintenance_requests : raises
  residents ||--o{ events : organises
  residents ||--o{ event_attendees : sends
  events ||--o{ event_attendees : receives
  residents ||--o{ polls : creates
  polls ||--o{ poll_options : offers
  poll_options ||--o{ poll_votes : gets
  residents ||--o{ poll_votes : casts
  residents ||--o| service_providers : "may be"
  service_providers ||--o{ local_services : provides
  residents ||--o{ visitors : expects
  residents ||--o{ deliveries : receives
  residents ||--o{ lost_found_items : reports
  residents ||--o{ marketplace_listings : sells
  residents ||--o{ community_help_requests : requests
  residents ||--o{ pets : owns
  residents ||--o{ pet_posts : writes
  pets ||--o{ pet_posts : features
  residents ||--o{ safety_reports : files
```
