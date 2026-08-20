# Earthquake Monitoring App

Fetches, filters, stores, and visualizes recent earthquake data from the USGS API.

**Stack:** Java 17+ / Spring Boot · PostgreSQL (Docker) · React + TypeScript · Leaflet

## Setup

```bash
git clone <repository-url>
cd EarthquakeMonitoring
```

## Database

```bash
docker compose up -d
```
Runs PostgreSQL on `localhost:5433` (mapped from container's `5432`). Schema is auto-created by Hibernate on startup — no manual migration needed.

## Run the backend

```bash
cd EarthquakeMonitoringApp
./mvnw spring-boot:run
```
API available at `http://localhost:8080/api/earthquakes`.

## Run the frontend

```bash
cd EarthquakeMonitoringAppFrontend/earthquake-frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

## Tests

```bash
./mvnw test
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/earthquakes/refresh` | Fetch latest USGS data, replace stored records |
| GET | `/api/earthquakes` | Get currently stored earthquakes |
| GET | `/api/earthquakes/filter` | Get earthquakes with magnitude > 2.0 |
| GET | `/api/earthquakes/after?time={epochMillis}` | Get earthquakes after a given time |
| DELETE | `/api/earthquakes/{usgsId}` | Delete a specific record |

## Notes

- Magnitude and time filters operate on already-stored data, not during fetch.
- Delete-all-then-reinsert strategy on refresh.
