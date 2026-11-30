
Cloud-Native TaskFlow is developed incrementally, with a focus on working features, automation, security, and operational reliability.

| **Phase** | **Scope** | **Status** |
|---|---|---|
| 1 | User Service, PostgreSQL and database migrations | Completed |
| 2 | Docker containerization and Docker Compose | Completed |
| 3 | Automated unit and controller tests | Completed |
| 4 | Kubernetes deployment and configuration | In Progress |
| 5 | Project Service and Task Service | Planned |
| 6 | API Gateway and application security | Planned |
| 7 | Angular Workspace | Planned |
| 8 | Platform Hub and Service Catalog | Planned |
| 9 | Terraform and Ansible automation | Planned |
| 10 | Helm, Argo CD and GitOps | Planned |
| 11 | CI/CD and DevSecOps | Planned |
| 12 | Observability and Operations Center | Planned |
| 13 | GKE deployment | Future |

### Current Implementation

The first working backend component is the **User Service**, built with Java 21 and Spring Boot.

Implemented capabilities:

- RESTful user CRUD operations.
- PostgreSQL 17 integration.
- Database schema migrations with Flyway.
- Request validation and DTOs.
- Centralized exception handling.
- Duplicate email and user-not-found handling.
- 18 automated tests passing (9 service tests, 8 controller tests, 1 application context test).
- Multi-stage Docker build.
- Non-root container execution.
- Docker Compose orchestration.
- PostgreSQL persistent volume.
- Container health checks.
- Spring Boot Actuator health, liveness and readiness endpoints.

### Current Development Focus

The current milestone is setting up a local Kubernetes environment and preparing the User Service for deployment.

Planned Kubernetes work:

- Kubernetes Namespace, ConfigMap and Secret.
- Deployment and Service manifests.
- Liveness and readiness probes.
- Persistent PostgreSQL deployment strategy.

The roadmap will evolve as new components and platform capabilities are implemented.
