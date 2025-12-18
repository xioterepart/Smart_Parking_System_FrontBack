# SmartParkingFront (React + Vite)

React rewrite of the previous static UI for Smart Parking. It talks to the existing backend services:

- parking-service on `http://localhost:8081` (exposes `/api/...`)
- reservation-service on `http://localhost:8082` (exposes `/reservations`)

The Vite dev server proxies these paths so calls stay same-origin and avoid CORS.

## Getting started

```bash
npm install
npm run dev
```

Then open the printed dev URL (default `http://localhost:5173`). Make sure the backend services are running on their default ports. If you changed ports, update `vite.config.js` proxy targets.

## Build

```bash
npm run build
npm run preview   # optional local preview of the built assets
```

If you deploy the built assets behind a different domain/port than the APIs, adjust the proxy or set real base URLs in `src/api.js`.
