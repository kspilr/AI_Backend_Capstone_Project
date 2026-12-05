from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.catalog import Author, Book, Category
from app.schemas.catalog import AuthorOut, BookListOut, BookOut, CategoryOut

router = APIRouter(prefix="/api", tags=["catalog"])


@router.get("/categories", response_model=list[CategoryOut])
def list_categories(db: Session = Depends(get_db)):
    return db.query(Category).all()


@router.get("/authors", response_model=list[AuthorOut])
def list_authors(db: Session = Depends(get_db)):
    return db.query(Author).all()


@router.get("/books", response_model=BookListOut)
def list_books(
    db: Session = Depends(get_db),
    category: str | None = Query(None, description="Category slug"),
    author_id: int | None = None,
    format: str | None = None,
    min_price: float | None = None,
    max_price: float | None = None,
    search: str | None = None,
    sort_by: str = Query("relevance", pattern="^(relevance|price_asc|price_desc|rating)$"),
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
):
    query = db.query(Book)

    if category:
        query = query.join(Category).filter(Category.slug == category)
    if author_id:
        query = query.filter(Book.author_id == author_id)
    if format:
        query = query.filter(Book.format == format)
    if min_price is not None:
        query = query.filter(Book.price >= min_price)
    if max_price is not None:
        query = query.filter(Book.price <= max_price)
    if search:
        query = query.filter(Book.title.ilike(f"%{search}%"))

    total = query.count()

    if sort_by == "price_asc":
        query = query.order_by(Book.price.asc())
    elif sort_by == "price_desc":
        query = query.order_by(Book.price.desc())
    elif sort_by == "rating":
        query = query.order_by(Book.avg_rating.desc())
    else:
        query = query.order_by(Book.sells_count.desc())

    items = query.offset((page - 1) * page_size).limit(page_size).all()
    return BookListOut(total=total, items=items)


@router.get("/books/bestsellers", response_model=list[BookOut])
def bestsellers(db: Session = Depends(get_db), limit: int = Query(10, ge=1, le=50)):
    return db.query(Book).order_by(Book.sells_count.desc()).limit(limit).all()


@router.get("/books/new-launches", response_model=list[BookOut])
def new_launches(db: Session = Depends(get_db), limit: int = Query(10, ge=1, le=50)):
    return db.query(Book).order_by(Book.created_at.desc()).limit(limit).all()


@router.get("/books/recommended", response_model=list[BookOut])
def recommended(db: Session = Depends(get_db), limit: int = Query(10, ge=1, le=50)):
    return db.query(Book).order_by(Book.avg_rating.desc()).limit(limit).all()


@router.get("/books/{book_id}", response_model=BookOut)
def get_book(book_id: int, db: Session = Depends(get_db)):
    book = db.get(Book, book_id)
    if book is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Book not found")
    return book


@router.get("/books/{book_id}/related", response_model=list[BookOut])
def related_books(book_id: int, db: Session = Depends(get_db), limit: int = Query(5, ge=1, le=20)):
    book = db.get(Book, book_id)
    if book is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Book not found")
    return (
        db.query(Book)
        .filter(Book.category_id == book.category_id, Book.id != book_id)
        .order_by(Book.avg_rating.desc())
        .limit(limit)
        .all()
    )
