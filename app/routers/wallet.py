from fastapi import APIRouter, Depends
from pydantic import BaseModel

from app.models.user import User
from app.security import get_current_user

router = APIRouter(prefix="/api/wallet", tags=["wallet"])


class WalletOut(BaseModel):
    gift_points: int
    value_in_rupees: float


@router.get("", response_model=WalletOut)
def get_wallet(user: User = Depends(get_current_user)):
    return WalletOut(gift_points=user.gift_points, value_in_rupees=float(user.gift_points))
