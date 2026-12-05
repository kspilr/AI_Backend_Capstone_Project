from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.catalog import Book
from app.models.user import User
from app.models.wishlist import Wishlist
from app.schemas.wishlist import WishlistCreate, WishlistOut
from app.security import get_current_user

router = APIRouter(prefix="/api/wishlist", tags=["wishlist"])


@router.get("", response_model=list[WishlistOut])
def list_wishlist(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    return db.query(Wishlist).filter(Wishlist.user_id == user.id).all()


@router.post("", response_model=WishlistOut, status_code=status.HTTP_201_CREATED)
def add_to_wishlist(
    payload: WishlistCreate, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    book = db.get(Book, payload.book_id)
    if book is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Book not found")

    existing = (
        db.query(Wishlist)
        .filter(Wishlist.user_id == user.id, Wishlist.book_id == payload.book_id)
        .first()
    )
    if existing:
        return existing

    item = Wishlist(user_id=user.id, book_id=payload.book_id)
    db.add(item)
    db.commit()
    db.refresh(item)
    return item


@router.delete("/{item_id}", status_code=status.HTTP_204_NO_CONTENT)
def remove_from_wishlist(
    item_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    item = db.get(Wishlist, item_id)
    if item is None or item.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Wishlist item not found")
    db.delete(item)
    db.commit()
