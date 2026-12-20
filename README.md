# Mitra

A Vue 3 Q&A community app built with Vite and Spring Boot.

Members can publish questions with topics, search and sort the question list,
read answers, vote on questions, and add answers. The database also provides
recent and related question suggestions.

## Development

```bash
npm install
npm run dev
```

## Production build

```bash
npm run build
```

## Spring Boot backend

The backend runs on port `8080`.

```bash
cd backend
mvn spring-boot:run
```

The H2 database is file-backed at `backend/data/mitra`. Main API routes:

- `GET /api/questions` — list questions
- `POST /api/questions` — publish a question
- `GET /api/questions/{id}` — read a question, answers, and related questions
- `PUT /api/questions/{id}/vote` — upvote a question
- `POST /api/questions/{id}/answers` — add an answer