const app = document.getElementById("app");

/* ---------- toast ---------- */
function toast(message, type = "info") {
  const el = document.createElement("div");
  const colors = {
    info: "bg-neutral-800 border-neutral-700",
    success: "bg-emerald-900/80 border-emerald-600",
    error: "bg-red-900/80 border-red-600",
  };
  el.className = `toast ${colors[type]} border text-sm rounded-lg px-4 py-2 shadow-lg max-w-xs`;
  el.textContent = message;
  document.getElementById("toast").appendChild(el);
  setTimeout(() => el.remove(), 3500);
}

function fmt(n) {
  return `₹${Number(n).toFixed(2)}`;
}

function escapeHtml(str) {
  if (str === null || str === undefined) return "";
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

/* ---------- header state ---------- */
let cartCountCache = 0;

async function refreshHeader() {
  const authArea = document.getElementById("authArea");
  const walletBadge = document.getElementById("walletBadge");
  const cartCount = document.getElementById("cartCount");

  if (Auth.isLoggedIn()) {
    const user = Auth.getUser();
    authArea.innerHTML = `
      <span class="text-neutral-400 hidden sm:inline">Hi, ${escapeHtml(user?.name || "")}</span>
      <button id="logoutBtn" class="hover:text-red-400 transition">Logout</button>
    `;
    document.getElementById("logoutBtn").addEventListener("click", () => {
      Auth.logout();
      toast("Logged out", "info");
      refreshHeader();
      navigate("/");
    });

    try {
      const wallet = await Api.get("/wallet");
      walletBadge.textContent = `🎁 ${wallet.gift_points} pts`;
      walletBadge.classList.remove("hidden");
      walletBadge.classList.add("inline-flex");
    } catch {
      walletBadge.classList.add("hidden");
    }

    try {
      const cart = await Api.get("/cart");
      const count = cart.items.reduce((sum, i) => sum + i.quantity, 0);
      cartCountCache = count;
      cartCount.textContent = count;
      cartCount.classList.toggle("hidden", count === 0);
    } catch {
      /* ignore */
    }
  } else {
    authArea.innerHTML = `<a href="#/login" class="hover:text-amber-400 transition">Login</a>`;
    walletBadge.classList.add("hidden");
    cartCount.classList.add("hidden");
  }
}

function requireAuth() {
  if (!Auth.isLoggedIn()) {
    toast("Please log in first", "error");
    navigate("/login");
    return false;
  }
  return true;
}

/* ---------- book card ---------- */
function bookCard(book) {
  return `
    <a href="#/book/${book.id}" class="fade-in block bg-neutral-900 border border-neutral-800 rounded-xl p-3 hover:border-amber-400/60 transition group">
      <div class="book-cover mb-3 text-xs group-hover:scale-[1.02] transition">${escapeHtml(book.title)}</div>
      <h3 class="font-semibold text-sm leading-snug line-clamp-2">${escapeHtml(book.title)}</h3>
      <p class="text-xs text-neutral-500 mt-0.5">by ${escapeHtml(book.author.name)}</p>
      <div class="flex items-center justify-between mt-2">
        <span class="font-bold text-amber-400">${fmt(book.price)}</span>
        <span class="star text-xs">★ ${book.avg_rating.toFixed(1)}</span>
      </div>
      <p class="text-[11px] text-neutral-500 mt-1">Delivery in ${book.tentative_delivery_days} days</p>
    </a>
  `;
}

/* ---------- views ---------- */

async function viewHome(params) {
  app.innerHTML = `<p class="text-neutral-500">Loading catalogue…</p>`;

  const [categories, authors] = await Promise.all([
    Api.get("/categories"),
    Api.get("/authors"),
  ]);

  const search = params.get("q") || "";
  const category = params.get("category") || "";
  const sort = params.get("sort") || "relevance";

  const qs = new URLSearchParams();
  if (search) qs.set("search", search);
  if (category) qs.set("category", category);
  qs.set("sort_by", sort);
  qs.set("page_size", "24");

  const [books, bestsellers] = await Promise.all([
    Api.get(`/books?${qs.toString()}`),
    Api.get("/books/bestsellers?limit=4"),
  ]);

  app.innerHTML = `
    <div class="grid grid-cols-1 md:grid-cols-[180px_1fr] gap-6">
      <aside class="space-y-1">
        <h3 class="text-xs uppercase tracking-wide text-neutral-500 mb-2">Categories</h3>
        <a href="#/?${category ? "" : ""}" data-cat="" class="cat-link block text-sm px-2 py-1 rounded ${!category ? "bg-amber-400 text-neutral-900 font-semibold" : "hover:bg-neutral-800"}">All</a>
        ${categories
          .map(
            (c) => `<a href="#" data-cat="${escapeHtml(c.slug)}" class="cat-link block text-sm px-2 py-1 rounded ${category === c.slug ? "bg-amber-400 text-neutral-900 font-semibold" : "hover:bg-neutral-800"}">${escapeHtml(c.name)}</a>`
          )
          .join("")}
      </aside>

      <section>
        ${
          !search && !category
            ? `
          <div class="mb-6">
            <h2 class="text-lg font-bold mb-3">Bestsellers this Month</h2>
            <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
              ${bestsellers.map(bookCard).join("")}
            </div>
          </div>
        `
            : ""
        }

        <div class="flex items-center justify-between mb-3 flex-wrap gap-2">
          <h2 class="text-lg font-bold">${search ? `Results for "${escapeHtml(search)}"` : category ? "Category" : "All Books"} <span class="text-neutral-500 text-sm font-normal">(${books.total})</span></h2>
          <select id="sortSelect" class="bg-neutral-900 border border-neutral-700 rounded px-2 py-1 text-sm">
            <option value="relevance" ${sort === "relevance" ? "selected" : ""}>Relevance</option>
            <option value="price_asc" ${sort === "price_asc" ? "selected" : ""}>Price: Low to High</option>
            <option value="price_desc" ${sort === "price_desc" ? "selected" : ""}>Price: High to Low</option>
            <option value="rating" ${sort === "rating" ? "selected" : ""}>Rating</option>
          </select>
        </div>

        ${
          books.items.length === 0
            ? `<p class="text-neutral-500">No books found.</p>`
            : `<div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">${books.items.map(bookCard).join("")}</div>`
        }
      </section>
    </div>
  `;

  document.querySelectorAll(".cat-link").forEach((link) => {
    link.addEventListener("click", (e) => {
      e.preventDefault();
      const cat = link.dataset.cat;
      const p = new URLSearchParams();
      if (cat) p.set("category", cat);
      navigate(`/?${p.toString()}`);
    });
  });

  document.getElementById("sortSelect").addEventListener("change", (e) => {
    const p = new URLSearchParams(params);
    p.set("sort", e.target.value);
    navigate(`/?${p.toString()}`);
  });
}

async function viewBookDetail(id) {
  app.innerHTML = `<p class="text-neutral-500">Loading…</p>`;

  const [book, related, reviews] = await Promise.all([
    Api.get(`/books/${id}`),
    Api.get(`/books/${id}/related?limit=4`),
    Api.get(`/books/${id}/reviews`),
  ]);

  app.innerHTML = `
    <div class="grid grid-cols-1 md:grid-cols-[260px_1fr] gap-8">
      <div class="book-cover text-base">${escapeHtml(book.title)}</div>

      <div>
        <h1 class="text-2xl font-bold">${escapeHtml(book.title)}</h1>
        <p class="text-neutral-400 mt-1">by ${escapeHtml(book.author.name)}</p>
        <p class="text-sm text-neutral-500 mt-3">${escapeHtml(book.description || "")}</p>

        <div class="flex items-center gap-4 mt-4">
          <span class="text-2xl font-bold text-amber-400">${fmt(book.price)}</span>
          <span class="star">★ ${book.avg_rating.toFixed(1)}</span>
          <span class="text-sm text-neutral-500">${book.sells_count} sold</span>
        </div>
        <p class="text-sm text-neutral-500 mt-1">Format: ${escapeHtml(book.format)} · Language: ${escapeHtml(book.language)}</p>
        <p class="text-sm text-neutral-500">Delivery by ${book.tentative_delivery_days} days from order</p>

        <div class="flex gap-3 mt-5">
          <button id="addCartBtn" class="bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold px-5 py-2 rounded-lg transition">Add to Cart</button>
          <button id="wishlistBtn" class="border border-neutral-700 hover:border-amber-400 px-5 py-2 rounded-lg transition">♡ Wishlist</button>
        </div>

        <div class="mt-8">
          <h3 class="font-semibold mb-2">Reviews (${reviews.length})</h3>
          <div class="space-y-2 mb-4">
            ${
              reviews.length === 0
                ? `<p class="text-sm text-neutral-500">No reviews yet.</p>`
                : reviews
                    .map(
                      (r) => `
                  <div class="bg-neutral-900 border border-neutral-800 rounded-lg p-3">
                    <div class="flex items-center justify-between">
                      <span class="font-medium text-sm">${escapeHtml(r.reviewer_name)}</span>
                      <span class="star text-xs">${"★".repeat(r.rating)}${"☆".repeat(5 - r.rating)}</span>
                    </div>
                    ${r.comment ? `<p class="text-sm text-neutral-400 mt-1">${escapeHtml(r.comment)}</p>` : ""}
                  </div>
                `
                    )
                    .join("")
            }
          </div>
          <form id="reviewForm" class="flex gap-2 flex-wrap items-center">
            <select id="reviewRating" class="bg-neutral-900 border border-neutral-700 rounded px-2 py-1 text-sm">
              ${[5, 4, 3, 2, 1].map((n) => `<option value="${n}">${n} ★</option>`).join("")}
            </select>
            <input id="reviewComment" placeholder="Leave your review" class="flex-1 min-w-[160px] bg-neutral-900 border border-neutral-700 rounded px-3 py-1.5 text-sm" />
            <button class="bg-neutral-800 hover:bg-neutral-700 px-4 py-1.5 rounded text-sm transition">Submit</button>
          </form>
        </div>
      </div>
    </div>

    ${
      related.length
        ? `
      <div class="mt-10">
        <h2 class="text-lg font-bold mb-3">Related Reads</h2>
        <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">${related.map(bookCard).join("")}</div>
      </div>
    `
        : ""
    }
  `;

  document.getElementById("addCartBtn").addEventListener("click", async () => {
    if (!requireAuth()) return;
    try {
      await Api.post("/cart", { book_id: book.id, quantity: 1 });
      toast("Added to cart", "success");
      refreshHeader();
    } catch (err) {
      toast(err.message, "error");
    }
  });

  document.getElementById("wishlistBtn").addEventListener("click", async () => {
    if (!requireAuth()) return;
    try {
      await Api.post("/wishlist", { book_id: book.id });
      toast("Added to wishlist", "success");
    } catch (err) {
      toast(err.message, "error");
    }
  });

  document.getElementById("reviewForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!requireAuth()) return;
    const rating = Number(document.getElementById("reviewRating").value);
    const comment = document.getElementById("reviewComment").value;
    try {
      await Api.post(`/books/${id}/reviews`, { rating, comment: comment || null });
      toast("Review submitted", "success");
      viewBookDetail(id);
    } catch (err) {
      toast(err.message, "error");
    }
  });
}

async function viewCart() {
  if (!requireAuth()) return;
  app.innerHTML = `<p class="text-neutral-500">Loading cart…</p>`;

  const cart = await Api.get("/cart");

  if (cart.items.length === 0) {
    app.innerHTML = `
      <div class="text-center py-20">
        <p class="text-neutral-400 mb-4">Your cart is empty.</p>
        <a href="#/" class="text-amber-400 hover:underline">Browse books →</a>
      </div>
    `;
    return;
  }

  app.innerHTML = `
    <h1 class="text-xl font-bold mb-4">Shopping Cart</h1>
    <div class="space-y-3 mb-6">
      ${cart.items
        .map(
          (item) => `
        <div class="flex items-center gap-4 bg-neutral-900 border border-neutral-800 rounded-lg p-3" data-item-id="${item.id}">
          <div class="book-cover w-16 h-24 text-[10px] shrink-0">${escapeHtml(item.book.title)}</div>
          <div class="flex-1 min-w-0">
            <a href="#/book/${item.book.id}" class="font-medium hover:text-amber-400 transition line-clamp-1">${escapeHtml(item.book.title)}</a>
            <p class="text-sm text-neutral-500">by ${escapeHtml(item.book.author.name)}</p>
            <p class="text-amber-400 font-semibold mt-1">${fmt(item.book.price)}</p>
          </div>
          <div class="flex items-center gap-2">
            <button class="qty-btn w-7 h-7 rounded bg-neutral-800 hover:bg-neutral-700" data-delta="-1">−</button>
            <span class="w-6 text-center">${item.quantity}</span>
            <button class="qty-btn w-7 h-7 rounded bg-neutral-800 hover:bg-neutral-700" data-delta="1">+</button>
          </div>
          <button class="remove-btn text-red-400 hover:text-red-300 text-sm ml-2">Remove</button>
        </div>
      `
        )
        .join("")}
    </div>
    <div class="flex items-center justify-between border-t border-neutral-800 pt-4">
      <span class="text-lg">Subtotal: <span class="font-bold text-amber-400">${fmt(cart.subtotal)}</span></span>
      <button id="checkoutBtn" class="bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold px-6 py-2 rounded-lg transition">Proceed to Checkout</button>
    </div>
  `;

  document.querySelectorAll(".qty-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const row = btn.closest("[data-item-id]");
      const itemId = row.dataset.itemId;
      const currentQty = Number(row.querySelector("span.w-6").textContent);
      const newQty = currentQty + Number(btn.dataset.delta);
      try {
        await Api.put(`/cart/${itemId}`, { quantity: newQty });
        viewCart();
        refreshHeader();
      } catch (err) {
        toast(err.message, "error");
      }
    });
  });

  document.querySelectorAll(".remove-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const itemId = btn.closest("[data-item-id]").dataset.itemId;
      try {
        await Api.del(`/cart/${itemId}`);
        toast("Removed from cart", "info");
        viewCart();
        refreshHeader();
      } catch (err) {
        toast(err.message, "error");
      }
    });
  });

  document.getElementById("checkoutBtn").addEventListener("click", () => navigate("/checkout"));
}

async function viewCheckout() {
  if (!requireAuth()) return;
  app.innerHTML = `<p class="text-neutral-500">Loading checkout…</p>`;

  const [cart, addresses, wallet] = await Promise.all([
    Api.get("/cart"),
    Api.get("/addresses"),
    Api.get("/wallet"),
  ]);

  if (cart.items.length === 0) {
    app.innerHTML = `<p class="text-neutral-400">Your cart is empty. <a href="#/" class="text-amber-400 hover:underline">Go shopping</a></p>`;
    return;
  }

  app.innerHTML = `
    <h1 class="text-xl font-bold mb-5">Checkout</h1>
    <div class="grid grid-cols-1 lg:grid-cols-[1fr_320px] gap-8">
      <div>
        <h2 class="font-semibold mb-3">Delivery Address</h2>
        <div id="addressList" class="space-y-2 mb-4">
          ${
            addresses.length === 0
              ? `<p class="text-sm text-neutral-500">No saved addresses yet — add one below.</p>`
              : addresses
                  .map(
                    (a, idx) => `
              <label class="flex items-start gap-3 bg-neutral-900 border border-neutral-800 rounded-lg p-3 cursor-pointer has-[:checked]:border-amber-400">
                <input type="radio" name="address" value="${a.id}" class="mt-1" ${idx === 0 ? "checked" : ""} />
                <span class="text-sm">
                  <b>${escapeHtml(a.first_name)} ${escapeHtml(a.last_name)}</b><br/>
                  ${escapeHtml(a.line1)}${a.line2 ? ", " + escapeHtml(a.line2) : ""}, ${escapeHtml(a.city)}, ${escapeHtml(a.state)} ${escapeHtml(a.pin)}<br/>
                  Phone: ${escapeHtml(a.phone)}
                </span>
              </label>
            `
                  )
                  .join("")
          }
        </div>

        <details class="mb-6">
          <summary class="text-sm text-amber-400 cursor-pointer">+ Add a new address</summary>
          <form id="addressForm" class="grid grid-cols-2 gap-2 mt-3">
            <input required name="first_name" placeholder="First Name" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="last_name" placeholder="Last Name" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="line1" placeholder="Address" class="col-span-2 bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input name="line2" placeholder="Address Line 2" class="col-span-2 bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="city" placeholder="City" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="pin" placeholder="Pin" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="state" placeholder="State" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <input required name="phone" placeholder="Phone Number" class="bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
            <button class="col-span-2 bg-neutral-800 hover:bg-neutral-700 rounded px-3 py-2 text-sm transition">Save Address</button>
          </form>
        </details>

        <h2 class="font-semibold mb-2">Order Items</h2>
        <div class="space-y-2">
          ${cart.items
            .map(
              (item) => `
            <div class="flex justify-between text-sm bg-neutral-900 border border-neutral-800 rounded-lg p-3">
              <span>${escapeHtml(item.book.title)} × ${item.quantity}</span>
              <span class="text-amber-400">${fmt(item.book.price * item.quantity)}</span>
            </div>
          `
            )
            .join("")}
        </div>
      </div>

      <div class="bg-neutral-900 border border-neutral-800 rounded-xl p-5 h-fit">
        <h2 class="font-semibold mb-3">Order Summary</h2>
        <div class="flex justify-between text-sm mb-2"><span>Subtotal</span><span>${fmt(cart.subtotal)}</span></div>

        <label class="block text-sm text-neutral-400 mb-1 mt-3">Redeem Gift Points (balance: ${wallet.gift_points})</label>
        <input id="giftPointsInput" type="number" min="0" max="${wallet.gift_points}" value="0"
          class="w-full bg-neutral-800 border border-neutral-700 rounded px-3 py-1.5 text-sm mb-3" />

        <label class="block text-sm text-neutral-400 mb-1">Coupon Code</label>
        <input id="couponInput" placeholder="Apply coupon" class="w-full bg-neutral-800 border border-neutral-700 rounded px-3 py-1.5 text-sm mb-4" />

        <button id="placeOrderBtn" class="w-full bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold py-2.5 rounded-lg transition">Place Order</button>
      </div>
    </div>
  `;

  document.getElementById("addressForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const payload = Object.fromEntries(fd.entries());
    try {
      await Api.post("/addresses", payload);
      toast("Address saved", "success");
      viewCheckout();
    } catch (err) {
      toast(err.message, "error");
    }
  });

  document.getElementById("placeOrderBtn").addEventListener("click", async () => {
    const selected = document.querySelector('input[name="address"]:checked');
    if (!selected) {
      toast("Please add or select a delivery address", "error");
      return;
    }
    const giftPoints = Number(document.getElementById("giftPointsInput").value || 0);
    const coupon = document.getElementById("couponInput").value.trim();

    try {
      const order = await Api.post("/orders", {
        address_id: Number(selected.value),
        gift_points_to_redeem: giftPoints,
        coupon_code: coupon || null,
      });
      toast("Order placed!", "success");
      refreshHeader();
      navigate(`/payment/${order.id}`);
    } catch (err) {
      toast(err.message, "error");
    }
  });
}

async function viewPayment(orderId) {
  if (!requireAuth()) return;
  app.innerHTML = `<p class="text-neutral-500">Loading…</p>`;

  const order = await Api.get(`/orders/${orderId}`);

  if (order.status === "CONFIRMED") {
    navigate(`/order-success/${orderId}`);
    return;
  }

  app.innerHTML = `
    <div class="max-w-md mx-auto">
      <h1 class="text-xl font-bold mb-1">Complete Payment</h1>
      <p class="text-neutral-400 mb-5">Payable Amount: <span class="text-amber-400 font-bold">${fmt(order.grand_total)}</span></p>

      <div class="bg-neutral-900 border border-neutral-800 rounded-xl p-5">
        <div class="flex gap-2 mb-4 flex-wrap">
          ${["credit_card", "debit_card", "upi", "wallet"]
            .map(
              (m, i) => `
            <button type="button" data-method="${m}" class="method-btn px-3 py-1.5 rounded-lg text-sm border ${i === 0 ? "border-amber-400 bg-amber-400/10" : "border-neutral-700"}">${m.replace("_", " ").toUpperCase()}</button>
          `
            )
            .join("")}
        </div>
        <input type="hidden" id="selectedMethod" value="credit_card" />
        <p class="text-xs text-neutral-500 mb-4">This is a simulated payment gateway for demo purposes — any details are accepted.</p>
        <button id="payBtn" class="w-full bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold py-2.5 rounded-lg transition">Pay Now</button>
      </div>
    </div>
  `;

  document.querySelectorAll(".method-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".method-btn").forEach((b) => b.classList.remove("border-amber-400", "bg-amber-400/10"));
      btn.classList.add("border-amber-400", "bg-amber-400/10");
      document.getElementById("selectedMethod").value = btn.dataset.method;
    });
  });

  document.getElementById("payBtn").addEventListener("click", async () => {
    const method = document.getElementById("selectedMethod").value;
    try {
      await Api.post(`/payments/${orderId}/initiate`, { method });
      toast("Payment successful!", "success");
      navigate(`/order-success/${orderId}`);
    } catch (err) {
      toast(err.message, "error");
    }
  });
}

async function viewOrderSuccess(orderId) {
  if (!requireAuth()) return;
  const order = await Api.get(`/orders/${orderId}`);

  app.innerHTML = `
    <div class="max-w-md mx-auto text-center py-10">
      <div class="text-5xl mb-4">✅</div>
      <h1 class="text-xl font-bold mb-1">Your purchase was successful</h1>
      <p class="text-neutral-400 mb-6">Order #${order.id} · ${fmt(order.grand_total)}</p>
      <div class="space-y-2 text-left mb-6">
        ${order.items
          .map(
            (item) => `
          <div class="flex justify-between text-sm bg-neutral-900 border border-neutral-800 rounded-lg p-3">
            <span>${escapeHtml(item.book.title)} × ${item.quantity}</span>
            <span class="text-amber-400">${fmt(item.price_at_purchase * item.quantity)}</span>
          </div>
        `
          )
          .join("")}
      </div>
      <a href="#/" class="inline-block bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold px-6 py-2.5 rounded-lg transition">Continue Shopping</a>
    </div>
  `;
}

async function viewOrders() {
  if (!requireAuth()) return;
  app.innerHTML = `<p class="text-neutral-500">Loading orders…</p>`;

  const orders = await Api.get("/orders");

  if (orders.length === 0) {
    app.innerHTML = `<p class="text-neutral-400">No orders yet. <a href="#/" class="text-amber-400 hover:underline">Start shopping</a></p>`;
    return;
  }

  const statusColor = {
    PLACED: "text-blue-400",
    CONFIRMED: "text-emerald-400",
    CANCELLED: "text-red-400",
  };

  app.innerHTML = `
    <h1 class="text-xl font-bold mb-4">My Orders</h1>
    <div class="space-y-3">
      ${orders
        .map((o) => {
          const cancellable = o.status !== "CANCELLED" && new Date(o.cancel_window_expires_at + "Z") > new Date();
          return `
          <div class="bg-neutral-900 border border-neutral-800 rounded-xl p-4" data-order-id="${o.id}">
            <div class="flex justify-between items-start flex-wrap gap-2">
              <div>
                <p class="font-semibold">Order #${o.id} <span class="${statusColor[o.status] || ""} text-xs font-normal ml-2">${o.status}</span></p>
                <p class="text-xs text-neutral-500">Placed ${new Date(o.placed_at + "Z").toLocaleString()}</p>
              </div>
              <span class="font-bold text-amber-400">${fmt(o.grand_total)}</span>
            </div>
            <div class="mt-3 space-y-1">
              ${o.items
                .map((item) => `<p class="text-sm text-neutral-400">${escapeHtml(item.book.title)} × ${item.quantity}</p>`)
                .join("")}
            </div>
            <div class="flex gap-2 mt-3">
              <button class="buy-again-btn text-sm px-3 py-1.5 rounded bg-neutral-800 hover:bg-neutral-700 transition">Buy It Again</button>
              ${
                cancellable
                  ? `<button class="cancel-order-btn text-sm px-3 py-1.5 rounded border border-red-500 text-red-400 hover:bg-red-500/10 transition">Cancel Order</button>`
                  : ""
              }
            </div>
          </div>
        `;
        })
        .join("")}
    </div>
  `;

  document.querySelectorAll(".buy-again-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const orderId = btn.closest("[data-order-id]").dataset.orderId;
      try {
        await Api.post(`/orders/${orderId}/buy-again`);
        toast("Items added back to cart", "success");
        refreshHeader();
      } catch (err) {
        toast(err.message, "error");
      }
    });
  });

  document.querySelectorAll(".cancel-order-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const orderId = btn.closest("[data-order-id]").dataset.orderId;
      try {
        await Api.post(`/orders/${orderId}/cancel`);
        toast("Order cancelled", "success");
        refreshHeader();
        viewOrders();
      } catch (err) {
        toast(err.message, "error");
      }
    });
  });
}

async function viewWishlist() {
  if (!requireAuth()) return;
  app.innerHTML = `<p class="text-neutral-500">Loading wishlist…</p>`;

  const items = await Api.get("/wishlist");

  if (items.length === 0) {
    app.innerHTML = `<p class="text-neutral-400">Your wishlist is empty. <a href="#/" class="text-amber-400 hover:underline">Browse books</a></p>`;
    return;
  }

  app.innerHTML = `
    <h1 class="text-xl font-bold mb-4">My Wishlist</h1>
    <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      ${items
        .map(
          (w) => `
        <div class="relative">
          ${bookCard(w.book)}
          <button data-wishlist-id="${w.id}" class="remove-wishlist-btn absolute top-2 right-2 bg-neutral-900/80 hover:bg-red-500/80 text-xs rounded-full w-6 h-6">✕</button>
        </div>
      `
        )
        .join("")}
    </div>
  `;

  document.querySelectorAll(".remove-wishlist-btn").forEach((btn) => {
    btn.addEventListener("click", async (e) => {
      e.preventDefault();
      try {
        await Api.del(`/wishlist/${btn.dataset.wishlistId}`);
        toast("Removed from wishlist", "info");
        viewWishlist();
      } catch (err) {
        toast(err.message, "error");
      }
    });
  });
}

function viewLogin() {
  app.innerHTML = `
    <div class="max-w-sm mx-auto">
      <div class="flex border-b border-neutral-800 mb-6">
        <button id="tabLogin" class="flex-1 py-2 font-semibold border-b-2 border-amber-400">Login</button>
        <button id="tabRegister" class="flex-1 py-2 font-semibold text-neutral-500 border-b-2 border-transparent">Register</button>
      </div>

      <form id="loginForm" class="space-y-3">
        <input required type="email" name="email" placeholder="Email" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <input required type="password" name="password" placeholder="Password" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <button class="w-full bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold py-2.5 rounded-lg transition">Log In</button>
        <p class="text-xs text-neutral-500 text-center">Demo account: demo@bookworm.com / Demo@1234</p>
      </form>

      <form id="registerForm" class="space-y-3 hidden">
        <input required name="name" placeholder="Full Name" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <input required type="email" name="email" placeholder="Email" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <input name="phone" placeholder="Phone (optional)" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <input required type="password" name="password" placeholder="Password" class="w-full bg-neutral-900 border border-neutral-700 rounded px-3 py-2 text-sm" />
        <button class="w-full bg-amber-400 hover:bg-amber-300 text-neutral-900 font-semibold py-2.5 rounded-lg transition">Create Account</button>
      </form>
    </div>
  `;

  const loginForm = document.getElementById("loginForm");
  const registerForm = document.getElementById("registerForm");
  const tabLogin = document.getElementById("tabLogin");
  const tabRegister = document.getElementById("tabRegister");

  function showTab(which) {
    const isLogin = which === "login";
    loginForm.classList.toggle("hidden", !isLogin);
    registerForm.classList.toggle("hidden", isLogin);
    tabLogin.classList.toggle("border-amber-400", isLogin);
    tabLogin.classList.toggle("text-neutral-500", !isLogin);
    tabRegister.classList.toggle("border-amber-400", !isLogin);
    tabRegister.classList.toggle("text-neutral-500", isLogin);
  }
  tabLogin.addEventListener("click", () => showTab("login"));
  tabRegister.addEventListener("click", () => showTab("register"));

  async function handleAuthSuccess(data) {
    Auth.setToken(data.access_token);
    Auth.setUser(data.user);
    toast(`Welcome, ${data.user.name}!`, "success");
    await refreshHeader();
    navigate("/");
  }

  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    try {
      const data = await Api.post("/auth/login", {
        email: fd.get("email"),
        password: fd.get("password"),
      });
      await handleAuthSuccess(data);
    } catch (err) {
      toast(err.message, "error");
    }
  });

  registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    try {
      const data = await Api.post("/auth/register", {
        name: fd.get("name"),
        email: fd.get("email"),
        phone: fd.get("phone") || null,
        password: fd.get("password"),
      });
      await handleAuthSuccess(data);
    } catch (err) {
      toast(err.message, "error");
    }
  });
}

/* ---------- router ---------- */

function parseHash() {
  const hash = location.hash.slice(1) || "/";
  const [path, queryStr] = hash.split("?");
  return { path: path || "/", params: new URLSearchParams(queryStr || "") };
}

async function router() {
  const { path, params } = parseHash();

  try {
    if (path === "/" ) return await viewHome(params);
    if (path === "/login") return viewLogin();
    if (path === "/cart") return await viewCart();
    if (path === "/checkout") return await viewCheckout();
    if (path === "/orders") return await viewOrders();
    if (path === "/wishlist") return await viewWishlist();

    let m;
    if ((m = path.match(/^\/book\/(\d+)$/))) return await viewBookDetail(m[1]);
    if ((m = path.match(/^\/payment\/(\d+)$/))) return await viewPayment(m[1]);
    if ((m = path.match(/^\/order-success\/(\d+)$/))) return await viewOrderSuccess(m[1]);

    app.innerHTML = `<p class="text-neutral-500">Page not found. <a href="#/" class="text-amber-400 hover:underline">Go home</a></p>`;
  } catch (err) {
    console.error(err);
    app.innerHTML = `<p class="text-red-400">Something went wrong: ${escapeHtml(err.message)}</p>`;
  }
}

function navigate(path) {
  location.hash = `#${path}`;
}

document.getElementById("searchForm").addEventListener("submit", (e) => {
  e.preventDefault();
  const q = document.getElementById("searchInput").value.trim();
  const p = new URLSearchParams();
  if (q) p.set("q", q);
  navigate(`/?${p.toString()}`);
});

window.addEventListener("hashchange", router);
window.addEventListener("DOMContentLoaded", async () => {
  await refreshHeader();
  router();
});
