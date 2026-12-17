FROM python:3.13-slim
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1 MIAJ_DB=/data/miaj.db
WORKDIR /app
COPY --chmod=0644 requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
# 0644: the checkout may be owner-only (e.g. copied from an ExFAT drive).
COPY --chmod=0644 app.py snapshot.py policy.html delete.html ./
RUN useradd --uid 10001 --no-create-home miaj && mkdir /data && chown miaj /data
USER miaj
EXPOSE 8000
# One worker: rate limits live in memory and SQLite has one writer anyway.
CMD ["uvicorn", "app:app", "--host", "0.0.0.0", "--port", "8000", "--workers", "1", "--proxy-headers"]
