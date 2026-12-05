from datetime import timedelta

from fastapi import HTTPException, status
from sqlalchemy.orm import Session

from app.models.address import Address
from app.models.cart import CartItem
from app.models.coupon import Coupon
from app.models.order import Order, OrderItem
from app.models.user import User
from app.utils import utcnow

TAX_RATE = 0.12
FREE_DELIVERY_THRESHOLD = 500.0
DELIVERY_CHARGE = 40.0
GIFT_POINT_VALUE = 1.0  # 1 point = ₹1
CANCEL_WINDOW_HOURS = 48


def checkout(
    db: Session,
    user: User,
    address_id: int,
    gift_points_to_redeem: int,
    coupon_code: str | None,
) -> Order:
    address = db.get(Address, address_id)
    if address is None or address.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Address not found")

    cart_items = db.query(CartItem).filter(CartItem.user_id == user.id).all()
    if not cart_items:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Cart is empty")

    price_total = sum(item.book.price * item.quantity for item in cart_items)

    discount = 0.0
    if coupon_code:
        coupon = db.query(Coupon).filter(Coupon.code == coupon_code).first()
        if coupon is None or coupon.valid_till < utcnow():
            raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid or expired coupon")
        discount += price_total * (coupon.discount_percent / 100)

    if gift_points_to_redeem < 0:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid gift points")
    if gift_points_to_redeem > user.gift_points:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Not enough gift points")
    gift_points_discount = gift_points_to_redeem * GIFT_POINT_VALUE
    discount += gift_points_discount

    tax = round(price_total * TAX_RATE, 2)
    delivery_charge = 0.0 if price_total >= FREE_DELIVERY_THRESHOLD else DELIVERY_CHARGE
    grand_total = max(0.0, round(price_total + tax + delivery_charge - discount, 2))

    now = utcnow()
    order = Order(
        user_id=user.id,
        address_id=address_id,
        status="PLACED",
        price_total=round(price_total, 2),
        tax=tax,
        delivery_charge=delivery_charge,
        discount=round(discount, 2),
        gift_points_redeemed=gift_points_to_redeem,
        grand_total=grand_total,
        coupon_code=coupon_code,
        placed_at=now,
        cancel_window_expires_at=now + timedelta(hours=CANCEL_WINDOW_HOURS),
    )
    db.add(order)
    db.flush()

    for item in cart_items:
        db.add(
            OrderItem(
                order_id=order.id,
                book_id=item.book_id,
                quantity=item.quantity,
                price_at_purchase=item.book.price,
            )
        )
        item.book.sells_count += item.quantity

    user.gift_points -= gift_points_to_redeem

    for item in cart_items:
        db.delete(item)

    db.commit()
    db.refresh(order)
    return order


def cancel_order(db: Session, user: User, order_id: int) -> Order:
    order = db.get(Order, order_id)
    if order is None or order.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Order not found")
    if order.status == "CANCELLED":
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Order already cancelled")
    if utcnow() > order.cancel_window_expires_at:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Cancellation window of 48 hours has expired",
        )
    order.status = "CANCELLED"
    user.gift_points += order.gift_points_redeemed
    db.commit()
    db.refresh(order)
    return order


def buy_again(db: Session, user: User, order_id: int) -> list[CartItem]:
    order = db.get(Order, order_id)
    if order is None or order.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Order not found")

    added = []
    for order_item in order.items:
        existing = (
            db.query(CartItem)
            .filter(CartItem.user_id == user.id, CartItem.book_id == order_item.book_id)
            .first()
        )
        if existing:
            existing.quantity += order_item.quantity
            added.append(existing)
        else:
            new_item = CartItem(user_id=user.id, book_id=order_item.book_id, quantity=order_item.quantity)
            db.add(new_item)
            added.append(new_item)
    db.commit()
    for item in added:
        db.refresh(item)
    return added
