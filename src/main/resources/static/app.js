/* =============================================
   GB "BIKERS" PITSHOP — FRONTEND JAVASCRIPT
   Now wired to the real Spring Boot + MySQL backend.
   All data (products, auth, orders, bookings, contact
   messages) is fetched from / persisted through the
   REST API at API_BASE below.
   ============================================= */

/* ===== API CONFIG ===== */
// Same-origin by default because the frontend is served
// by the same Spring Boot app (src/main/resources/static).
const API_BASE = '/api';

let PRODUCTS = [];               // loaded from GET /api/products
let cart = JSON.parse(localStorage.getItem('gb_cart') || '[]');
let currentUser = JSON.parse(localStorage.getItem('gb_user') || 'null'); // { id, name, email, role }
let authToken = localStorage.getItem('gb_token') || null;
let activeFilter = 'all';
let bookingService = '';

/* ===== API HELPER ===== */
async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (authToken) headers['Authorization'] = `Bearer ${authToken}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const isJson = res.headers.get('content-type')?.includes('application/json');
  const body = isJson ? await res.json().catch(() => null) : null;

  if (!res.ok) {
    const msg = (body && (body.message || (body.fieldErrors && Object.values(body.fieldErrors)[0])))
      || `Request failed (${res.status})`;
    throw new Error(msg);
  }
  return body;
}

/* ===== NAVIGATION ===== */
function goTo(page) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));

  const target = document.getElementById(page);
  if (target) target.classList.add('active');

  const navLink = document.querySelector(`.nav-link[data-page="${page}"]`);
  if (navLink) navLink.classList.add('active');

  window.scrollTo({ top: 0, behavior: 'smooth' });
  document.getElementById('mobileMenu').classList.remove('open');
}

document.querySelectorAll('.nav-link, .mob-link').forEach(link => {
  link.addEventListener('click', (e) => {
    e.preventDefault();
    goTo(link.dataset.page);
  });
});

document.querySelector('.nav-logo').addEventListener('click', () => goTo('home'));

document.getElementById('hamburger').addEventListener('click', () => {
  document.getElementById('mobileMenu').classList.toggle('open');
});

window.addEventListener('scroll', () => {
  const nav = document.getElementById('navbar');
  nav.classList.toggle('scrolled', window.scrollY > 20);
});

/* ===== PRODUCTS ===== */
async function loadProducts() {
  const grid = document.getElementById('productsGrid');
  grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;padding:60px;color:var(--gray);font-family:var(--font-cond);letter-spacing:3px;">LOADING PRODUCTS…</div>`;
  try {
    PRODUCTS = await api('/products');
  } catch (err) {
    grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;padding:60px;color:var(--gray);font-family:var(--font-cond);letter-spacing:2px;">
      COULDN'T REACH THE SERVER<br><span style="font-size:0.8rem;">${err.message}</span>
    </div>`;
    return;
  }
  renderProducts();
}

function renderProducts(filter = activeFilter, search = document.getElementById('productSearch')?.value || '') {
  const grid = document.getElementById('productsGrid');
  let filtered = PRODUCTS.filter(p => {
    const matchFilter = filter === 'all' || p.category === filter;
    const matchSearch = !search ||
      p.name.toLowerCase().includes(search.toLowerCase()) ||
      p.brand.toLowerCase().includes(search.toLowerCase());
    return matchFilter && matchSearch;
  });

  if (filtered.length === 0) {
    grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;padding:60px;color:var(--gray);font-family:var(--font-cond);letter-spacing:3px;font-size:1.1rem;">NO PRODUCTS FOUND</div>`;
    return;
  }

  grid.innerHTML = filtered.map((p, i) => `
    <div class="product-card" style="animation-delay:${i * 0.06}s">
      <div class="product-img">
        ${p.badge ? `<div class="product-badge badge-${p.badge}">${p.badge.toUpperCase()}</div>` : ''}
        ${p.imageUrl
          ? `<img src="${p.imageUrl}" alt="${p.name}" loading="lazy" style="width:100%; height:100%; object-fit:cover;" onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
             <div class="product-img-fallback" style="display:none; width:100%; height:100%; align-items:center; justify-content:center; font-size:3.5rem;">${p.emoji || '🏍️'}</div>`
          : `<div class="product-img-fallback" style="display:flex; width:100%; height:100%; align-items:center; justify-content:center; font-size:3.5rem;">${p.emoji || '🏍️'}</div>`
        }
      </div>
      <div class="product-info">
        <div class="product-category">${p.category.toUpperCase()}</div>
        <div class="product-name">${p.name}</div>
        <div class="product-brand">by ${p.brand}</div>
        <div class="product-footer">
          <div class="product-price">
            ${p.originalPrice ? `<span class="original">₹${Number(p.originalPrice).toLocaleString()}</span>` : ''}
            ₹${Number(p.price).toLocaleString()}
          </div>
        </div>
        <div class="product-actions">
          <button class="add-cart-btn" onclick="addToCart(${p.id})" ${p.inStock ? '' : 'disabled'}>${p.inStock ? 'ADD +' : 'OUT OF STOCK'}</button>
          <button class="pay-btn" onclick="openPayment(${p.id})" ${p.inStock ? '' : 'disabled'}>PAY NOW</button>
        </div>
      </div>
    </div>
  `).join('');
}

/* Filter buttons */
document.querySelectorAll('.filter-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    activeFilter = btn.dataset.filter;
    renderProducts(activeFilter, document.getElementById('productSearch').value);
  });
});

document.getElementById('productSearch').addEventListener('input', e => {
  renderProducts(activeFilter, e.target.value);
});

/* ===== CART (kept client-side until checkout, then sent to backend) ===== */
function addToCart(productId) {
  const product = PRODUCTS.find(p => p.id === productId);
  if (!product) return;

  const existing = cart.find(c => c.id === productId);
  if (existing) {
    existing.qty = (existing.qty || 1) + 1;
  } else {
    cart.push({ ...product, qty: 1 });
  }

  saveCart();
  updateCartUI();
  showToast(`${product.name} added to cart!`);
}

function removeFromCart(productId) {
  cart = cart.filter(c => c.id !== productId);
  saveCart();
  updateCartUI();
  renderCartItems();
}

function saveCart() {
  localStorage.setItem('gb_cart', JSON.stringify(cart));
}

function updateCartUI() {
  const total = cart.reduce((s, c) => s + (c.qty || 1), 0);
  document.getElementById('cartCount').textContent = total;
  renderCartItems();
}

function renderCartItems() {
  const itemsEl = document.getElementById('cartItems');
  const totalEl = document.getElementById('cartTotal');

  if (cart.length === 0) {
    itemsEl.innerHTML = `<div style="text-align:center;padding:40px;color:var(--gray);font-family:var(--font-cond);letter-spacing:2px;">CART IS EMPTY</div>`;
    totalEl.textContent = '₹0';
    return;
  }

  itemsEl.innerHTML = cart.map(item => `
    <div class="cart-item">
      <div class="cart-item-icon" style="overflow:hidden;border-radius:4px;background:var(--dark3);display:flex;align-items:center;justify-content:center;font-size:1.5rem;">
        ${item.imageUrl
          ? `<img src="${item.imageUrl}" alt="${item.name}" style="width:100%;height:100%;object-fit:cover;" onerror="this.style.display='none'; this.parentElement.textContent='${item.emoji || '🏍️'}';">`
          : (item.emoji || '🏍️')}
      </div>
      <div class="cart-item-info">
        <div class="cart-item-name">${item.name}</div>
        <div class="cart-item-price">₹${Number(item.price).toLocaleString()} × ${item.qty}</div>
      </div>
      <button class="cart-item-remove" onclick="removeFromCart(${item.id})">✕</button>
    </div>
  `).join('');

  const grandTotal = cart.reduce((s, c) => s + (c.price * (c.qty || 1)), 0);
  totalEl.textContent = `₹${grandTotal.toLocaleString()}`;
}

function toggleCart() {
  const sidebar = document.getElementById('cartSidebar');
  const overlay = document.getElementById('cartOverlay');
  sidebar.classList.toggle('open');
  overlay.classList.toggle('show');
  if (sidebar.classList.contains('open')) renderCartItems();
}

document.getElementById('cartBtn').addEventListener('click', () => {
  goTo('products');
  setTimeout(toggleCart, 100);
});

/* ===== SERVICES BOOKING (persisted via POST /api/bookings) ===== */
function bookService(serviceName) {
  bookingService = serviceName;
  document.getElementById('modalTitle').textContent = `BOOK: ${serviceName.toUpperCase()}`;
  document.getElementById('bookingModal').classList.remove('hidden');
  document.getElementById('modalOverlay').classList.remove('hidden');
}

function closeBooking() {
  document.getElementById('bookingModal').classList.add('hidden');
  document.getElementById('modalOverlay').classList.add('hidden');
}

async function submitBooking() {
  const name  = document.getElementById('bookName').value.trim();
  const phone = document.getElementById('bookPhone').value.trim();
  const bike  = document.getElementById('bookBike').value.trim();
  const date  = document.getElementById('bookDate').value;
  const notes = document.getElementById('bookNotes').value.trim();

  if (!name || !phone || !bike || !date) {
    showToast('Please fill all required fields!');
    return;
  }

  try {
    await api('/bookings', {
      method: 'POST',
      body: JSON.stringify({
        customerName: name,
        phone,
        bikeModel: bike,
        serviceType: bookingService,
        bookingDate: date,
        notes
      })
    });
    closeBooking();
    showToast(`✅ ${bookingService} booked for ${date}! We'll call you soon.`);
    ['bookName','bookPhone','bookBike','bookDate','bookNotes'].forEach(id => {
      document.getElementById(id).value = '';
    });
  } catch (err) {
    showToast(err.message);
  }
}

/* ===== CONTACT FORM (persisted via POST /api/contact) ===== */
async function submitContact(e) {
  e.preventDefault();
  const form = e.target;
  const successEl = document.getElementById('formSuccess');

  try {
    await api('/contact', {
      method: 'POST',
      body: JSON.stringify({
        name: document.getElementById('cName').value.trim(),
        phone: document.getElementById('cPhone').value.trim(),
        email: document.getElementById('cEmail').value.trim(),
        subject: document.getElementById('cSubject').value,
        message: document.getElementById('cMessage').value.trim()
      })
    });
    successEl.classList.remove('hidden');
    form.reset();
    setTimeout(() => successEl.classList.add('hidden'), 5000);
    showToast('Message sent successfully!');
  } catch (err) {
    showToast(err.message || 'Could not send message');
  }
}

/* ===== LOGIN / AUTH (JWT via POST /api/auth/login|register) ===== */
document.getElementById('loginBtn').addEventListener('click', () => {
  document.getElementById('loginModal').classList.remove('hidden');
  document.getElementById('loginOverlay').classList.remove('hidden');
  switchToLogin();
});

function closeLogin() {
  document.getElementById('loginModal').classList.add('hidden');
  document.getElementById('loginOverlay').classList.add('hidden');
}

function switchToLogin() {
  document.getElementById('loginTitle').textContent = 'RIDER LOGIN';
  document.getElementById('loginFormDiv').classList.remove('hidden');
  document.getElementById('registerFormDiv').classList.add('hidden');
  document.getElementById('loginError').classList.add('hidden');
}

function switchToRegister() {
  document.getElementById('loginTitle').textContent = 'CREATE ACCOUNT';
  document.getElementById('loginFormDiv').classList.add('hidden');
  document.getElementById('registerFormDiv').classList.remove('hidden');
  document.getElementById('loginError').classList.add('hidden');
}

async function doLogin() {
  const user = document.getElementById('loginUser').value.trim();
  const pass = document.getElementById('loginPass').value;

  if (!user || !pass) {
    showError('loginError', 'Please enter username and password.');
    return;
  }

  try {
    const res = await api('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ usernameOrEmail: user, password: pass })
    });
    applyAuth(res);
    closeLogin();
    showToast(`Welcome back, ${res.name}! 🏍️`);
  } catch (err) {
    showError('loginError', err.message || 'Invalid credentials.');
  }
}

async function doRegister() {
  const name  = document.getElementById('regName').value.trim();
  const email = document.getElementById('regEmail').value.trim();
  const phone = document.getElementById('regPhone').value.trim();
  const pass  = document.getElementById('regPass').value;

  if (!name || !email || !phone || !pass) {
    showToast('Please fill all fields!');
    return;
  }

  try {
    const res = await api('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, phone, password: pass })
    });
    applyAuth(res);
    closeLogin();
    showToast(`Account created! Welcome, ${name}! 🎉`);
  } catch (err) {
    showToast(err.message || 'Could not create account');
  }
}

function applyAuth(res) {
  authToken = res.token;
  currentUser = { id: res.id, name: res.name, email: res.email, role: res.role };
  localStorage.setItem('gb_token', authToken);
  localStorage.setItem('gb_user', JSON.stringify(currentUser));
  updateAuthUI();
}

function showError(id, msg) {
  const el = document.getElementById(id);
  el.classList.remove('hidden');
  el.textContent = msg;
}

function updateAuthUI() {
  if (currentUser) {
    document.getElementById('loginBtn').classList.add('hidden');
    document.getElementById('logoutBtn').classList.remove('hidden');
  } else {
    document.getElementById('loginBtn').classList.remove('hidden');
    document.getElementById('logoutBtn').classList.add('hidden');
  }
}

/* ===== LOGOUT ===== */
document.getElementById('logoutBtn').addEventListener('click', () => {
  document.getElementById('logoutUserName').textContent = currentUser
    ? currentUser.name.toUpperCase() : '';
  document.getElementById('logoutOverlay').classList.remove('hidden');
});

function closeLogout() {
  document.getElementById('logoutOverlay').classList.add('hidden');
  currentUser = null;
  authToken = null;
  localStorage.removeItem('gb_user');
  localStorage.removeItem('gb_token');
  updateAuthUI();
  goTo('home');
}

/* ===== TOAST ===== */
function showToast(msg) {
  const toast = document.getElementById('toast');
  toast.textContent = msg;
  toast.classList.add('show');
  setTimeout(() => toast.classList.remove('show'), 3000);
}

/* ===== PAYMENT / CHECKOUT (persisted via POST /api/orders) ===== */
let paymentContext = null; // { type: 'product'|'cart', items: [...], amount }

function openPayment(productId) {
  if (!currentUser) {
    showToast('Please login first to place an order.');
    document.getElementById('loginBtn').click();
    return;
  }
  const product = PRODUCTS.find(p => p.id === productId);
  if (!product) return;
  paymentContext = { type: 'product', items: [{ ...product, qty: 1 }], amount: product.price };
  showPaymentModal();
}

function openCheckoutPayment() {
  if (cart.length === 0) {
    showToast('Your cart is empty!');
    return;
  }
  if (!currentUser) {
    showToast('Please login first to place an order.');
    document.getElementById('loginBtn').click();
    return;
  }
  const amount = cart.reduce((s, c) => s + (c.price * (c.qty || 1)), 0);
  paymentContext = { type: 'cart', items: cart.map(c => ({ ...c })), amount };
  const sidebar = document.getElementById('cartSidebar');
  if (sidebar.classList.contains('open')) toggleCart();
  showPaymentModal();
}

function showPaymentModal() {
  resetPaymentSteps();

  const itemsHtml = paymentContext.items.map(it => `
    <div class="pay-summary-item">
      <span>${it.name}${it.qty > 1 ? ` × ${it.qty}` : ''}</span>
      <span>₹${(it.price * (it.qty || 1)).toLocaleString()}</span>
    </div>
  `).join('');

  document.getElementById('paySummary').innerHTML = itemsHtml + `
    <div class="pay-summary-total">
      <span>TOTAL PAYABLE</span>
      <span>₹${paymentContext.amount.toLocaleString()}</span>
    </div>
  `;
  document.getElementById('payConfirmBtn').textContent = `PAY ₹${paymentContext.amount.toLocaleString()}`;

  document.getElementById('paymentModal').classList.remove('hidden');
  document.getElementById('paymentOverlay').classList.remove('hidden');
}

function resetPaymentSteps() {
  document.getElementById('paySelectStep').classList.remove('hidden');
  document.getElementById('payProcessingStep').classList.add('hidden');
  document.getElementById('paySuccessStep').classList.add('hidden');
  selectPayMethod('upi');
  document.getElementById('upiId').value = '';
  document.getElementById('cardNumber').value = '';
  document.getElementById('cardExpiry').value = '';
  document.getElementById('cardCvv').value = '';
}

function closePayment() {
  document.getElementById('paymentModal').classList.add('hidden');
  document.getElementById('paymentOverlay').classList.add('hidden');
  paymentContext = null;
}

document.querySelectorAll('#payMethods .pay-method-card').forEach(card => {
  card.addEventListener('click', () => selectPayMethod(card.dataset.method));
});

function selectPayMethod(method) {
  document.querySelectorAll('#payMethods .pay-method-card').forEach(c => {
    const active = c.dataset.method === method;
    c.classList.toggle('active', active);
    c.querySelector('input').checked = active;
  });
  document.getElementById('payFieldsUpi').classList.toggle('hidden', method !== 'upi');
  document.getElementById('payFieldsCard').classList.toggle('hidden', method !== 'card');
  document.getElementById('payFieldsCod').classList.toggle('hidden', method !== 'cod');
}

async function processPayment() {
  if (!paymentContext) return;
  const methodInput = document.querySelector('#payMethods input[name="payMethod"]:checked');
  const method = methodInput ? methodInput.value : 'upi';

  let upiId, cardNumber;

  if (method === 'upi') {
    upiId = document.getElementById('upiId').value.trim();
    if (!upiId.includes('@') || upiId.length < 4) {
      showToast('Enter a valid dummy UPI ID, e.g. name@bank');
      return;
    }
  } else if (method === 'card') {
    cardNumber = document.getElementById('cardNumber').value.replace(/\s/g, '');
    const exp = document.getElementById('cardExpiry').value.trim();
    const cvv = document.getElementById('cardCvv').value.trim();
    if (cardNumber.length < 12 || exp.length < 4 || cvv.length < 3) {
      showToast('Enter valid dummy card details to continue');
      return;
    }
  }

  document.getElementById('paySelectStep').classList.add('hidden');
  document.getElementById('payProcessingStep').classList.remove('hidden');

  try {
    const order = await api('/orders', {
      method: 'POST',
      body: JSON.stringify({
        items: paymentContext.items.map(it => ({ productId: it.id, quantity: it.qty || 1 })),
        paymentMethod: method.toUpperCase(),
        upiId,
        cardNumber
      })
    });

    if (paymentContext.type === 'cart') {
      cart = [];
      saveCart();
      updateCartUI();
    }
    // Refresh product stock levels shown on screen
    loadProducts();

    document.getElementById('payProcessingStep').classList.add('hidden');
    document.getElementById('paySuccessStep').classList.remove('hidden');
    document.getElementById('paySuccessDetails').innerHTML = `
      <div class="pay-summary-item"><span>ORDER ID</span><span>${order.orderNumber}</span></div>
      <div class="pay-summary-item"><span>STATUS</span><span>${order.status}</span></div>
      <div class="pay-summary-item"><span>METHOD</span><span>${method.toUpperCase()}</span></div>
      <div class="pay-summary-total"><span>PAID</span><span>₹${Number(order.totalAmount).toLocaleString()}</span></div>
    `;
  } catch (err) {
    document.getElementById('payProcessingStep').classList.add('hidden');
    document.getElementById('paySelectStep').classList.remove('hidden');
    showToast(err.message || 'Payment failed, please try again.');
  }
}

/* ===== INIT ===== */
function init() {
  loadProducts();
  updateCartUI();
  updateAuthUI();
}

init();
