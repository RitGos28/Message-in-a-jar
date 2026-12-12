"""Write a consistent copy of the database (safe while the server runs).

    docker compose exec -T api python snapshot.py /data/snapshots/miaj-$(date +%F).db
"""
import sqlite3
import sys

src = sqlite3.connect("/data/miaj.db")
dst = sqlite3.connect(sys.argv[1])
with dst:
    src.backup(dst)
dst.close()
src.close()
print("ok", sys.argv[1])
