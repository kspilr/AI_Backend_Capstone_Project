"""Drive the real running app with Playwright and capture demo screenshots."""
import time
from pathlib import Path

from playwright.sync_api import sync_playwright

BASE_URL = "http://127.0.0.1:8000"
OUT_DIR = Path(__file__).resolve().parent.parent / "screenshots"
OUT_DIR.mkdir(exist_ok=True)

DEMO_EMAIL = "demo@bookworm.com"
DEMO_PASSWORD = "Demo@1234"


def shot(page, name):
    path = OUT_DIR / f"{name}.png"
    page.screenshot(path=str(path))
    print(f"Saved {path}")


def main():
    with sync_playwright() as p:
        browser = p.chromium.launch()
        page = browser.new_page(viewport={"width": 1440, "height": 900})

        # 1. Home page (logged out)
        page.goto(f"{BASE_URL}/")
        page.wait_for_selector("text=Bestsellers this Month", timeout=10000)
        time.sleep(0.3)
        shot(page, "01_home")

        # 2. Login page
        page.goto(f"{BASE_URL}/#/login")
        page.wait_for_selector("#loginForm")
        time.sleep(0.2)
        shot(page, "02_login")

        # Log in
        page.fill('#loginForm input[name="email"]', DEMO_EMAIL)
        page.fill('#loginForm input[name="password"]', DEMO_PASSWORD)
        page.click('#loginForm button[type="submit"], #loginForm button')
        page.wait_for_selector("text=Bestsellers this Month", timeout=10000)
        time.sleep(0.4)
        shot(page, "03_home_logged_in")

        # 3. Book detail page
        page.click(".book-cover >> nth=0")
        page.wait_for_selector("#addCartBtn", timeout=10000)
        time.sleep(0.3)
        shot(page, "04_book_detail")

        # Add to cart
        page.click("#addCartBtn")
        time.sleep(0.5)

        # 4. Cart page
        page.goto(f"{BASE_URL}/#/cart")
        page.wait_for_selector("text=Shopping Cart", timeout=10000)
        time.sleep(0.3)
        shot(page, "05_cart")

        # 5. Checkout page
        page.goto(f"{BASE_URL}/#/checkout")
        page.wait_for_selector("text=Order Summary", timeout=10000)
        time.sleep(0.3)
        shot(page, "06_checkout")

        # Fill address if none exists, else select existing
        if page.locator("#addressForm").count() > 0 and page.locator('input[name="address"]').count() == 0:
            page.click("details summary")
            page.fill('#addressForm input[name="first_name"]', "Demo")
            page.fill('#addressForm input[name="last_name"]', "User")
            page.fill('#addressForm input[name="line1"]', "789 Capstone Road")
            page.fill('#addressForm input[name="city"]', "Bengaluru")
            page.fill('#addressForm input[name="pin"]', "560001")
            page.fill('#addressForm input[name="state"]', "Karnataka")
            page.fill('#addressForm input[name="phone"]', "9123456780")
            page.click("#addressForm button")
            page.wait_for_selector('input[name="address"]', timeout=10000)
            time.sleep(0.3)

        page.fill("#giftPointsInput", "10")
        time.sleep(0.2)
        shot(page, "07_checkout_filled")

        page.click("#placeOrderBtn")
        page.wait_for_selector("text=Complete Payment", timeout=10000)
        time.sleep(0.3)

        # 6. Payment page
        shot(page, "08_payment")

        page.click('button[data-method="upi"]')
        time.sleep(0.2)
        page.click("#payBtn")
        page.wait_for_selector("text=purchase was successful", timeout=10000)
        time.sleep(0.3)

        # 7. Order success page
        shot(page, "09_order_success")

        # 8. My Orders page
        page.goto(f"{BASE_URL}/#/orders")
        page.wait_for_selector("text=My Orders", timeout=10000)
        time.sleep(0.3)
        shot(page, "10_my_orders")

        # 9. Swagger docs
        page.goto(f"{BASE_URL}/docs")
        page.wait_for_selector("text=Book Worm E-Bookstore API", timeout=10000)
        time.sleep(0.5)
        shot(page, "11_swagger_docs")

        browser.close()


if __name__ == "__main__":
    main()
