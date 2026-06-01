# FinTrack

Full-stack personal finance management application.

## Tech Stack

### Frontend
- **Next.js 16** — React framework with App Router
- **Tailwind CSS 4** — Utility-first styling
- **shadcn/ui** — Component library (Radix + Tailwind)
- **Recharts** — Data visualization
- **TypeScript**

### Backend (`fintrack-api/`)
- **Java 21** + **Spring Boot 3.2.5**
- **Spring Security** — JWT + Refresh Token authentication
- **Spring Data JPA** + Hibernate
- **MySQL 8**
- **Docker + Docker Compose**

## Getting Started

### Frontend

```bash
pnpm install
pnpm dev
```

Open [http://localhost:3000](http://localhost:3000).

### Backend

```bash
cd fintrack-api
cp .env.example .env
docker compose up -d
```

API available at [http://localhost:8080](http://localhost:8080).

See [fintrack-api/README.md](fintrack-api/README.md) for full API documentation.

## Project Structure

```
├── app/                  # Next.js App Router pages
├── components/           # React components
│   └── ui/              # shadcn/ui components
├── hooks/               # Custom React hooks
├── lib/                 # Utility functions
├── public/              # Static assets
├── fintrack-api/        # Spring Boot REST API
│   ├── src/main/java/   # Java source code
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── README.md        # API documentation
├── package.json
└── tsconfig.json
```

## License

Private project.
