# Message in a Jar backup server

Stores encrypted backups. Everything is encrypted on the phone first; the server never sees notes, the recovery code, the password, or any key that decrypts a backup. Self-hosted on <server-host>: treat it as a convenience copy, not the only copy.

## Run tests

```bash
python3 -m venv .venv && .venv/bin/pip install -r requirements-dev.txt
.venv/bin/python -m pytest -q tests
```

## Deploy (<server-host>)

```bash
docker compose up -d --build
curl http://<server-tailscale-ip>:8097/health
```

Public route (owner only): Cloudflare tunnel on <tunnel-host>, `giara.etimio.com` → `http://<server-tailscale-ip>:8097`.

Nightly copy: `snapshot.py` writes a consistent copy of `data/miaj.db`; copy that off the box (<tunnel-host>).

## Privacy policy

`policy.html` is served at `/docs/policy` and `delete.html` (account deletion requests) at `/docs/delete`. A stopgap until it moves to static hosting.

## Inactive accounts

Accounts with no authenticated request for five years are deleted with their backups (checked daily via `/health`). Shared-jar data, once it exists, is excluded. So are thrown bottles that at least one person has received: they stay even if the sender's account is purged.

## API

All binary values are base64url without padding. `{id}` is 16 chars of `a-z2-7`, derived on the phone.

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | /v1/accounts | – | `{id, auth}`; 10 per IP per day |
| DELETE | /v1/accounts/{id} | Bearer | deletes the account and its backup |
| POST | /v1/accounts/{id}/ping | Bearer | `{"status": "received"}` |
| PUT | /v1/accounts/{id}/backup | Bearer | body = encrypted blob ≤ 8 MB; `If-Match: "<version>"`, 409 if another phone wrote first |
| GET | /v1/accounts/{id}/backup | Bearer | blob, `ETag: "<version>"` |
| PUT | /v1/accounts/{id}/password | Bearer | `{salt, iterations, auth, wrapped}` |
| DELETE | /v1/accounts/{id}/password | Bearer | |
| GET | /v1/accounts/{id}/password | – | `{salt, iterations}` |
| POST | /v1/accounts/{id}/password/login | – | `{auth}` → `{wrapped}`; 10 per account per hour |
