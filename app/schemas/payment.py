from datetime import datetime

from pydantic import BaseModel, ConfigDict


class PaymentInitiateRequest(BaseModel):
    method: str  # credit_card | debit_card | upi | wallet


class PaymentOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    order_id: int
    method: str
    amount: float
    status: str
    transaction_ref: str | None = None
    paid_at: datetime | None = None
