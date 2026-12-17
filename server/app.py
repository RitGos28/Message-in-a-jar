"""Message in a Jar backup server.

Stores only what the app has already encrypted. The server never sees notes,
the recovery code, the password or any key that can decrypt a backup.

Per account it keeps:
- id: derived on the phone from the recovery code (not secret, used to look up)
- auth_hash: SHA-256 of an auth key also derived from the recovery code
- optional password fallback: salt + iterations (public), the SHA-256 of a key
  derived from the password, and the recovery code encrypted under another key
  derived from the password
- one encrypted backup blob with a version number
"""

import base64
import hashlib
import hmac
import os
import re
import sqlite3
import threading
import time
from collections import defaultdict, deque
from contextlib import contextmanager
from pathlib import Path

from fastapi import FastAPI, Header, HTTPException, Request, Response
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field

DB_PATH = os.environ.get("MIAJ_DB", "/data/miaj.db")
MAX_BACKUP_BYTES = int(os.environ.get("MIAJ_MAX_BACKUP_BYTES", 8 * 1024 * 1024))
ID_RE = re.compile(r"^[a-z2-7]{16}$")
# An account no phone has signed in to for this long is deleted, with its backup.
# Covers personal backups only: data for shared jars, once it exists, must not be purged by this.
INACTIVE_AFTER_S = 5 * 365 * 86400 + 86400  # five years, allowing for a leap day

app = FastAPI(title="Message in a Jar backup", docs_url=None, redoc_url=None, openapi_url=None)


# ---------- storage ----------

_local = threading.local()


def db() -> sqlite3.Connection:
    conn = getattr(_local, "conn", None)
    if conn is None or getattr(_local, "path", None) != DB_PATH:
        conn = sqlite3.connect(DB_PATH, isolation_level=None, check_same_thread=False)
        conn.execute("PRAGMA journal_mode=WAL")
        conn.execute("PRAGMA foreign_keys=ON")
        conn.execute("PRAGMA busy_timeout=5000")
        conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS accounts (
                id TEXT PRIMARY KEY,
                auth_hash BLOB NOT NULL,
                created_at INTEGER NOT NULL,
                pw_salt BLOB,
                pw_iterations INTEGER,
                pw_auth_hash BLOB,
                pw_wrapped BLOB
            );
            CREATE TABLE IF NOT EXISTS backups (
                id TEXT PRIMARY KEY REFERENCES accounts(id) ON DELETE CASCADE,
                version INTEGER NOT NULL,
                data BLOB NOT NULL,
                updated_at INTEGER NOT NULL
            );
            """
        )
        if "last_seen" not in [r[1] for r in conn.execute("PRAGMA table_info(accounts)")]:
            conn.execute("ALTER TABLE accounts ADD COLUMN last_seen INTEGER")
            conn.execute(
                "UPDATE accounts SET last_seen = MAX(created_at, "
                "COALESCE((SELECT updated_at FROM backups WHERE backups.id = accounts.id), 0))"
            )
        _local.conn, _local.path = conn, DB_PATH
    return conn


@contextmanager
def tx():
    conn = db()
    conn.execute("BEGIN IMMEDIATE")
    try:
        yield conn
        conn.execute("COMMIT")
    except BaseException:
        conn.execute("ROLLBACK")
        raise


def touch(account_id: str) -> None:
    db().execute("UPDATE accounts SET last_seen = ? WHERE id = ?", (int(time.time()), account_id))


def purge_inactive() -> int:
    with tx() as conn:
        cutoff = int(time.time()) - INACTIVE_AFTER_S
        return conn.execute("DELETE FROM accounts WHERE COALESCE(last_seen, created_at) < ?", (cutoff,)).rowcount


# ---------- helpers ----------

def b64d(value: str, field: str, min_len: int, max_len: int) -> bytes:
    try:
        raw = base64.urlsafe_b64decode(value + "=" * (-len(value) % 4))
    except Exception:
        raise HTTPException(400, f"bad {field}")
    if not (min_len <= len(raw) <= max_len):
        raise HTTPException(400, f"bad {field}")
    return raw


def b64e(raw: bytes) -> str:
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def sha256(raw: bytes) -> bytes:
    return hashlib.sha256(raw).digest()


def check_id(account_id: str) -> None:
    if not ID_RE.match(account_id):
        raise HTTPException(404, "no such account")


def client_ip(request: Request) -> str:
    # Behind the Cloudflare tunnel every request carries the caller's address here.
    return request.headers.get("cf-connecting-ip") or (request.client.host if request.client else "?")


class RateLimiter:
    """Sliding-window counter kept in memory. A restart resets it, which is fine."""

    def __init__(self) -> None:
        self.hits: dict[str, deque] = defaultdict(deque)
        self.lock = threading.Lock()

    def check(self, key: str, limit: int, window_s: int) -> None:
        now = time.monotonic()
        with self.lock:
            q = self.hits[key]
            while q and q[0] <= now - window_s:
                q.popleft()
            if len(q) >= limit:
                raise HTTPException(429, "slow down")
            q.append(now)

    def reset(self) -> None:
        with self.lock:
            self.hits.clear()


limiter = RateLimiter()


def require_auth(account_id: str, authorization: str | None) -> None:
    check_id(account_id)
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(401, "auth")
    key = b64d(authorization[7:], "auth", 32, 32)
    row = db().execute("SELECT auth_hash FROM accounts WHERE id = ?", (account_id,)).fetchone()
    # Same answer for "no account" and "wrong key".
    if row is None or not hmac.compare_digest(row[0], sha256(key)):
        raise HTTPException(401, "auth")
    touch(account_id)


# ---------- API ----------

class NewAccount(BaseModel):
    id: str
    auth: str = Field(description="base64url, 32 bytes")


class PasswordSetup(BaseModel):
    salt: str
    iterations: int
    auth: str
    wrapped: str


class PasswordLogin(BaseModel):
    auth: str


_next_purge = 0.0


@app.get("/health")
def health():
    # The container's healthcheck calls this every 30s, so it doubles as the daily timer.
    global _next_purge
    db().execute("SELECT 1")
    if time.monotonic() >= _next_purge:
        _next_purge = time.monotonic() + 86400
        purge_inactive()
    return {"ok": True}


@app.get("/docs/policy")
def privacy_policy():
    return FileResponse(Path(__file__).with_name("policy.html"), media_type="text/html")


@app.get("/docs/delete")
def delete_data_page():
    return FileResponse(Path(__file__).with_name("delete.html"), media_type="text/html")


@app.post("/v1/accounts", status_code=201)
def create_account(body: NewAccount, request: Request):
    limiter.check(f"create:{client_ip(request)}", limit=10, window_s=86400)
    check_id(body.id)
    key = b64d(body.auth, "auth", 32, 32)
    with tx() as conn:
        if conn.execute("SELECT 1 FROM accounts WHERE id = ?", (body.id,)).fetchone():
            raise HTTPException(409, "exists")
        conn.execute(
            "INSERT INTO accounts (id, auth_hash, created_at, last_seen) VALUES (?, ?, ?, ?)",
            (body.id, sha256(key), int(time.time()), int(time.time())),
        )
    return {"id": body.id}


@app.post("/v1/accounts/{account_id}/ping")
def ping(account_id: str, authorization: str | None = Header(None)):
    require_auth(account_id, authorization)
    limiter.check(f"ping:{account_id}", limit=30, window_s=600)
    return {"status": "received"}


@app.delete("/v1/accounts/{account_id}", status_code=204)
def delete_account(account_id: str, authorization: str | None = Header(None)):
    require_auth(account_id, authorization)
    with tx() as conn:
        conn.execute("DELETE FROM accounts WHERE id = ?", (account_id,))
    return Response(status_code=204)


@app.put("/v1/accounts/{account_id}/backup")
async def put_backup(
    account_id: str,
    request: Request,
    authorization: str | None = Header(None),
    if_match: str | None = Header(None),
):
    require_auth(account_id, authorization)
    data = await request.body()
    if not data:
        raise HTTPException(400, "empty")
    if len(data) > MAX_BACKUP_BYTES:
        raise HTTPException(413, "too big")
    with tx() as conn:
        row = conn.execute("SELECT version FROM backups WHERE id = ?", (account_id,)).fetchone()
        current = row[0] if row else 0
        # The phone sends the version it last saw; a mismatch means another phone
        # wrote in between, so this one must download, merge and try again.
        if if_match is not None and if_match.strip('"') != str(current):
            raise HTTPException(409, "changed", headers={"ETag": f'"{current}"'})
        new = current + 1
        conn.execute(
            "INSERT INTO backups (id, version, data, updated_at) VALUES (?, ?, ?, ?) "
            "ON CONFLICT(id) DO UPDATE SET version = excluded.version, data = excluded.data, "
            "updated_at = excluded.updated_at",
            (account_id, new, data, int(time.time())),
        )
    return Response(status_code=200, headers={"ETag": f'"{new}"'}, content=b"")


@app.get("/v1/accounts/{account_id}/backup")
def get_backup(account_id: str, authorization: str | None = Header(None)):
    require_auth(account_id, authorization)
    row = db().execute("SELECT version, data FROM backups WHERE id = ?", (account_id,)).fetchone()
    if row is None:
        raise HTTPException(404, "no backup")
    return Response(content=row[1], media_type="application/octet-stream", headers={"ETag": f'"{row[0]}"'})


@app.put("/v1/accounts/{account_id}/password", status_code=204)
def set_password(account_id: str, body: PasswordSetup, authorization: str | None = Header(None)):
    require_auth(account_id, authorization)
    if not (100_000 <= body.iterations <= 10_000_000):
        raise HTTPException(400, "bad iterations")
    salt = b64d(body.salt, "salt", 16, 64)
    auth = b64d(body.auth, "auth", 32, 32)
    wrapped = b64d(body.wrapped, "wrapped", 16, 1024)
    with tx() as conn:
        conn.execute(
            "UPDATE accounts SET pw_salt = ?, pw_iterations = ?, pw_auth_hash = ?, pw_wrapped = ? WHERE id = ?",
            (salt, body.iterations, sha256(auth), wrapped, account_id),
        )
    return Response(status_code=204)


@app.delete("/v1/accounts/{account_id}/password", status_code=204)
def remove_password(account_id: str, authorization: str | None = Header(None)):
    require_auth(account_id, authorization)
    with tx() as conn:
        conn.execute(
            "UPDATE accounts SET pw_salt = NULL, pw_iterations = NULL, pw_auth_hash = NULL, pw_wrapped = NULL "
            "WHERE id = ?",
            (account_id,),
        )
    return Response(status_code=204)


@app.get("/v1/accounts/{account_id}/password")
def password_params(account_id: str, request: Request):
    limiter.check(f"params:{client_ip(request)}", limit=60, window_s=3600)
    check_id(account_id)
    row = db().execute("SELECT pw_salt, pw_iterations FROM accounts WHERE id = ?", (account_id,)).fetchone()
    if row is None or row[0] is None:
        raise HTTPException(404, "no password")
    return {"salt": b64e(row[0]), "iterations": row[1]}


@app.post("/v1/accounts/{account_id}/password/login")
def password_login(account_id: str, body: PasswordLogin, request: Request):
    # Tight limits: this is the only endpoint where a guess can be checked online.
    limiter.check(f"login-id:{account_id}", limit=10, window_s=3600)
    limiter.check(f"login-ip:{client_ip(request)}", limit=30, window_s=3600)
    check_id(account_id)
    auth = b64d(body.auth, "auth", 32, 32)
    row = db().execute("SELECT pw_auth_hash, pw_wrapped FROM accounts WHERE id = ?", (account_id,)).fetchone()
    if row is None or row[0] is None or not hmac.compare_digest(row[0], sha256(auth)):
        raise HTTPException(401, "auth")
    touch(account_id)
    return {"wrapped": b64e(row[1])}
