from datetime import datetime

from pydantic import BaseModel, ConfigDict

from app.schemas.catalog import BookOut


class CheckoutRequest(BaseModel):
    address_id: int
    gift_points_to_redeem: int = 0
    coupon_code: str | None = None


class OrderItemOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    book: BookOut
    quantity: int
    price_at_purchase: float


class OrderOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    status: str
    price_total: float
    tax: float
    delivery_charge: float
    discount: float
    gift_points_redeemed: int
    grand_total: float
    coupon_code: str | None = None
    placed_at: datetime
    cancel_window_expires_at: datetime
    items: list[OrderItemOut]
