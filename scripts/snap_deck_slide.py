"""Screenshot a specific slide of the deck for visual QA."""
import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

DECK_PATH = Path(r"c:\Project\capstone-deck.html")
slide_num = int(sys.argv[1]) if len(sys.argv) > 1 else 12
out_path = Path(__file__).resolve().parent.parent / "screenshots" / f"deck_slide_{slide_num}.png"

with sync_playwright() as p:
    browser = p.chromium.launch()
    page = browser.new_page(viewport={"width": 1000, "height": 900})
    page.goto(DECK_PATH.as_uri())
    page.wait_for_selector("#slide h1", timeout=10000)
    for _ in range(slide_num - 1):
        page.click("#nextBtn")
        page.wait_for_timeout(50)
    page.wait_for_timeout(200)
    page.screenshot(path=str(out_path))
    browser.close()

print("Saved", out_path)
