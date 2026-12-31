# Ordering Microservice

A Java Spring Boot microservice for persisting approved telecommunications orders, customer details and associated products in MariaDB. It exposes a REST endpoint for order creation and uses Liquibase to manage the database schema.

## Features

- Create orders containing customer and installation details and multiple products.
- Persist customers, orders and products using Spring Data JPA.
- Store all products with the `Approved` status.
- Validate incoming order requests using Jakarta Bean Validation.
- Explore the API using Springdoc OpenAPI and Swagger UI.
- Manage database migrations with Liquibase.
- Test the controller and persistence workflow with JUnit and Testcontainers.

## Technology stack

| Technology | Version / purpose |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.1.0 (as declared in `pom.xml`) |
| Maven | Build and dependency management |
| Spring MVC | REST API |
| Spring Data JPA / Hibernate | Persistence |
| MariaDB | Relational database |
| Liquibase | Schema migrations |
| Springdoc OpenAPI | 2.8.14 |
| Lombok | Boilerplate reduction |
| JUnit 5, Spring MVC Test, Testcontainers | Testing |

## Architecture

```mermaid
flowchart LR
    A[Calling application] -->|POST /api/ordering/create| B[OrderingController]
    B --> C[OrderingService]
    C --> D[ClientRepository]
    C --> E[OrderRepository]
    D --> F[(MariaDB)]
    E --> F
    G[Liquibase] --> F
```

### Order creation workflow

1. The caller submits an order with customer information, identifiers, creation timestamp and products.
2. The controller validates the top-level request and delegates to `OrderingService`.
3. The service maps and saves the customer using the supplied client UUID.
4. The service creates an order using the supplied order UUID and timestamp.
5. Each product is associated with the order and assigned `Approved`, regardless of its incoming status.
6. The order and its products are persisted through the order repository and JPA cascading.
7. The original request DTO is returned with HTTP 200 OK. The response is not reconstructed from the persisted entities.

## Getting started

### Prerequisites

- JDK 21
- Maven 3.9+ recommended
- MariaDB server
- Docker (for the optional local database container and integration tests)

### 1. Start MariaDB

Use an existing MariaDB instance or start a local development container:

```bash
export SPRING_DATASOURCE_PASSWORD='replace-with-local-password'
docker run -d --name ordering-db \
  -p 127.0.0.1:3306:3306 \
  -e MARIADB_ROOT_PASSWORD="$SPRING_DATASOURCE_PASSWORD" \
  -e MARIADB_DATABASE=ordering \
  -v ordering-db-data:/var/lib/mysql \
  mariadb:11.4
```

Wait until the database is ready before starting the application. This is a suggested development command, not a Docker Compose file supplied by the project.

### 2. Configure the application

The default configuration is in `src/main/resources/application.properties`.

| Property | Default / purpose |
| --- | --- |
| `spring.application.name` | `ordering` |
| `server.port` | `8087` |
| `spring.profiles.active` | `dev` |
| `spring.liquibase.contexts` | `dev` |
| `spring.datasource.url` | `jdbc:mariadb://localhost:3306/ordering?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Europe/Malta` |
| `spring.datasource.username` | Database user; current migrations require `root` |
| `spring.datasource.password` | Supply securely via environment variable |
| `spring.jpa.hibernate.ddl-auto` | `none` |
| `springdoc.api-docs.enabled` | `true` |
| `springdoc.swagger-ui.enabled` | `true` |
| `logging.file.name` | `logs/ordering.log` |
| `logging.level.root` | `INFO` |

Override credentials without committing them:

```bash
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD='replace-with-local-password'
export SPRING_LIQUIBASE_CHANGE_LOG=classpath:db/changelog/db.changelog-master.yaml
```

The explicit changelog setting points to the YAML master file included in the project. The migrations contain MariaDB and `root` user preconditions; review these before using a least-privilege database account in production.

### 3. Build and run

From the directory containing `pom.xml`:

```bash
mvn clean package
mvn spring-boot:run
```

Alternatively, run the packaged application:

```bash
java -jar target/ordering-0.0.1-SNAPSHOT.jar
```

Base URL: `http://localhost:8087`

## REST API

| Method | Endpoint | Description | Success |
| --- | --- | --- | --- |
| POST | `/api/ordering/create` | Persist an order, client and products | 200 OK |

### Create an order

```bash
curl -X POST http://localhost:8087/api/ordering/create \
  -H 'Content-Type: application/json' \
  -d '{
    "orderId": "550e8400-e29b-41d4-a716-446655440000",
    "client": {
      "clientId": "550e8400-e29b-41d4-a716-446655440001",
      "firstName": "John",
      "lastName": "Smith",
      "phoneNumber": "+35699000000",
      "email": "john@example.com",
      "installationAddress": "Example Street, Malta",
      "installationDate": "2027-01-15T10:00:00"
    },
    "products": [
      {
        "productName": "Internet",
        "packageName": "Internet_1Gbps",
        "status": "Approved"
      }
    ],
    "createdOn": "2026-12-31 10:00:00"
  }'
```

The example uses fictional customer data. A successful response echoes the submitted DTO. Although `orderId`, `clientId` and `createdOn` are marked read-only in the OpenAPI annotations, the implementation uses these incoming values directly and does not generate them. Supply them when calling this endpoint directly.

### Supported products and packages

Enum values are case-sensitive.

| Product | Package values |
| --- | --- |
| `Internet` | `Internet_250Mbps`, `Internet_1Gbps` |
| `TV` | `TV_90_Channels`, `TV_140_Channels` |
| `Telephony` | `Telephony_Free_On_net_Calls`, `Telephony_Unlimited_Calls` |
| `Mobile` | `Mobile_Prepaid`, `Mobile_Postpaid` |

The status enum defines `Pending` and `Approved`. The persistence workflow always sets `Approved`. The service does not explicitly validate product/package compatibility.

### Validation and error handling

- The order requires a client and a non-empty products list.
- Customer and product DTOs declare additional field constraints, including email format and required product/package names. However, the nested fields in `OrderDto` do not have `@Valid`, so recursive validation is not guaranteed by the current controller.
- Database constraints require customer contact details, installation details, identifiers and order creation time.
- `CustomExceptionHandler` returns HTTP 400 for `MethodArgumentNotValidException` with the first field error, for example:

```json
{"message":"Client is required"}
```

- `BusinessException` is mapped to HTTP 400 with a plain-text message. The current creation service does not explicitly throw this exception.

### API documentation

With the application running, the standard Springdoc URLs are:

- Swagger UI: <http://localhost:8087/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8087/v3/api-docs>

These URLs have not been verified against a running instance.

## Database model

```mermaid
erDiagram
    CLIENT ||--o{ ORDERS : places
    ORDERS ||--o{ PRODUCT : contains
    CLIENT {
        varchar id PK
        varchar first_name
        varchar last_name
        varchar phone_number
        varchar email
        varchar installation_address
        datetime installation_date
    }
    ORDERS {
        varchar id PK
        varchar client_id
        datetime created_on
    }
    PRODUCT {
        bigint id PK
        varchar order_id
        varchar product_name
        varchar package_name
        varchar status
    }
```

Client and order IDs are supplied UUIDs; product IDs are generated by the database. Relationships in the diagram represent JPA mappings; the supplied migrations do not explicitly declare foreign-key constraints.

### Liquibase migrations

| Changeset | Purpose |
| --- | --- |
| `1.0.0` | Create `orders` table |
| `1.0.1` | Create `client` table |
| `1.0.2` | Create `product` table |

The master changelog includes all three migrations. Hibernate schema generation is disabled.

## Testing

```bash
mvn test
```

| Test class | Scope |
| --- | --- |
| `OrderingControllerTest` | Spring MVC order creation endpoint |
| `OrderingServiceTest` | Spring Boot persistence integration test with MariaDB 11.4 Testcontainers |
| `OrderingApplicationTests` | Application test class |

Docker must be running for Testcontainers. To run individual tests:

```bash
mvn -Dtest=OrderingControllerTest test
mvn -Dtest=OrderingServiceTest test
```

## Project structure

```text
ordering/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/ordering/
│   │   │   ├── OrderingApplication.java
│   │   │   ├── controller/       # REST endpoint and exception handling
│   │   │   ├── dto/              # Request models and enums
│   │   │   ├── entity/           # JPA entities
│   │   │   ├── repository/       # Persistence interfaces
│   │   │   └── service/          # Order creation logic
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/changelog/     # Liquibase migrations
│   └── test/                     # Controller and integration tests
└── README.md
```

## Security and production considerations

The supplied service does not implement JWT authentication, RabbitMQ messaging or email delivery. These are not prerequisites for running the current implementation.

Before deploying to production:

- Protect the API with authentication and authorization or a secured gateway.
- Remove hardcoded credentials and review the Liquibase root-user requirement.
- Enable TLS for database and HTTP connections as appropriate.
- Add nested DTO validation and product/package compatibility checks.
- Consider a service-level transaction so client and order writes are atomic.
- Define duplicate-order and retry behavior explicitly.
- Align the API schema with the required incoming identifiers and persisted status.
- Review database foreign keys and protect customer personal information.
- Verify Spring Boot and Springdoc version compatibility and run the complete test suite.
- Exclude generated build output, IDE metadata and logs from version control and shared archives.

## License

No license is specified here because none was identified in the supplied project root listing.

## Documentation status

This README was prepared from the supplied source code, Maven configuration, Liquibase migrations and test sources. Credentials were omitted. The setup commands, API examples and tests have not been executed as part of preparing this documentation.
