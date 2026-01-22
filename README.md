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
