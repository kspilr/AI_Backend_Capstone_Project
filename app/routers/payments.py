import uuid

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.order import Order
from app.models.payment import Payment
from app.models.user import User
from app.schemas.payment import PaymentInitiateRequest, PaymentOut
from app.security import get_current_user
from app.utils import utcnow

router = APIRouter(prefix="/api/payments", tags=["payments"])

VALID_METHODS = {"credit_card", "debit_card", "upi", "wallet"}


@router.post("/{order_id}/initiate", response_model=PaymentOut, status_code=status.HTTP_201_CREATED)
def initiate_payment(
    order_id: int,
    payload: PaymentInitiateRequest,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    order = db.get(Order, order_id)
    if order is None or order.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Order not found")
    if payload.method not in VALID_METHODS:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid payment method")

    existing = db.query(Payment).filter(Payment.order_id == order_id).first()
    if existing and existing.status == "SUCCESS":
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Order already paid")

    if existing:
        payment = existing
        payment.method = payload.method
    else:
        payment = Payment(order_id=order_id, method=payload.method, amount=order.grand_total)
        db.add(payment)

    # Simulated gateway: always succeeds for demo purposes.
    payment.status = "SUCCESS"
    payment.transaction_ref = f"TXN-{uuid.uuid4().hex[:12].upper()}"
    payment.paid_at = utcnow()
    order.status = "CONFIRMED"

    db.commit()
    db.refresh(payment)
    return payment


@router.get("/{order_id}/status", response_model=PaymentOut)
def payment_status(
    order_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)
):
    order = db.get(Order, order_id)
    if order is None or order.user_id != user.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Order not found")
    payment = db.query(Payment).filter(Payment.order_id == order_id).first()
    if payment is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Payment not found")
    return payment
