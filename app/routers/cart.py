from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.cart import CartItem
from app.models.catalog import Book
from app.models.user import User
from app.schemas.cart import CartItemCreate, CartItemUpdate, CartOut
from app.security import get_current_user

router = APIRouter(prefix="/api/cart", tags=["cart"])


@router.get("", response_model=CartOut)
def get_cart(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    items = db.query(CartItem).filter(CartItem.user_id == user.id).all()
    subtotal = sum(item.book.price * item.quantity for item in items)
    return CartOut(items=items, subtotal=round(subtotal, 2))


@router.post("", response_model=CartOut, status_code=status.HTTP_201_CREATED)
def add_to_cart(
    payload: CartItemCreate, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    book = db.get(Book, payload.book_id)
    if book is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Book not found")

    existing = (
        db.query(CartItem)
        .filter(CartItem.user_id == user.id, CartItem.book_id == payload.book_id)
        .first()
    )
    if existing:
        existing.quantity += payload.quantity
    else:
        db.add(CartItem(user_id=user.id, book_id=payload.book_id, quantity=payload.quantity))
    db.commit()
    return get_cart(db, user)


@router.put("/{item_id}", response_model=CartOut)
def update_cart_item(
    item_id: int,
    payload: CartItemUpdate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    item = db.get(CartItem, item_id)
    if item is None or item.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Cart item not found")
    if payload.quantity <= 0:
        db.delete(item)
    else:
        item.quantity = payload.quantity
    db.commit()
    return get_cart(db, user)


@router.delete("/{item_id}", response_model=CartOut)
def remove_cart_item(
    item_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    item = db.get(CartItem, item_id)
    if item is None or item.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Cart item not found")
    db.delete(item)
    db.commit()
    return get_cart(db, user)
