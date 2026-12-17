import base64
import hashlib
import os
import secrets

import pytest
from fastapi.testclient import TestClient

import app as server


def b64(raw: bytes) -> str:
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def new_id() -> str:
    return "".join(secrets.choice("abcdefghijklmnopqrstuvwxyz234567") for _ in range(16))


@pytest.fixture
def client(tmp_path, monkeypatch):
    monkeypatch.setattr(server, "DB_PATH", str(tmp_path / "t.db"))
    server.limiter.reset()
    return TestClient(server.app)


@pytest.fixture
def account(client):
    aid, key = new_id(), secrets.token_bytes(32)
    assert client.post("/v1/accounts", json={"id": aid, "auth": b64(key)}).status_code == 201
    return aid, {"Authorization": f"Bearer {b64(key)}"}


def test_health(client):
    assert client.get("/health").json() == {"ok": True}


def test_duplicate_and_bad_ids(client, account):
    aid, _ = account
    assert client.post("/v1/accounts", json={"id": aid, "auth": b64(os.urandom(32))}).status_code == 409
    assert client.post("/v1/accounts", json={"id": "short", "auth": b64(os.urandom(32))}).status_code == 404
    assert client.post("/v1/accounts", json={"id": new_id(), "auth": b64(b"x")}).status_code == 400


def test_backup_round_trip_and_versions(client, account):
    aid, h = account
    assert client.get(f"/v1/accounts/{aid}/backup", headers=h).status_code == 404
    r = client.put(f"/v1/accounts/{aid}/backup", headers={**h, "If-Match": '"0"'}, content=b"blob1")
    assert r.status_code == 200 and r.headers["etag"] == '"1"'
    r = client.get(f"/v1/accounts/{aid}/backup", headers=h)
    assert r.content == b"blob1" and r.headers["etag"] == '"1"'
    # A second phone still on version 0 must not overwrite.
    r = client.put(f"/v1/accounts/{aid}/backup", headers={**h, "If-Match": '"0"'}, content=b"stale")
    assert r.status_code == 409 and r.headers["etag"] == '"1"'
    assert client.get(f"/v1/accounts/{aid}/backup", headers=h).content == b"blob1"
    r = client.put(f"/v1/accounts/{aid}/backup", headers={**h, "If-Match": '"1"'}, content=b"blob2")
    assert r.headers["etag"] == '"2"'


def test_auth_required_and_wrong_key(client, account):
    aid, _ = account
    assert client.get(f"/v1/accounts/{aid}/backup").status_code == 401
    bad = {"Authorization": f"Bearer {b64(os.urandom(32))}"}
    assert client.get(f"/v1/accounts/{aid}/backup", headers=bad).status_code == 401
    assert client.put(f"/v1/accounts/{aid}/backup", headers=bad, content=b"x").status_code == 401
    assert client.delete(f"/v1/accounts/{aid}", headers=bad).status_code == 401
    # Unknown account looks the same as a wrong key.
    assert client.get(f"/v1/accounts/{new_id()}/backup", headers=bad).status_code == 401


def test_size_limit(client, account, monkeypatch):
    aid, h = account
    monkeypatch.setattr(server, "MAX_BACKUP_BYTES", 10)
    assert client.put(f"/v1/accounts/{aid}/backup", headers=h, content=b"x" * 11).status_code == 413
    assert client.put(f"/v1/accounts/{aid}/backup", headers=h, content=b"").status_code == 400


def test_password_fallback(client, account):
    aid, h = account
    assert client.get(f"/v1/accounts/{aid}/password").status_code == 404
    pw_auth, wrapped, salt = os.urandom(32), os.urandom(60), os.urandom(16)
    body = {"salt": b64(salt), "iterations": 600_000, "auth": b64(pw_auth), "wrapped": b64(wrapped)}
    assert client.put(f"/v1/accounts/{aid}/password", headers=h, json=body).status_code == 204
    assert client.get(f"/v1/accounts/{aid}/password").json() == {"salt": b64(salt), "iterations": 600_000}
    r = client.post(f"/v1/accounts/{aid}/password/login", json={"auth": b64(pw_auth)})
    assert r.status_code == 200 and r.json() == {"wrapped": b64(wrapped)}
    assert client.post(f"/v1/accounts/{aid}/password/login", json={"auth": b64(os.urandom(32))}).status_code == 401
    assert client.delete(f"/v1/accounts/{aid}/password", headers=h).status_code == 204
    assert client.get(f"/v1/accounts/{aid}/password").status_code == 404
    assert client.post(f"/v1/accounts/{aid}/password/login", json={"auth": b64(pw_auth)}).status_code == 401


def test_password_rules(client, account):
    aid, h = account
    body = {"salt": b64(os.urandom(16)), "iterations": 1000, "auth": b64(os.urandom(32)), "wrapped": b64(os.urandom(60))}
    assert client.put(f"/v1/accounts/{aid}/password", headers=h, json=body).status_code == 400
    assert client.put(f"/v1/accounts/{aid}/password", json={**body, "iterations": 600_000}).status_code == 401


def test_login_is_rate_limited(client, account):
    aid, _ = account
    codes = [client.post(f"/v1/accounts/{aid}/password/login", json={"auth": b64(os.urandom(32))}).status_code
             for _ in range(12)]
    assert codes[:10] == [401] * 10 and codes[10:] == [429, 429]


def test_account_creation_is_rate_limited(client):
    codes = [client.post("/v1/accounts", json={"id": new_id(), "auth": b64(os.urandom(32))},
                         headers={"CF-Connecting-IP": "203.0.113.9"}).status_code for _ in range(11)]
    assert codes[:10] == [201] * 10 and codes[10] == 429
    # A different address is unaffected.
    assert client.post("/v1/accounts", json={"id": new_id(), "auth": b64(os.urandom(32))},
                       headers={"CF-Connecting-IP": "203.0.113.10"}).status_code == 201


def test_delete_removes_everything(client, account):
    aid, h = account
    client.put(f"/v1/accounts/{aid}/backup", headers=h, content=b"blob")
    assert client.delete(f"/v1/accounts/{aid}", headers=h).status_code == 204
    assert client.get(f"/v1/accounts/{aid}/backup", headers=h).status_code == 401
    conn = server.db()
    assert conn.execute("SELECT COUNT(*) FROM backups").fetchone()[0] == 0
    # The id can be reused afterwards (e.g. turning backup back on).
    assert client.post("/v1/accounts", json={"id": aid, "auth": b64(os.urandom(32))}).status_code == 201


def test_server_never_stores_raw_keys(client, account):
    aid, h = account
    key = base64.urlsafe_b64decode(h["Authorization"][7:] + "==")
    stored = server.db().execute("SELECT auth_hash FROM accounts WHERE id = ?", (aid,)).fetchone()[0]
    assert stored == hashlib.sha256(key).digest() and stored != key


def test_privacy_policy_page():
    from fastapi.testclient import TestClient

    import app as server

    res = TestClient(server.app).get("/docs/policy")
    assert res.status_code == 200
    assert res.headers["content-type"].startswith("text/html")
    assert "Giara" in res.text

    res = TestClient(server.app).get("/docs/delete")
    assert res.status_code == 200
    assert "account ID" in res.text


def test_inactive_accounts_are_purged(client, account):
    import time

    aid, h = account
    client.put(f"/v1/accounts/{aid}/backup", headers=h, content=b"blob")

    def age(seconds):
        server.db().execute("UPDATE accounts SET last_seen = ? WHERE id = ?", (int(time.time()) - seconds, aid))

    age(server.INACTIVE_AFTER_S - 3600)
    assert server.purge_inactive() == 0
    # Signing in resets the clock.
    age(server.INACTIVE_AFTER_S + 3600)
    assert client.get(f"/v1/accounts/{aid}/backup", headers=h).status_code == 200
    assert server.purge_inactive() == 0
    age(server.INACTIVE_AFTER_S + 3600)
    assert server.purge_inactive() == 1
    assert server.db().execute("SELECT COUNT(*) FROM backups").fetchone()[0] == 0


def test_old_database_gains_last_seen(tmp_path, monkeypatch):
    import sqlite3

    path = str(tmp_path / "old.db")
    old = sqlite3.connect(path)
    old.executescript(
        "CREATE TABLE accounts (id TEXT PRIMARY KEY, auth_hash BLOB NOT NULL, created_at INTEGER NOT NULL, "
        "pw_salt BLOB, pw_iterations INTEGER, pw_auth_hash BLOB, pw_wrapped BLOB);"
        "CREATE TABLE backups (id TEXT PRIMARY KEY, version INTEGER NOT NULL, data BLOB NOT NULL, updated_at INTEGER NOT NULL);"
        "INSERT INTO accounts (id, auth_hash, created_at) VALUES ('a', x'00', 100);"
        "INSERT INTO backups VALUES ('a', 1, x'00', 200);"
    )
    old.commit()
    old.close()
    monkeypatch.setattr(server, "DB_PATH", path)
    assert server.db().execute("SELECT last_seen FROM accounts").fetchone()[0] == 200


def test_ping(client, account):
    aid, h = account
    r = client.post(f"/v1/accounts/{aid}/ping", headers=h)
    assert r.status_code == 200 and r.json() == {"status": "received"}
    assert client.post(f"/v1/accounts/{aid}/ping").status_code == 401
    assert client.post(f"/v1/accounts/{new_id()}/ping", headers=h).status_code == 401
