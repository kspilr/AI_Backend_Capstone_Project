from sqlalchemy.orm import Session

from app.models.catalog import Author, Book, Category
from app.models.user import User
from app.security import hash_password

CATEGORIES = [
    ("Fiction", "fiction"),
    ("Non-fiction", "non-fiction"),
    ("Self Help", "self-help"),
    ("Mystery", "mystery"),
    ("Thriller", "thriller"),
    ("Science Fiction", "science-fiction"),
    ("Biography", "biography"),
    ("Children's", "childrens"),
]

AUTHORS = [
    "Arjun Patel",
    "Raj Patel",
    "James Wright",
    "Laura Mitchell",
    "James Adams",
    "Jessica Martin",
    "Daniel Reed",
    "Clara Nelson",
    "Emily Parker",
]

BOOKS = [
    ("The Art of Focus", "Arjun Patel", "self-help", 399.0, "Paperback", 0, 145, 5),
    ("The Art of Learning", "Raj Patel", "self-help", 259.0, "Paperback", 0, 98, 5),
    ("The Path to Success", "James Wright", "self-help", 359.0, "Paperback", 0, 120, 5),
    ("The Midnight Hour", "James Adams", "thriller", 299.0, "Paperback", 0, 210, 4),
    ("Beneath the Stars", "Jessica Martin", "fiction", 499.0, "Hard Cover", 0, 175, 6),
    ("The Final Frontier", "Laura Mitchell", "science-fiction", 359.0, "Paperback", 0, 88, 7),
    ("Joy of Minimalism", "Daniel Reed", "self-help", 149.0, "Paperback", 1, 145, 3),
    ("The Vanishing House", "Clara Nelson", "mystery", 99.0, "eBook", 1, 64, 2),
    ("The Lost Kitten", "Emily Parker", "childrens", 339.0, "Hard Cover", 1, 52, 4),
]


def seed_if_empty(db: Session) -> None:
    if db.query(Category).first() is not None:
        return

    category_map: dict[str, Category] = {}
    for name, slug in CATEGORIES:
        cat = Category(name=name, slug=slug)
        db.add(cat)
        category_map[slug] = cat

    author_map: dict[str, Author] = {}
    for name in AUTHORS:
        author = Author(name=name, bio=f"{name} is a published author.")
        db.add(author)
        author_map[name] = author

    db.flush()

    for title, author_name, cat_slug, price, fmt, is_new, sells, delivery_days in BOOKS:
        db.add(
            Book(
                title=title,
                author_id=author_map[author_name].id,
                category_id=category_map[cat_slug].id,
                description=f"{title} — a great read recommended for every bookworm.",
                price=price,
                format=fmt,
                stock_qty=100,
                avg_rating=4.2,
                sells_count=sells,
                tentative_delivery_days=delivery_days,
            )
        )

    demo_user = User(
        name="Demo User",
        email="demo@bookworm.com",
        password_hash=hash_password("Demo@1234"),
        phone="9999999999",
        gift_points=100,
    )
    db.add(demo_user)

    db.commit()
