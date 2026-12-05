"""Inject real app screenshots into the capstone demo deck HTML."""
import json
import re
from pathlib import Path

DECK_PATH = Path(r"c:\Project\capstone-deck.html")
URIS_PATH = Path(__file__).resolve().parent.parent / "screenshots" / "data_uris.json"

with open(URIS_PATH, encoding="utf-8") as f:
    uris = json.load(f)

html = DECK_PATH.read_text(encoding="utf-8")

# ---------- 1. Add CSS for screenshot frames ----------
new_css = """
  .shot-frame{border:1px solid var(--paper-edge); border-radius:10px; overflow:hidden; background:#0d0e11; box-shadow:0 10px 24px -14px rgba(0,0,0,.35);}
  .shot-frame img{display:block; width:100%; height:auto;}
  .shot-grid{display:grid; grid-template-columns:1fr 1fr; gap:14px;}
  @media (max-width:620px){.shot-grid{grid-template-columns:1fr;}}
  .shot-cap{font-family:var(--font-mono); font-size:.72rem; color:var(--ink-soft); margin-top:6px; text-align:center;}
  .shot-col{display:flex; flex-direction:column; min-width:0;}
"""
html = html.replace("  @media (prefers-reduced-motion:reduce){*{transition:none!important; animation:none!important;}}",
                     new_css + "  @media (prefers-reduced-motion:reduce){*{transition:none!important; animation:none!important;}}")

# ---------- 2. Build new screenshot slide objects ----------
def shot(key, caption):
    return f'<div class="shot-col"><div class="shot-frame"><img src="{uris[key]}" alt="{caption}" loading="lazy"></div><div class="shot-cap">{caption}</div></div>'

def pair_slide(kicker, title, key_a, cap_a, key_b, cap_b, script):
    body = f'<div class="shot-grid">{shot(key_a, cap_a)}{shot(key_b, cap_b)}</div>'
    return make_slide(kicker, title, body, script)

def single_slide(kicker, title, key, caption, script, sub=None):
    body = f'<div class="shot-frame">{"" if True else ""}<img src="{uris[key]}" alt="{caption}" loading="lazy"></div><div class="shot-cap">{caption}</div>'
    return make_slide(kicker, title, body, script, sub)

def make_slide(kicker, title, body, script, sub=None):
    sub_js = f"    sub:{json.dumps(sub)},\n" if sub else ""
    return (
        "  {\n"
        f"    kicker:{json.dumps(kicker)},\n"
        f"    title:{json.dumps(title)},\n"
        f"{sub_js}"
        f"    body:{json.dumps(body)},\n"
        f"    script:{json.dumps(script)}\n"
        "  }"
    )

new_slides = [
    pair_slide(
        "11 · Screenshot", "Home & Login",
        "01_home", "Catalogue home — bestsellers, category filter, live search",
        "02_login", "Login / register — demo account pre-seeded",
        "Here's the actual browser UI I built on top of the API. The home page pulls bestsellers and the full catalogue live from PostgreSQL, with category filtering and search. The login screen supports both a new registration and the seeded demo account."
    ),
    pair_slide(
        "12 · Screenshot", "Signed In & Book Detail",
        "03_home_logged_in", "Signed in — wallet balance and cart count update in the header",
        "04_book_detail", "Book detail — description, rating, related reads, reviews",
        "Once logged in, the header picks up the gift points wallet balance and cart count live. Opening a book shows its description, price, rating, and a review form — all backed by real endpoints, not placeholders."
    ),
    pair_slide(
        "13 · Screenshot", "Cart & Checkout",
        "05_cart", "Cart — quantity controls, running subtotal",
        "06_checkout", "Checkout — saved delivery addresses, order summary",
        "The cart supports quantity changes and removal with the subtotal updating instantly. Checkout lets you pick a saved delivery address or add a new one, right next to the order summary."
    ),
    pair_slide(
        "14 · Screenshot", "Gift Points & Payment",
        "07_checkout_filled", "Redeeming 10 gift points against the order",
        "08_payment", "Payment screen — credit card, debit card, UPI, wallet",
        "Redeeming gift points recalculates the payable amount live. The payment screen offers the same options from the original wireframe — credit card, debit card, UPI, and wallet — through a simulated gateway."
    ),
    pair_slide(
        "15 · Screenshot", "Confirmation & Order History",
        "09_order_success", "Purchase confirmation screen",
        "10_my_orders", "Order history — status badges, Buy It Again, Cancel Order",
        "After payment, the confirmation screen lists exactly what was purchased. My Orders shows the full history with live status badges, a Buy It Again shortcut, and a Cancel Order button that only appears inside the 48-hour window."
    ),
    single_slide(
        "16 · Screenshot", "Swagger UI — Live API Docs",
        "11_swagger_docs", "Interactive OpenAPI docs at /docs, generated automatically from the code",
        "Behind all of this sits the same FastAPI backend, with interactive Swagger documentation generated automatically from the code at the slash-docs route — every endpoint I just used in the UI, ready to try directly."
    ),
]

insertion = ",\n".join(new_slides) + ",\n  {"

# Insert right before the "11 · Proof" slide object (which currently starts the postgres proof slide)
marker = '  {\n    kicker:"11 · Proof",'
assert marker in html, "Could not find insertion marker for proof slide"
html = html.replace(marker, insertion.rsplit(",\n  {", 1)[0] + ",\n" + marker, 1)

# ---------- 3. Renumber kickers for slides after insertion point ----------
# Old numbering 11..14 (Proof, Workflow, Transparency, Wrap-up) must become 17..20
renumber_map = {
    '"11 · Proof"': '"17 · Proof"',
    '"12 · Workflow"': '"18 · Workflow"',
    '"13 · Transparency"': '"19 · Transparency"',
    '"14 · Wrap-up"': '"20 · Wrap-up"',
}
for old, new in renumber_map.items():
    html = html.replace(old, new)

DECK_PATH.write_text(html, encoding="utf-8")
print("Deck updated:", DECK_PATH)
print("New slide count check: searching for 'kicker:' occurrences")
print(len(re.findall(r"kicker:", html)))
