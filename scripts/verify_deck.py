"""Load the deck in headless Chromium, click through every slide, check for JS errors."""
from pathlib import Path

from playwright.sync_api import sync_playwright

DECK_PATH = Path(r"c:\Project\capstone-deck.html")


def main():
    errors = []
    with sync_playwright() as p:
        browser = p.chromium.launch()
        page = browser.new_page(viewport={"width": 1000, "height": 800})
        page.on("console", lambda msg: errors.append(msg.text) if msg.type == "error" else None)
        page.on("pageerror", lambda exc: errors.append(str(exc)))

        page.goto(DECK_PATH.as_uri())
        page.wait_for_selector("#slide h1", timeout=10000)

        total_text = page.locator("#progressLabel").inner_text()
        total = int(total_text.split("/")[1].strip())
        print(f"Deck reports {total} slides")

        for i in range(total):
            title = page.locator("#slide h1").inner_text()
            imgs = page.locator("#slide img").count()
            broken = 0
            for n in range(imgs):
                img = page.locator("#slide img").nth(n)
                natural_w = img.evaluate("el => el.naturalWidth")
                if natural_w == 0:
                    broken += 1
            status = f"slide {i+1}/{total}: {title!r} ({imgs} img, {broken} broken)"
            print(status)
            if broken:
                errors.append(f"BROKEN IMAGE on slide {i+1}: {title}")
            if i < total - 1:
                page.click("#nextBtn")
                page.wait_for_timeout(80)

        browser.close()

    print("\n--- JS console/page errors ---")
    if errors:
        for e in errors:
            print("ERROR:", e)
    else:
        print("None")


if __name__ == "__main__":
    main()
