from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.catalog import Book
from app.models.review import Review
from app.models.user import User
from app.schemas.review import ReviewCreate, ReviewOut
from app.security import get_current_user

router = APIRouter(prefix="/api/books", tags=["reviews"])


@router.get("/{book_id}/reviews", response_model=list[ReviewOut])
def list_reviews(book_id: int, db: Session = Depends(get_db)):
    return db.query(Review).filter(Review.book_id == book_id).order_by(Review.created_at.desc()).all()


@router.post("/{book_id}/reviews", response_model=ReviewOut, status_code=status.HTTP_201_CREATED)
def create_review(
    book_id: int,
    payload: ReviewCreate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    book = db.get(Book, book_id)
    if book is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Book not found")

    review = Review(
        book_id=book_id,
        user_id=user.id,
        reviewer_name=user.name,
        rating=payload.rating,
        comment=payload.comment,
    )
    db.add(review)
    db.flush()

    all_reviews = db.query(Review).filter(Review.book_id == book_id).all()
    book.avg_rating = round(sum(r.rating for r in all_reviews) / len(all_reviews), 2)

    db.commit()
    db.refresh(review)
    return review
