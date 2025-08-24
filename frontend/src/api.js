const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
const TERMINAL_ID = 'T-001';

const baseHeaders = {
  'Content-Type': 'application/json',
  'X-Terminal-Id': TERMINAL_ID,
};

function idemKey() {
  if (
    typeof crypto !== 'undefined' &&
    typeof crypto.randomUUID === 'function'
  ) {
    return crypto.randomUUID();
  }
  return `${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

async function request(path, { method = 'GET', headers = {}, body } = {}) {
  const r = await fetch(`${API}${path}`, {
    method,
    headers: { ...baseHeaders, ...headers },
    body: body == null ? undefined : JSON.stringify(body),
  });

  const txt = await r.text().catch(() => null);
  let data = null;
  try {
    data = txt ? JSON.parse(txt) : null;
  } catch {
    data = txt;
  }

  if (!r.ok) {
    const msg =
      (data && (data.detail || data.title || data.message)) ||
      (typeof data === 'string' && data) ||
      `${r.status} ${r.statusText}`;
    throw new Error(msg);
  }
  return data;
}

const enc = encodeURIComponent;

// products
export const getProducts = () => request('/products');

// scanning
export const scan = (code) => request(`/scan?code=${enc(code)}`);

// cart
export const getCart = () => request('/cart');

export const addItem = (productId, quantity = 1) =>
  request('/cart/items', { method: 'POST', body: { productId, quantity } });

export const setQty = (productId, quantity) =>
  request(`/cart/items/${enc(productId)}`, {
    method: 'PATCH',
    body: { quantity },
  });

export const removeItem = (productId) =>
  request(`/cart/items/${enc(productId)}`, { method: 'DELETE' });

export const clearCart = () => request('/cart', { method: 'DELETE' });

export const checkout = (payment) =>
  request('/checkout', {
    method: 'POST',
    headers: { 'X-Idempotency-Key': idemKey() },
    body: { payment },
  });

export const getPaymentMethods = () => request('/payments/methods'); // -> [{ code, displayName, available }]
