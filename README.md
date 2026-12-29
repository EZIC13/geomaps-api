# geomaps-api
The backend for geomaps.dev: a read-only REST API that finds the country containing a given latitude and longitude

## Endpoints
| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/countries` | All countries, sorted by name |
| `GET` | `/countries/at?latitude={lat}&longitude={lon}` | The country containing that point |

`/countries/at` returns `404` when the point isn't inside any country (e.g. the ocean), and `400` if `latitude` isn't between -90 and 90 or `longitude` isn't between -180 and 180.

Example response:

```json
{
  "countryName": "France",
  "iso2": "FR",
  "flagUrl": "https://…",
  "updatedAt": "2026-12-01T00:00:00Z"
}
```

## Tech stack
- `Java 25` + `Javalin`
- `PostgreSQL` + `PostGIS`
- `Docker` for containerized deployment
- `HikariCP` and `JDBI` for database connections and querying

## Getting started

### Requirements
- Java 25
- A `PostgreSQL` database with `PostGIS`

### Setup
Create a `.env` file in the project root that points at the database:

```bash
DB_URL=jdbc:postgresql://<host>:<port>/<database>?sslmode=require
DB_USERNAME=
DB_PASSWORD=
```

### Run
```bash
set -a; . ./.env; set +a; ./mvnw compile exec:java
```

The API starts at `http://localhost:8080`

## Deployment
The `geomaps-api` Docker image is stored in Amazon ECR and runs on AWS Lambda using the AWS Lambda Web Adapter, so it scales to zero when idle

## Background
geomaps is a ground-up rebuild of my college capstone, originally a Swift mobile app ([original frontend](https://github.com/EZIC13/capstone-geography), [original backend](https://github.com/EZIC13/capstone-api))
