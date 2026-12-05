from pydantic import BaseModel, ConfigDict

from app.schemas.catalog import BookOut


class CartItemCreate(BaseModel):
    book_id: int
    quantity: int = 1


class CartItemUpdate(BaseModel):
    quantity: int


class CartItemOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    book: BookOut
    quantity: int


class CartOut(BaseModel):
    items: list[CartItemOut]
    subtotal: float
