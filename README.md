# yugo-token service

A robust, secure, and scalable token generation and validation microservice designed for the Yugo transit platform.  
Built with Spring Boot, PostgreSQL (with PostGIS), Redis, and ECDSA cryptography to handle QR and device-based token flows.

---

## 🚀 Features

- Generate and validate **QR tokens** and **trip tokens** using **ECDSA (P-256)** signature.
- Support for **NFC and QR code** user authentication flows.
- Audit logging with PostgreSQL for traceability and security.
- Redis integration for caching and replay prevention (nonce checks).
- RESTful APIs for token lifecycle and device management.
- Secure PEM key management for cryptographic operations.
- Dockerized for easy local development and production deployment.
- Environment variable support for flexible configuration.
- Comprehensive integration with other Yugo microservices (Auth, Trip).

---

## 🧰 Tech Stack

- **Java 21+** & **Spring Boot 3.x**
- **PostgreSQL 15+** with **PostGIS extension** for geospatial features
- **Redis** for caching and replay protection
- **Maven** for build and dependency management
- **Docker & Docker Compose** for containerization
- **ECDSA (P-256 curve)** for token signing and verification
- **Flyway** for database migrations

---

## 📦 Quick Start

### Prerequisites

- Java 21 or higher
- Maven 3.8+
- Docker & Docker Compose (optional but recommended)
- PostgreSQL with PostGIS extension
- Redis
- Swagger UI for API documentation

---

### Clone the Repository

```bash
git clone https://github.com/yugo-org/yugo-token.git
cd yugo-token
````

---

### Configuration

#### Application Properties

Configure your database, Redis, and security settings in:

```
src/main/resources/application.properties
```

Or override via environment variables or a `.env` file (recommended for secrets).

#### Cryptographic Keys

* Place ECDSA private/public PEM keys for QR token signing under:

```
src/main/resources/keys/qr/qr-private.pem
src/main/resources/keys/qr/qr-public.pem
```

* For production, mount keys securely via Docker volumes or environment secrets — **do not commit private keys to Git**.

---

### Running Locally

#### Option 1: Using Docker Compose (Recommended)

```bash
docker-compose up --build
```

This will start:

* The Yugo Token Service on `http://localhost:8082`
* PostgreSQL (with PostGIS)
* Redis

You can modify `docker-compose.yml` to adjust ports or add environment variables.

#### Option 2: Running Without Docker

1. Start PostgreSQL (ensure PostGIS is installed) and Redis locally.
2. Update `application.properties` with your DB and Redis credentials.
3. Run:

```bash
./mvnw clean spring-boot:run
```

---

## 🔧 API Endpoints

Refer to the controller classes under:

```
src/main/java/com/yugo/token/controller/
```

**Key endpoints:**

| Endpoint                   | Method | Description                               |
| -------------------------- | ------ | ----------------------------------------- |
| `/api/token/qr`            | GET    | Generate QR token (user-authenticated)    |
| `/api/token/qr/validate`   | POST   | Validate scanned QR token and start trip  |
| `/api/token/trip/validate` | POST   | Validate trip token (tap-out or ongoing)  |
| `/api/device/register`     | POST   | Register or update tapping device details |
| `/api/admin/audit-logs`    | GET    | Fetch audit logs (admin only)             |

For more :

### 📖 API Documentation (Swagger UI)
    
    Interactive API docs are available via Swagger UI after starting the service:
    
    - **Local:** [http://localhost:8082/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
      - **Docker Compose default:** [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html)
    
    Explore and test all endpoints directly from the browser.

---

## 🗄️ Database & Migrations

* PostgreSQL schema and migrations managed with Flyway.
* Migrations located at:

```
src/main/resources/db/migration/
```

* Ensure PostGIS extension is enabled in your database:

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

* Audit logs are stored partitioned by date for performance.

---

## 🧪 Testing

* Unit and integration tests are in `src/test/java`.
* To run tests locally:

```bash
./mvnw clean verify
```

* Tests are skipped in CI by default; configure as needed.

---

## 📦 Building and Packaging

Build the executable JAR:

```bash
./mvnw clean package
```

Run the JAR directly:

```bash
java -jar target/yugo-token-service.jar
```

---

## 🐳 Docker Image and Deployment

### Docker Hub Image

We provide an official Docker image hosted on Docker Hub:

```
docker pull subashdhami/yugo-token:latest
```

Run with environment variables:

```bash
docker run -d --name yugo-token \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/yugotoken \
  -e SPRING_DATASOURCE_USERNAME=youruser \
  -e SPRING_DATASOURCE_PASSWORD=yourpass \
  -e REDIS_HOST=redis-host \
  -v /path/to/keys/qr:/app/keys/qr:ro \
  your-dockerhub-org/yugo-token:latest
```

Make sure to mount your **PEM keys** securely via Docker volumes.

---

## 🔐 Security Considerations

* **Private keys must never be committed to source control.**
* Use environment variables or secure vaults (HashiCorp Vault, AWS Secrets Manager) for sensitive config.
* Enable HTTPS in front of this service for all communication.
* Use mutual TLS or API gateway authentication for internal service calls.
* Redis is used to prevent OTP/token replay attacks with bloom filters.
* Audit logs provide full traceability of token usage.

---

## 🔄 Integration with Other Yugo Services

* `yugo-auth` for user authentication and authorization.
* `yugo-trip` for managing trip lifecycle and fare calculation.
* This service acts as a **token authority** — all tokens issued here must be validated downstream.

---

## 📚 Documentation & Resources

* [Spring Boot Reference Guide](https://docs.spring.io/spring-boot/docs/current/reference/html/)
* [PostgreSQL Documentation](https://www.postgresql.org/docs/)
* [Redis Documentation](https://redis.io/documentation)
* [ECDSA Cryptography](https://en.wikipedia.org/wiki/Elliptic_Curve_Digital_Signature_Algorithm)
* [Flyway Migrations](https://flywaydb.org/documentation/)
* [Docker Documentation](https://docs.docker.com/)
* [OpenAPI/Swagger Documentation](https://swagger.io/docs/specification/about/)

---

## 🤝 Contributing

We welcome contributions! Please:

* Fork the repository
* Create feature branches
* Submit pull requests with descriptive titles and comments
* Follow coding conventions and write tests for new features

---

## 📞 Support

For any issues, open a GitHub issue or contact me at:
[subashdhamee@gmail.com](mailto:subashdhamee@gmail.com)

---

## 📝 License

[MIT License](LICENSE)



