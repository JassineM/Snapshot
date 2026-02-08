# WebX - Web-Based Application Systems 

[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/PHQLBNmm)
[![Open in Visual Studio Code](https://classroom.github.com/assets/open-in-vscode-2e0aaae1b6195c2367325f4f02e2d04e9abb55f0b24a779b69b11b9e10269abc.svg)](https://classroom.github.com/online_ide?assignment_repo_id=21911813&assignment_repo_type=AssignmentRepo)

---

## 1. Project Overview

This project is developed as part of the course **Web-Based Application Systems**.
The goal is to design and implement a **distributed, service-oriented web application**
for managing students, study programs and grade calculations based on official
examination regulations.

The system follows a **microservice-oriented architecture** and demonstrates
different inter-process communication (IPC) technologies such as **REST, GraphQL
and gRPC**, as required by the course.

---

## 2. Academic Context & Examination Regulations

The project is based on real examination regulations (Prüfungsordnungen),
which define the structure of study programs, modules and grade calculation rules.

The following regulations are used as concrete examples:

- **Architecture – Bachelor (BA)**  
  [Architecture 1 BA – Examination Regulation](https://www.frankfurt-university.de/fileadmin/standard/Aktuelles/Amtliche_Mitteilungen/Akademische_Satzungen/Studien-_und_Pruefungsordnungen/Fachbereich_1/Architektur_BA/PO_B_Architektur__Lesefassung_25.10.2023_.pdf)

- **Suchttherapie und Sozialmanagement – Master (MA)**  
  [Suchttherapie & Sozialmanagement MA – Examination Regulation](https://www.frankfurt-university.de/fileadmin/standard/Aktuelles/Amtliche_Mitteilungen/Akademische_Satzungen/Studien-_und_Pruefungsordnungen/Fachbereich_4/Suchttherapie_und_Sozialmanagement_MA_2015/PO_M_Suchttherapie_u_Sozialmanagement_Suchthilfe__Lesefassung_10-07-2019_.pdf)

These regulations serve as the **domain foundation** for:
- module definitions
- credit points (ECTS)
- weighting factors
- final grade calculation logic

---

## 3. System Goals

The system aims to:

- manage users and roles (students, lecturers, examination office)
- manage study programs, modules and examination regulations
- capture and validate grades
- calculate final and average grades according to official rules
- demonstrate clean service boundaries and data ownership
- use multiple IPC technologies in a meaningful way

---

## 4. High-Level Architecture

The application is designed as a **distributed system** consisting of multiple services,
each with its own responsibilities and data storage.

Core architectural principles:
- database-per-service
- single source of truth per domain
- communication only via defined APIs
- no shared persistence between services

A detailed IPC and service interaction diagram is maintained separately and
updated as part of Milestone 2.

---

## 5. Services & Responsibilities (High-Level)

Planned core services include:

- **Identity & Access Service**  
  User accounts, roles and authentication data

- **Tenant & Program Service**  
  Study programs, modules, ECTS, weighting factors and PO versions

- **Grade Capture Service**  
  Grade entries, validation, attempts and audit trail

- **Calculation Service**  
  Computation of final and average grades based on grades and PO data

- **API Gateway / UI Service**  
  Single entry point for clients, routing and aggregation

Detailed service boundaries and data ownership are documented as part of
Milestone 2.

---

## 6. Inter-Process Communication (IPC)

The system intentionally uses different IPC technologies:

- **REST**  
  For CRUD-style operations and external client interaction

- **GraphQL**  
  For hierarchical and aggregated queries (e.g. programs, modules, grades)

- **gRPC**  
  For internal, performance-critical service-to-service communication
  (e.g. grade calculation)

The choice of protocol per interaction is documented and justified
in the project concept.

---

## 7. Milestones & Project Status

The project is developed incrementally following defined milestones.

| Milestone | Description | Status |
|----------|-------------|--------|
| M1 | Project Planning | completed |
| M2 | Project Concept & Architecture | completed |
| M3 | Service Implementation | completed |
| M4 | Integration & Gateway | in progress |
| M5 | API-Gateway | planned |
| M6 | Walking Skeleton | planned |
| M7 | Finalization & Documentation | planned |

This table is updated continuously to reflect the current project state.

---

## 8. Weekly Progress Log (Living Section)

This section is intentionally lightweight and updated regularly
to document ongoing progress and architectural decisions.

### Week 1
- Initial project setup
- Selection of examination regulations
- First architectural discussions

### Week 2
- IPC depiction and visualization
- Initial service boundary discussions

### Week 3
- Implementation of core service logic, including multi-tenancy support, grade calculation, and user & role management
- Introduction of centralized error handling and logging across all services to ensure consistent behavior and better observability
- Addition of basic test coverage for critical functionality such as grade calculation

### Week 4
- Continued work on the tasks defined in week 3  
- Further implementation of core service logic and supporting infrastructure  
- Progress on testing and project documentation

### Week 5
- Started Milestone 4 and aligned the implementation with its goals
- Improved conceptual understanding of the system architecture, especially regarding service interaction and IPCs
- Defined and refined the architecture of inter-process communications (IPCs) between services
- Implemented the Grade Capture Service as a core functional component
- Added a minimum non-graphical interface to validate functionality
- Integrated an end-to-end test suite to verify system behavior across services
- Continued project coordination and documentation, including the fifth meeting protocol

### Week 6
- Created Swagger-like API documentation for all services to improve understanding and support upcoming implementations
- Clarified service responsibilities and interfaces through consistent API documentation
- Implemented REST-based and gRPC-based IPCs for the Grade Capture and Grade Calculator services
- Established a clearer foundation for further service integration and extension

### Week 7
-upcomming- 

Ongoing project coordination and documentation, including meeting protocols
*(Further weekly updates will be added here.)*

---

## 9. Decision Log (Lightweight)

Key architectural and technical decisions are documented briefly
to ensure transparency and traceability.

- **Decision:** Database per service  
  **Reason:** Clear data ownership and loose coupling

- **Decision:** Use gRPC for grade calculation  
  **Reason:** Internal service communication, performance and type safety

---

## 10. How to Run (Initial)

Detailed setup and run instructions will be added once the first
services are implemented.

---

## 11. Contributors

This project is developed collaboratively as part of a university team project.
Individual responsibilities and contributions evolve over time and are reflected
in commit history and documentation updates.
