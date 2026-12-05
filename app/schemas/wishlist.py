from pydantic import BaseModel, ConfigDict

from app.schemas.catalog import BookOut


class WishlistCreate(BaseModel):
    book_id: int


class WishlistOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    book: BookOut
