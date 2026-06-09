# yugo-token service

`yugo-token` issues and validates QR tokens and device-signed trip tokens for the Yugo platform.

## What This Service Depends On

At runtime, this service depends on:

- PostgreSQL
- Redis
- Eureka
- HashiCorp Vault

In the centralized stack, all of these are started from the root `docker-compose.yml`.

## Key Management Model

This service currently uses two different key systems.

### 1. QR token signing keys

Files:

- `src/main/resources/keys/qr/qr-private.pem`
- `src/main/resources/keys/qr/qr-public.pem`

Used by:

- `QrKeyConfig`
- `QrTokenService`

Purpose:

- sign QR tokens
- verify QR tokens

Current state:

- these are still file-based
- they are suitable for local development
- the private key should be moved to Vault for production hardening

### 2. Device private keys

Used by:

- `DeviceService`
- `KeyStoreService`
- `TokenGenerator`

Purpose:

- when a tap device is registered, the service generates a per-device ECDSA keypair
- the public key is stored in PostgreSQL
- the private key is stored in Vault under `secret/device/privateKey/<deviceId>`
- later, trip/device tokens are signed using that Vault-backed private key

This means Vault is not optional for full device-token functionality.

## Centralized Docker Compose Setup

This repository is no longer expected to run with its own standalone compose setup.

Use the root project compose file from the parent `yugo/` directory.

### Required root `.env` entries

At minimum, the root `.env` must provide:

```env
TOKEN_DB_USERNAME=yugo_token_user
TOKEN_DB_PASSWORD=yugo_token_password
JWT_SECRET=...
EUREKA_USER=eureka
EUREKA_PASSWORD=...
VAULT_ENABLED=true
VAULT_URI=http://yugo-vault:8202
VAULT_TOKEN=<vault-root-or-app-token>
```

The service also expects Redis and Postgres to be reachable through the centralized network.

## Local Or VPS Startup Flow

Run these commands from the root `yugo/` directory, not from inside `yugo-token/`.

### 1. Build the service image

```bash
docker compose build --no-cache yugo-token
```

### 2. Start infrastructure

```bash
docker compose up -d yugo-postgres yugo-redis yugo-eureka yugo-vault
```

### 3. Initialize Vault once per fresh `vault_data` volume

```bash
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; vault operator init'
```

Save the generated:

- unseal keys
- root token

### 4. Unseal Vault after each Vault restart

Use any 3 keys if Vault was initialized with 5 shares and threshold 3:

```bash
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; vault operator unseal <key1>'
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; vault operator unseal <key2>'
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; vault operator unseal <key3>'
```

### 5. Enable KV v2 once for a fresh Vault

```bash
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; export VAULT_TOKEN=<root-token>; vault secrets enable -path=secret kv-v2'
```

### 6. Put the real Vault token into the root `.env`

```env
VAULT_TOKEN=<root-token>
```

### 7. Recreate the token service

```bash
docker compose up -d --force-recreate yugo-token
```

## Verification

### Check Vault status

```bash
docker exec -it yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; vault status'
```

Expected:

- `Initialized: true`
- `Sealed: false`

### Check token service logs

```bash
docker logs -f yugo-token
```

You should not see:

- Vault bean creation failures
- Vault authentication failures
- database authentication failures

## Functional Flow To Test

### 1. Create a provision token

Endpoint:

- `POST /api/devices/admin/provision-tokens`

### 2. Register a device

Endpoint:

- `POST /api/devices/register`

This step should cause the device private key to be written into Vault.

### 3. Generate a token using that device

This should read the private key back from Vault and sign successfully.

If Vault is disabled or misconfigured, this is where runtime failures will appear.

## Operational Notes

- If you run `docker compose down -v`, Vault data is deleted and Vault must be initialized again.
- If Vault restarts without auto-unseal, you must unseal it again.
- The application itself does not require manual `vault login` as long as `VAULT_TOKEN` is set in the root `.env`.
- CLI admin commands inside the Vault container require either `vault login` or exporting `VAULT_TOKEN` in that shell.

## Security Rules

- Never commit real Vault unseal keys.
- Never commit a real Vault root token.
- Do not keep production values in `DONOTREADME.md` or any tracked file.
- Treat QR private keys and device private keys as sensitive material.

## Planned QR Key Migration To Vault

The next hardening step is to move QR key management into Vault so both token-signing systems use the same secret backend.

### Target model

Current:

- QR private key: file-based
- QR public key: file-based
- device private keys: Vault-backed

Target:

- QR private key: Vault-backed
- QR public key: Vault-backed or derived/exported from the stored keypair
- device private keys: Vault-backed

### Proposed Vault paths

Recommended secret paths:

- `secret/qr/privateKey`
- `secret/qr/publicKey`

Device keys remain at:

- `secret/device/privateKey/<deviceId>`

### Migration sequence

1. Keep the existing PEM files as fallback during the transition.
2. Add code to read QR keys from Vault first.
3. If Vault QR keys are missing, fall back to the existing PEM files temporarily.
4. Write the QR keypair into Vault.
5. Verify QR generation and validation with Vault-backed keys.
6. Remove file-based private key dependency after the Vault path is stable.

### Operational change after migration

After QR keys move to Vault:

- `yugo-token` will require Vault not only for device-token flows but also for QR-token flows
- restarting Vault without unsealing it will block both QR and device signing paths
- file-based QR private keys should no longer be shipped as the primary production mechanism

### Verification after migration

The expected verification steps after the QR migration are:

1. confirm Vault is initialized and unsealed
2. confirm QR key secrets exist under the expected paths
3. generate a QR token successfully
4. validate the generated QR token successfully
5. verify existing device-token flows still work

### VPS cutover commands for QR keys

If the QR PEM files are only available locally and are gitignored, seed Vault from a trusted machine before recreating `yugo-token` on the VPS.

From a machine that has the real PEM files:

```bash
PRIVATE_KEY=$(cat yugo-token/src/main/resources/keys/qr/qr-private.pem)
PUBLIC_KEY=$(cat yugo-token/src/main/resources/keys/qr/qr-public.pem)
```

On the VPS, write them into Vault:

```bash
docker exec -i yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; export VAULT_TOKEN=<root-token>; vault kv put secret/qr/privateKey key="$PRIVATE_KEY"'
docker exec -i yugo-vault sh -lc 'export VAULT_ADDR=http://127.0.0.1:8202; export VAULT_TOKEN=<root-token>; vault kv put secret/qr/publicKey key="$PUBLIC_KEY"'
```

Then recreate the token service:

```bash
docker compose up -d --force-recreate yugo-token
```

Check logs for:

- `Loaded QR private key from Vault`
- `Loaded QR public key from Vault`

## Current Limitation

QR PEM keys are still file-based today. Vault is already the source of truth for device private keys, but QR signing has not yet been moved over.
