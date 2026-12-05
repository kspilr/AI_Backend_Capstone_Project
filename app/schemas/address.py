from pydantic import BaseModel, ConfigDict


class AddressCreate(BaseModel):
    first_name: str
    last_name: str
    line1: str
    line2: str | None = None
    city: str
    state: str
    pin: str
    country: str = "India"
    phone: str
    email: str | None = None
    is_default: bool = False


class AddressUpdate(AddressCreate):
    pass


class AddressOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    user_id: int
    first_name: str
    last_name: str
    line1: str
    line2: str | None = None
    city: str
    state: str
    pin: str
    country: str
    phone: str
    email: str | None = None
    is_default: bool
