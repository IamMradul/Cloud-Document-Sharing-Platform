# Cloud Document Sharing Platform

Local-only full-stack document sharing platform built with:

- React 18 + TypeScript + Vite
- Spring Boot 3 + Spring Security 6
- PostgreSQL, Redis, MinIO
- Docker Compose for all infrastructure

## Start

1. Start the stack: `docker compose up --build`
2. Open the frontend at `http://localhost:5173`
3. Open API docs at `http://localhost:8080/swagger-ui.html`

## Services

- Frontend: `frontend`
- Backend: `backend`
- PostgreSQL: `postgres`
- Redis: `redis`
- MinIO: `minio`
