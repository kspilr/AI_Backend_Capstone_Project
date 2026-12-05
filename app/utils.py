from datetime import datetime, timezone


def utcnow() -> datetime:
    """Naive UTC datetime, kept naive so SQLite and PostgreSQL store/compare consistently."""
    return datetime.now(timezone.utc).replace(tzinfo=None)
