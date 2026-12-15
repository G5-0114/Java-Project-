# NestLink: project report
Aarush Sharma · Programming in Java (25CSE0202)

## Problem
Housing societies often track complaints, visitors, events and notices on paper or in chat groups, where things get lost. NestLink keeps them in one database with a login for each resident.

## Objectives
- One place for society records, with per-resident accounts
- Input that is checked before it reaches the database
- Practical use of OOP, collections, streams and JDBC

## Design
Menus (`Main`, `ModuleMenu`) call a data layer (`DatabaseOperations` and DAOs), which talks to MySQL. Residents and maintenance requests have typed DAOs behind `CrudDAO<T>`. The other 16 record types are driven by table metadata (`ModuleConfig`, `ModuleField`). See the [diagrams](STRUCTURE.md).

## Java concepts used
| Concept | Where |
|---|---|
| Interface, generics, polymorphism | `CrudDAO<T>` and its two DAOs |
| Custom exception | `InvalidInputException` |
| PriorityQueue, TreeMap, 2-D array, streams | `ReportService` |
| Comparable | `MaintenanceRequest` |
| PreparedStatement, ResultSet, transactions | DAO classes |

## Testing
Manual tests, run on MariaDB 10.11 with JDK 21.

| Test | Result |
|---|---|
| Register with a sample resident's details | Account linked to that resident |
| Mobile number with fewer than 10 digits | Rejected |
| Invalid priority or impossible date | Rejected with the expected format |
| Change another resident's request | Blocked |
| Duplicate house number | Friendly error |
| RSVP to a missing event | Friendly error |
| Database stopped | Error message, no crash |

## Limitations
Passwords use unsalted SHA-256, there is no admin role, and each call opens a new connection.

## Future work
Salted password hashing, roles, connection pooling, JUnit tests, and activity logging and CSV export.
