# Hiberus Banking API

A RESTful banking API for payment initiation, following BIAN (Banking Industry Architecture Network) terminology and structure.

### Design Expectations

The API design follows BIAN terminology and structure, using the Payment Initiation
service domain and the PaymentOrder behavior qualifier, which is reflected in resource
naming, endpoints, and lifecycle states. A clean domain model is used, where core
entities and invariants are independent from transport concerns, and REST
request/response models are explicitly mapped to the domain. A strict contract-first
approach is applied: the OpenAPI specification is the authoritative contract, Java
interfaces are generated from it, and REST controllers implement those generated
interfaces to prevent contract drift.

## Requirements

*   **Java 21** or higher
*   **Maven 3.9+**
*   **Docker** & **Docker Compose**

## Running the Application

### Using Docker (Recommended)

To run the application and the PostgreSQL database together:

1.  Open a terminal in the project root.
2.  Run the following command:
    ```bash
    docker-compose up --build
    ```
3.  The application will be available at [http://localhost:8080](http://localhost:8080).
4.  The PostgreSQL database will be running on port `5432`.

To stop the services:
```bash
docker-compose down
```

To stop and remove volumes (clean database):
```bash
docker-compose down -v
```

### Local Development

If you want to run the application locally without Docker containers for the app itself:

1.  Ensure you have a PostgreSQL database running locally (or update `application.yaml` to point to one).
2.  Create the database once (Flyway will create tables on startup):
    ```bash
    psql -U postgres -c "CREATE DATABASE hiberus_banking_db;"
    ```
3.  Build the project:
    ```bash
    mvn clean install
    ```
4.  Run the application:
    ```bash
    mvn spring-boot:run
    ```

## Building the Project

### Compile and Package
```bash
mvn clean package
```

### Skip Tests During Build
```bash
mvn clean package -DskipTests
```

### Run Tests Only
```bash
mvn test
```

## API Documentation

Once the application is running, the OpenAPI documentation is available at:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI Spec (JSON):** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Actuator & Operational Endpoints

This service exposes a minimal set of **Spring Boot Actuator** endpoints to support basic operational monitoring and health checks.

### Base Actuator Endpoint
- **URL:** `GET /actuator`
- **Purpose:** Entry point that lists all enabled Actuator endpoints using HAL links.

Example response:
```json
{
  "_links": {
    "self": {
      "href": "http://localhost:8080/actuator"
    },
    "health": {
      "href": "http://localhost:8080/actuator/health"
    },
    "health-path": {
      "href": "http://localhost:8080/actuator/health/{*path}",
      "templated": true
    }
  }
}
```

### Health Check
- **URL:** `GET /actuator/health`
- **Purpose:** Returns the health status of the application and its dependencies.

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | JDBC URL for PostgreSQL | `jdbc:postgresql://localhost:5432/hiberus_banking_db` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `postgres` |

## Project Structure

```
hiberus-banking/
├── src/
│   ├── main/
│   │   ├── java/          # Application source code
│   │   └── resources/     # Configuration files & OpenAPI specs
│   └── test/              # Unit and integration tests
├── docker-compose.yml     # Docker services definition
├── Dockerfile             # Application container image
└── pom.xml                # Maven build configuration
```

## Troubleshooting

### Port Already in Use
If port 8080 is already in use, you can change it by setting:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Database Connection Issues
Ensure PostgreSQL is running and accessible. Check connection settings in `src/main/resources/application.yaml`.

### Docker Build Failures
Clear Docker cache and rebuild:
```bash
docker-compose build --no-cache
```