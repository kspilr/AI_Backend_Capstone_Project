from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.order import Order
from app.models.user import User
from app.schemas.cart import CartOut
from app.schemas.order import CheckoutRequest, OrderOut
from app.security import get_current_user
from app.services import order_service

router = APIRouter(prefix="/api/orders", tags=["orders"])


@router.post("", response_model=OrderOut, status_code=status.HTTP_201_CREATED)
def checkout(
    payload: CheckoutRequest, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    return order_service.checkout(
        db, user, payload.address_id, payload.gift_points_to_redeem, payload.coupon_code
    )


@router.get("", response_model=list[OrderOut])
def list_orders(db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    return (
        db.query(Order)
        .filter(Order.user_id == user.id)
        .order_by(Order.placed_at.desc())
        .all()
    )


@router.get("/{order_id}", response_model=OrderOut)
def get_order(order_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    order = db.get(Order, order_id)
    if order is None or order.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Order not found")
    return order


@router.post("/{order_id}/cancel", response_model=OrderOut)
def cancel_order(
    order_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    return order_service.cancel_order(db, user, order_id)


@router.post("/{order_id}/buy-again", response_model=CartOut)
def buy_again(order_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    order_service.buy_again(db, user, order_id)
    from app.routers.cart import get_cart

    return get_cart(db, user)
