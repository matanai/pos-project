import { fmt2 } from './money';
import { escapeHtml } from './escapeHtml';

export function printReceipt(order, { store, vatRate, receiptBaseUrl }) {
  const { id, items = [], total = 0, payment = {}, createdAt } = order || {};
  const paid = Number(payment?.amountPaid || 0);
  const method = payment?.method || 'UNKNOWN';
  const isCash = method === 'CASH';
  const change = isCash ? Math.max(0, paid - total) : 0;
  const vatComponent = vatRate > 0 ? total * (vatRate / (1 + vatRate)) : 0;
  const netAmount = total - vatComponent;
  const when = (createdAt ? new Date(createdAt) : new Date()).toLocaleString();
  const scheme = payment?.scheme || '';
  const tail = payment?.maskedPanTail || '';
  const authCode = payment?.authCode || '';
  const m = (x) => `€${fmt2(x)}`;

  const cardBlock =
    method !== 'CASH' && (scheme || tail || authCode)
      ? `<tr><td colspan="3">Card</td><td class="right">${escapeHtml([scheme, tail && '**** **** **** ' + tail].filter(Boolean).join(' · '))}</td></tr>` +
        (authCode
          ? `<tr><td colspan="3">Auth code</td><td class="right">${escapeHtml(authCode)}</td></tr>`
          : '')
      : '';

  const rows = items
    .map(
      (ci) => `
    <tr>
      <td>${escapeHtml(ci.product?.name || '')}</td>
      <td class="right">${ci.quantity || 0}</td>
      <td class="right">${m(ci.product?.price)}</td>
      <td class="right">${m((ci.product?.price || 0) * (ci.quantity || 0))}</td>
    </tr>
  `
    )
    .join('');

  const cashBlock = isCash
    ? `<tr><td colspan="3">Cash received</td><td class="right">${m(paid)}</td></tr>
       <tr><td colspan="3"><strong>Change</strong></td><td class="right"><strong>${m(change)}</strong></td></tr>`
    : '';

  const qrData = receiptBaseUrl
    ? `${receiptBaseUrl}/${encodeURIComponent(id)}`
    : `ORDER:${id}|TOTAL:${fmt2(total)}|METHOD:${method}`;
  const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=120x120&data=${encodeURIComponent(qrData)}`;

  const brandHtml = store.logoDataUrl
    ? `<img src="${store.logoDataUrl}" alt="logo" style="height:40px;object-fit:contain;"/>`
    : `<div class="brand">${escapeHtml(store.name)}</div>`;

  const storeMetaHtml = `
    <div class="muted">${escapeHtml(store.address || '')}</div>
    <div class="muted">${escapeHtml(store.phone || '')}${store.vatNumber ? ' · VAT: ' + escapeHtml(store.vatNumber) : ''}</div>
  `;

  const html = `<!doctype html>
<html>
<head>
  <meta charset="utf-8" />
  <title>Receipt ${escapeHtml(id || '')}</title>
  <style>
    body { font: 15px/1.35 Inter, system-ui, -apple-system, Segoe UI, Roboto, Arial, sans-serif; margin: 16px; color:#111; }
    .brand { font-weight: 800; font-size: 18px; }
    .muted { color: #555; }
    .hdr { display:flex; align-items:center; justify-content:space-between; gap:12px; }
    table { width: 100%; border-collapse: collapse; margin-top: 10px; }
    th, td { padding: 6px 0; border-bottom: 1px dashed #ddd; }
    th { text-align: left; font-weight: 700; }
    .right { text-align: right; }
    .totals td { border-bottom: none; padding-top: 8px; }
    .qrbox { text-align:right; }
    .foot { margin-top: 10px; }
    @media print { body { margin: 4mm; } }
  </style>
</head>
<body>
  <div class="hdr">
    <div>
      ${brandHtml}
      ${storeMetaHtml}
      <div class="muted">Order: ${escapeHtml(id || '')}</div>
      <div class="muted">${escapeHtml(when)}</div>
    </div>
    <div class="qrbox"><img src="${qrUrl}" alt="QR" /></div>
  </div>
  <table>
    <thead>
      <tr>
        <th>Item</th><th class="right">Qty</th><th class="right">Price</th><th class="right">Total</th>
      </tr>
    </thead>
    <tbody>
      ${rows}
    </tbody>
    <tfoot class="totals">
      <tr><td colspan="3">Net (excl. VAT)</td><td class="right">${m(netAmount)}</td></tr>
      <tr><td colspan="3">VAT ${Math.round(vatRate * 100)}%</td><td class="right">${m(vatComponent)}</td></tr>
      <tr><td colspan="3"><strong>Grand Total</strong></td><td class="right"><strong>${m(total)}</strong></td></tr>
      <tr><td colspan="3">Payment method</td><td class="right">${escapeHtml(method)}</td></tr>
      ${cardBlock}
      ${cashBlock}
    </tfoot>
  </table>
  <div class="foot muted">Thank you for shopping!</div>
  <script>window.onload = () => window.print();</script>
</body>
</html>`;

  const w = window.open('', 'receipt', 'width=420,height=640');
  if (!w) return alert('Allow pop-ups to print receipt.');
  w.document.open();
  w.document.write(html);
  w.document.close();
  w.focus();
}
