# Helpdesk Service

REST API для обработки заявок технической поддержки. Java + Kotlin.

## Стек

<p align="left">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/PostgreSQL-15-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge&logo=flyway&logoColor=white" alt="Flyway" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
  <img src="https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=github-actions&logoColor=white" alt="GitHub Actions" />
  <img src="https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black" alt="Swagger" />
</p>

## Запуск

```bash
docker compose up --build -d
```
- API: ``http://localhost:8080``
- Swagger: ``http://localhost:8080``
- Health Check: ``http://localhost:8080/actuator/health``

## API 

- ``POST /api/tickets`` - Создать заявку
- ``GET /api/tickets/{id}`` — Получить заявку
- ``PATCH /api/tickets/{id}/status`` — Сменить статус
- ``GET /api/tickets`` — Фильтрация и пагинация
- ``GET /api/reports/summary`` — Статистика

## Бэкап
**Создать:**
```bash
docker exec -t helpdesk-db pg_dump -U postgres -d helpdesk > backup.sql
```

**Восстановить**
```bash
cat backup.sql | docker exec -i helpdesk-db psql -U postgres -d helpdesk
```

## CI/CD
GitHub Actions: сборка, тесты, пуш образа в ``ghcr.io`` с тегом по SHA коммита

## Откат
```bash
docker stop helpdesk-app
docker rm helpdesk-app
docker run -d --name helpdesk-app -p 8080:8080 -e DB_URL=jdbc:postgresql://db:5432/helpdesk ghcr.io/laskez/helpdesk:<SHA>
```

## Диагностика

БД недоступна: ``docker ps`` (проверить контейнер ``helpdesk-db```)

Health check fail: docker logs helpdesk-app

Ошибка миграции: Проверить ``src/main/resources/db/migration/``

## Статус CI/CD и образ

*   [Успешный запуск пайплайна](https://github.com/laskez/helpdesk/actions/runs/47583915147)
*   Docker Image: `ghcr.io/laskez/helpdesk:sha-9d2d1a7`