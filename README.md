# yugo-token

QR codes, offline tickets and tap-device keys for Yugo.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white)
![Vault](https://img.shields.io/badge/HashiCorp_Vault-000000?logo=vault&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-green)

`yugo-token` issues and verifies the signed credentials used to pay a fare: short-lived rider QR codes, offline travel tickets backed by a wallet hold, and tokens signed with per-device keys. [yugo-wallet](https://github.com/yugo-org/yugo-wallet) requests tickets from it and [yugo-trip](https://github.com/yugo-org/yugo-trip) asks it to verify what a conductor scans.

[Yugo overview](https://github.com/yugo-org) · [Architecture](https://github.com/yugo-org#architecture) · [Run the platform](https://github.com/yugo-org/yugo-infra)

## Architecture

```mermaid
flowchart LR
    P[Passenger app] -->|QR code| K[yugo-token]
    W[yugo-wallet] -->|issue hold ticket| K
    T[yugo-trip] -->|verify QR, ticket, device| K
    K --> DB[(PostgreSQL)]
    K -->|nonces, revocation| R[(Redis)]
    K -->|private keys| V[(Vault)]
```

## Features

- ECDSA P-256 signed rider QR codes, valid for 5 minutes
- Signed hold tickets that can be checked against the public key without a backend call
- Tap device registration with a per-device key pair; private keys are stored in Vault
- Device provisioning tokens and MIFARE card provisioning
- Token revocation and audit logs

## Tech stack

Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, PostgreSQL, Redis, Spring Cloud Vault, Bouncy Castle, JJWT, Eureka, springdoc-openapi.

## Getting started

### Prerequisites

- JDK 21 and Maven (for `yugo-commons`)
- PostgreSQL with PostGIS (create the `yugo_token` schema; Hibernate creates the tables), and Redis
- HashiCorp Vault for device keys
- An EC P-256 key pair for QR signing, in Vault or as PEM files

### Configuration

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://.../yugodb?currentSchema=yugo_token,public` (see config) | JDBC URL |
| `DB_USERNAME` | required | Database user |
| `DB_PASSWORD` | required | Database password |
| `JWT_SECRET` | required | Base64 secret used to verify user JWTs |
| `INTERNAL_SECRET` | required | Shared secret for service-to-service calls |
| `REDIS_HOST / REDIS_PORT` | `yugo-redis` / `6379` | Redis |
| `VAULT_ENABLED` | `false` | Turn on Vault |
| `SPRING_CLOUD_VAULT_URI` | Spring Cloud Vault default | Vault address |
| `SPRING_CLOUD_VAULT_TOKEN` | none | Vault token |
| `QR_KEYS_PRIVATE / QR_KEYS_PUBLIC` | `classpath:keys/qr/*.pem` | PEM fallback locations |
| `EUREKA_HOST` | `yugo-eureka` | Eureka host |
| `EUREKA_USER / EUREKA_PASSWORD` | set your own | Eureka credentials |

### Keys

Generate a QR signing pair for local use. `src/main/resources/keys` is gitignored; never commit key files.

```bash
mkdir -p src/main/resources/keys/qr
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out src/main/resources/keys/qr/qr-private.pem
openssl pkey -in src/main/resources/keys/qr/qr-private.pem -pubout -out src/main/resources/keys/qr/qr-public.pem
```

With Vault enabled, the service uses a KV v2 engine mounted at `yugo`. It reads `qr/privateKey` and `qr/publicKey` (field `key`) first and falls back to the PEM files. Device private keys are written to `device/privateKey/<deviceId>`.

```bash
vault secrets enable -path=yugo kv-v2
vault kv put yugo/qr/privateKey key=@src/main/resources/keys/qr/qr-private.pem
vault kv put yugo/qr/publicKey key=@src/main/resources/keys/qr/qr-public.pem
```

`vault-config.hcl` is a development server config (file storage, TLS disabled).

### Run

```bash
git clone https://github.com/yugo-org/yugo-commons
git clone https://github.com/yugo-org/yugo-token
(cd yugo-commons && mvn install -DskipTests)
cd yugo-token
./mvnw spring-boot:run
```

The service listens on port `8084`; Swagger UI is at `/docs`.

The Dockerfile expects the parent directory as build context, with `yugo-commons` and `yugo-token` side by side:

```bash
docker build -f yugo-token/Dockerfile -t yugo-token .
```

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/token/qr/generate`, `/api/token/qr/validate` | Rider QR codes |
| POST | `/api/token/hold/generate`, `/api/token/hold/verify` | Offline tickets (`generate` needs `X-Internal-Secret`) |
| POST | `/api/token/generate`, `/api/token/validate`, `/api/token/revoke` | Device-signed tokens |
| POST | `/api/devices/register` | Register a tap device |
| GET/DELETE | `/api/devices/...` | Look up, health-check and remove devices |
| GET/POST/PATCH | `/api/devices/admin/provision-tokens` | Provisioning tokens |
| GET/POST/DELETE | `/api/v1/token/provision/mifare` | MIFARE cards (admin) |

## Project layout

```
src/main/java/com/yugo/token/
  controller/  service/  security/
  model/  repository/  dto/
  config/  util/
src/main/resources/
  application.properties
  db/migration/
```

## Part of Yugo

Yugo is a smart public transit platform for Kathmandu: NFC/QR fare payment and live bus tracking. See all repositories at [github.com/yugo-org](https://github.com/yugo-org).

## License

[MIT](LICENSE)
