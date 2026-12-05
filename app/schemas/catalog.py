from datetime import datetime

from pydantic import BaseModel, ConfigDict


class CategoryOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    slug: str
    parent_id: int | None = None


class AuthorOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    bio: str | None = None
    image_url: str | None = None


class BookOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    title: str
    author: AuthorOut
    category: CategoryOut
    description: str | None = None
    price: float
    format: str
    language: str
    isbn: str | None = None
    cover_image_url: str | None = None
    stock_qty: int
    avg_rating: float
    sells_count: int
    tentative_delivery_days: int
    created_at: datetime


class BookListOut(BaseModel):
    total: int
    items: list[BookOut]
