# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**CarBata** is a B2B SaaS platform for vehicle rental businesses. It provides an all-in-one operating system for managing fleets, drivers, bookings, branches, finances, maintenance, and real-time operations. The architecture follows a monorepo structure with separate frontend (Next.js/React), backend (Node.js/Express), and mobile (React Native) applications.

**Target Users**: Vehicle rental businesses of varying sizes (Starter: 25 vehicles → Enterprise: unlimited)

## Repository Structure

```
car_bata_software/
├── apps/
│   ├── web/                 # Next.js frontend dashboard
│   │   ├── src/
│   │   │   ├── app/         # App router pages (Next.js 13+)
│   │   │   ├── components/  # Reusable UI components
│   │   │   ├── hooks/       # Custom React hooks
│   │   │   ├── services/    # API client utilities
│   │   │   ├── store/       # State management (Redux/Zustand)
│   │   │   └── types/       # TypeScript interfaces
│   │   └── package.json
│   ├── mobile/              # React Native/Expo driver app
│   │   ├── src/
│   │   │   ├── screens/
│   │   │   ├── components/
│   │   │   ├── navigation/
│   │   │   └── services/
│   │   └── app.json
│   └── api/                 # Node.js/Express backend
│       ├── src/
│       │   ├── routes/      # API endpoint groupings
│       │   ├── controllers/ # Request handlers
│       │   ├── models/      # Database models (Prisma)
│       │   ├── middleware/  # Auth, logging, validation
│       │   ├── services/    # Business logic
│       │   ├── utils/       # Helpers (JWT, storage, etc.)
│       │   └── config/      # Environment, database setup
│       └── package.json
├── packages/
│   ├── shared/              # Shared TypeScript types
│   └── design-system/       # Tailwind config, shared components
├── docs/
│   ├── architecture.md      # System design documents
│   ├── api-schema.md        # API specifications
│   └── database.md          # Schema and relations
├── implement.md             # Phased implementation plan
└── package.json             # Monorepo root
```

## Development Commands

### Initial Setup

```bash
# Install dependencies across all apps
npm install

# Set up environment variables
cp apps/api/.env.example apps/api/.env.local
cp apps/web/.env.example apps/web/.env.local
cp apps/mobile/.env.example apps/mobile/.env.local

# Initialize database (if not using cloud)
npm --prefix apps/api run db:migrate
```

### Development

```bash
# Start all apps (web, api, mobile in parallel)
npm run dev

# Start specific app
npm --prefix apps/api run dev
npm --prefix apps/web run dev
npm --prefix apps/mobile run start

# Backend API only (port 5000)
npm --prefix apps/api run dev

# Frontend dashboard only (port 3000)
npm --prefix apps/web run dev

# Mobile Expo (port 8081)
npm --prefix apps/mobile run start
```

### Code Quality

```bash
# TypeScript type checking
npm run type-check

# Linting (ESLint)
npm run lint

# Format code (Prettier)
npm run format

# Run tests
npm run test
npm run test:watch

# Backend tests only
npm --prefix apps/api run test

# Frontend tests only
npm --prefix apps/web run test
```

### Database

```bash
# Create/apply migrations (Prisma)
npm --prefix apps/api run db:migrate

# Reset database (dev only)
npm --prefix apps/api run db:reset

# Open database studio
npm --prefix apps/api run db:studio
```

### Build & Deploy

```bash
# Build all apps
npm run build

# Build specific app
npm --prefix apps/api run build
npm --prefix apps/web run build
npm --prefix apps/mobile run build

# Start production server
npm --prefix apps/api run start
npm --prefix apps/web run start
```

## Tech Stack

| Layer | Technology | Notes |
|-------|-----------|-------|
| **Frontend** | Next.js 13+, React 18, TypeScript, Tailwind CSS, ShadCN UI | Server components for optimization; card-based UI for vehicle/driver selection |
| **Mobile** | React Native, Expo | Driver app for trip management, inspections, photo uploads |
| **Backend** | Node.js 18+, Express.js, TypeScript | RESTful API; middleware for auth, validation, error handling |
| **Database** | PostgreSQL 14+ | Prisma ORM for type-safe database access |
| **Authentication** | JWT (access/refresh tokens), OAuth (Google/Microsoft) | Role-based access control (RBAC) via middleware |
| **Cache** | Redis | Session management, rate limiting, real-time data |
| **Storage** | AWS S3 | Vehicle/driver documents, profile photos, inspection images |
| **Maps & GPS** | Google Maps API | Live tracking, geofencing, route history |
| **Notifications** | Firebase Cloud Messaging | Push notifications for bookings, alerts |
| **Payments** | Razorpay, Stripe | Subscription billing, booking payments |

## Architecture Principles

### Multi-Tenancy
- Database row-level isolation by `company_id`
- API routes include company context from JWT
- Dashboard views filtered by user's assigned company
- Each company has isolated fleet, drivers, and financials

### Role-Based Access Control (RBAC)
Five roles with escalating permissions:
1. **Driver**: View assigned trips, update status, upload photos
2. **Dispatcher**: Assign vehicles/drivers, manage schedules
3. **Branch Manager**: Manage local branch fleet, drivers, bookings
4. **Company Owner**: Full company management + reporting
5. **Super Admin**: Platform-wide approvals, subscription management, analytics

Authorization enforced at middleware layer; UI conditionally renders based on role.

### Visual-First Design
- Avoid dropdown menus; use card-based UI
- Vehicle selection: photo, number, availability, revenue cards
- Driver selection: photo, name, rating, status cards
- Booking workflow uses visual steps with progress indicator

### Real-Time Features
- Redis pub/sub for live vehicle tracking updates
- WebSocket namespace for active trip updates
- GPS coordinates streamed every 30-60 seconds during active trips

## Development Workflow

### Feature Implementation
1. **Database**: Add Prisma schema in `apps/api/prisma/schema.prisma`
2. **Backend**: Implement endpoint in `apps/api/src/routes/`
3. **Frontend**: Create pages/components in `apps/web/src/`
4. **Testing**: Add tests alongside implementation
5. **Types**: Keep shared types in `packages/shared/types/`

### Phased Rollout (see implement.md)
- **Phase 1 (MVP)**: Auth, Company profiles, Fleet basics, Booking creation, Simple reporting
- **Phase 2**: Multi-branch, Full CRM, Advanced financials, Document generation
- **Phase 3**: GPS/Live tracking, AI features, Mobile optimization, White-label

### Git Workflow
- Feature branches: `feature/module-name` (e.g., `feature/fleet-management`)
- Bug fixes: `fix/issue-description`
- Merge to `main` after code review
- Deploy from `main` to staging, then production

## Critical Files & Modules

### Backend Core
- `apps/api/src/middleware/auth.ts` — JWT validation, RBAC enforcement
- `apps/api/src/services/` — Business logic (booking engine, payment processing, analytics)
- `apps/api/prisma/schema.prisma` — Single source of truth for database structure

### Frontend Core
- `apps/web/src/app/` — Page structure (dashboard, fleet, bookings, reports)
- `apps/web/src/components/` — Reusable UI (vehicle cards, driver cards, booking forms)
- `apps/web/src/services/` — API client with interceptors for auth and error handling

### Shared
- `packages/shared/types/` — TypeScript types for API responses, database entities
- `packages/design-system/` — Tailwind config, color palette, component library

## Authentication & Security

- **JWT**: Short-lived access tokens (15 min) + refresh tokens (7 days)
- **Refresh flow**: API returns both on login; frontend auto-refreshes using interceptor
- **RBAC**: Each route checks `req.user.role` against required permissions
- **Sensitive data**: Documents, payment info encrypted at rest (AWS KMS or encryption middleware)
- **Rate limiting**: Redis-backed rate limiter on auth endpoints (5 attempts/min)

## Database Design Highlights

Key relationships:
- `companies` → `branches` (1:N)
- `companies` → `users` (1:N, with role assignment)
- `companies` → `vehicles` (1:N)
- `companies` → `drivers` (1:N)
- `drivers` → `driver_documents` (1:N)
- `vehicles` → `vehicle_documents` (1:N)
- `bookings` → `booking_items` (1:N, supports multi-vehicle bookings)
- `bookings` → `payments` (1:N, split/installment support)

Use Prisma relations for eager loading to avoid N+1 queries. Index frequently-filtered columns (`company_id`, `status`, `created_at`).

## Deployment

### Backend (Node.js)
- Environment: `process.env.DATABASE_URL`, `process.env.JWT_SECRET`, `process.env.AWS_*`
- Port: `process.env.PORT` (default 5000)
- Database: Apply migrations on startup or pre-deployment

### Frontend (Next.js)
- Build: `next build` → Static + server components
- Env vars: `NEXT_PUBLIC_API_URL` for backend, `NEXT_PUBLIC_MAPS_KEY` for Google Maps
- Deploy to Vercel or similar (native Next.js support)

### Mobile (Expo)
- Build: `eas build --platform ios --platform android`
- Environment: Store in `app.json` and `.env.local` (not in code)

## Performance Considerations

- **Frontend**: Use Next.js Image optimization, code splitting per route, lazy load heavy components
- **Backend**: Cache frequently-accessed data (subscription tiers, vehicle availability) in Redis
- **Database**: Index on `company_id`, `status`, `booking_id`; paginate large result sets
- **Real-time**: Use Redis pub/sub to avoid polling; batch updates if > 10 per second

## Testing Strategy

- **Unit tests**: Services, utilities, hooks (Jest)
- **Integration tests**: API endpoints with test database (Supertest + Jest)
- **E2E tests**: Critical flows (booking, payment, reporting) via Playwright
- **Fixtures**: Seed database with mock companies, vehicles, drivers for testing

## Environment Variables

### Backend (.env.local)
```
DATABASE_URL=postgresql://...
JWT_SECRET=your-secret-key
JWT_REFRESH_SECRET=refresh-secret
REDIS_URL=redis://localhost:6379
AWS_S3_BUCKET=carbata-storage
AWS_REGION=us-east-1
GOOGLE_MAPS_API_KEY=...
RAZORPAY_KEY=...
FIREBASE_PROJECT_ID=...
```

### Frontend (.env.local)
```
NEXT_PUBLIC_API_URL=http://localhost:5000
NEXT_PUBLIC_MAPS_KEY=...
```

### Mobile (.env.local)
```
EXPO_PUBLIC_API_URL=http://api.carbata.local
EXPO_PUBLIC_MAPS_KEY=...
```

## Debugging

### API Issues
1. Check `apps/api/logs/` for server errors
2. Verify JWT token validity: decode in `jwt.io`
3. Database: Use `npm --prefix apps/api run db:studio` to inspect data
4. Network: Use Insomnia/Postman collection at `docs/api.postman.json`

### Frontend Issues
1. Check browser console & Network tab
2. Verify `NEXT_PUBLIC_API_URL` matches backend URL
3. Use React DevTools to inspect component state

### Mobile Issues
1. Check Expo logs: `expo logs`
2. Use device/emulator DevTools menu (shake device or Ctrl+M)

## Key Dependencies

- **Prisma**: Database ORM — update schema, run `prisma migrate dev`
- **TypeScript**: Update config in `tsconfig.json` if adding path aliases
- **Tailwind CSS**: Customize theme in `tailwind.config.js` (colors, spacing, fonts)
- **ShadCN UI**: Copy components from template, customize as needed

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| Database connection fails | Check `DATABASE_URL` format; ensure PostgreSQL is running |
| JWT token expired | Auto-refresh handled by frontend interceptor; check refresh token TTL |
| API CORS errors | Verify `NEXT_PUBLIC_API_URL` on frontend; check backend CORS config |
| Hot reload not working | Ensure file watcher limit is high: `ulimit -n 65536` (macOS/Linux) |
| Build fails with types | Run `npm run type-check` to find issues; use `// @ts-ignore` only as last resort |

## Resources

- **Implementation Plan**: `implement.md` — Phase breakdown, user roles, feature checklist
- **API Documentation**: Generate via Swagger (see `apps/api/src/swagger.ts`)
- **Design System**: Run Storybook: `npm --prefix packages/design-system run storybook`
- **Database Diagram**: ER diagram in `docs/database.md` or Prisma Studio
