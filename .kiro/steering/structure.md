---
inclusion: always
---
# Project Structure

## Repository

- **Type**: Single repo (Monorepo — frontend + backend)
- **Root**: workspace root มี 2 โปรเจกต์หลัก: frontend (Angular) และ backend (Spring Boot)

## Key Directories

| Directory | Purpose |
|-----------|---------|
| frontend/ | Angular SPA project |
| backend/ | Spring Boot REST API project |
| .kiro/specs/take-it-clean/ | AI-DLC spec artifacts |
| .aidlc/workflow/take-it-clean/ | AI-DLC workflow state |

Directory structure จะถูกกำหนดในช่วง Design phase (Phase 4)

## Key Files

| File | Purpose |
|------|---------|
| frontend/package.json | Angular dependencies และ scripts |
| backend/pom.xml | Spring Boot dependencies |
| backend/src/main/resources/application.yml | Spring Boot configuration |

รายละเอียด key files จะถูกกำหนดในช่วง Design phase (Phase 4)

## Entry Points

Entry points จะถูกกำหนดในช่วง Design phase (Phase 4)
