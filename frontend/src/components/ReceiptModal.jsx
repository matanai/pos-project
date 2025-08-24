import React from 'react';
import { money } from '../lib/money';

const modalStyles = {
  backdrop: {
    position: 'fixed',
    inset: 0,
    background: 'rgba(0,0,0,0.35)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 50,
  },
  modal: {
    background: '#fff',
    borderRadius: 16,
    width: 480,
    maxWidth: '90vw',
    boxShadow: '0 10px 30px rgba(0,0,0,0.2)',
    padding: 16,
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  close: {
    border: 'none',
    background: 'transparent',
    fontSize: 22,
    lineHeight: 1,
    cursor: 'pointer',
  },
  body: {
    marginTop: 12,
    maxHeight: 300,
    overflowY: 'auto',
    borderTop: '1px solid #eee',
    borderBottom: '1px solid #eee',
  },
  line: {
    display: 'flex',
    justifyContent: 'space-between',
    padding: '8px 0',
    borderBottom: '1px dashed #eee',
  },
  footer: { marginTop: 10 },
  row: { display: 'flex', justifyContent: 'space-between', padding: '4px 0' },
  primary: {
    padding: '10px 16px',
    borderRadius: 10,
    border: '1px solid #111827',
    background: '#111827',
    color: '#fff',
    fontWeight: 800,
  },
  secondary: {
    padding: '10px 16px',
    borderRadius: 10,
    border: '1px solid #d1d5db',
    background: '#fff',
    fontWeight: 700,
  },
};

export default function ReceiptModal({
  open,
  order,
  onClose,
  onPrint,
  store,
  vatRate,
  receiptBaseUrl,
}) {
  if (!open || !order) return null;

  const totalStr = money(order.total);
  const paidStr = money(order.payment?.amountPaid);
  const method = order.payment?.method || 'UNKNOWN';
  const isCash = method === 'CASH';
  const changeStr = isCash
    ? money(Math.max(0, (order.payment?.amountPaid || 0) - (order.total || 0)))
    : null;
  const when = order.createdAt
    ? new Date(order.createdAt).toLocaleString()
    : new Date().toLocaleString();

  return (
    <div style={modalStyles.backdrop} onClick={onClose} className="no-print">
      <div style={modalStyles.modal} onClick={(e) => e.stopPropagation()}>
        <div style={modalStyles.header}>
          <div style={{ fontWeight: 800, fontSize: 18 }}>{store.name}</div>
          <button onClick={onClose} style={modalStyles.close}>
            ×
          </button>
        </div>
        <div style={{ fontSize: 14, color: '#555' }}>
          {store.address}
          <br />
          {store.phone}
          {store.vatNumber ? ` · VAT: ${store.vatNumber}` : ''}
        </div>
        <div style={{ marginTop: 6, fontSize: 14, color: '#555' }}>
          Order: {order.id} · {when}
        </div>

        <div style={modalStyles.body}>
          {(order.items || []).map((ci) => (
            <div key={ci.product?.id} style={modalStyles.line}>
              <div>
                <div style={{ fontWeight: 700 }}>{ci.product?.name}</div>
                <div style={{ fontSize: 12, opacity: 0.6 }}>
                  {money(ci.product?.price)} × {ci.quantity}
                </div>
              </div>
              <div style={{ fontVariantNumeric: 'tabular-nums' }}>
                {money((ci.product?.price || 0) * (ci.quantity || 0))}
              </div>
            </div>
          ))}
        </div>

        <div style={modalStyles.footer}>
          <div style={modalStyles.row}>
            <span>Payment</span>
            <span>{method}</span>
          </div>
          {method !== 'CASH' &&
            (order.payment?.scheme ||
              order.payment?.maskedPanTail ||
              order.payment?.authCode) && (
              <>
                <div style={modalStyles.row}>
                  <span>Card</span>
                  <span>
                    {[
                      order.payment?.scheme,
                      order.payment?.maskedPanTail &&
                        '**** **** **** ' + order.payment?.maskedPanTail,
                    ]
                      .filter(Boolean)
                      .join(' · ')}
                  </span>
                </div>
                {order.payment?.authCode && (
                  <div style={modalStyles.row}>
                    <span>Auth code</span>
                    <span>{order.payment?.authCode}</span>
                  </div>
                )}
              </>
            )}
          {isCash && (
            <div style={modalStyles.row}>
              <span>Cash received</span>
              <span>{paidStr}</span>
            </div>
          )}
          {isCash && (
            <div style={{ ...modalStyles.row, fontWeight: 800 }}>
              <span>Change</span>
              <span>{changeStr}</span>
            </div>
          )}
          <div style={{ ...modalStyles.row, fontWeight: 800, fontSize: 18 }}>
            <span>Total</span>
            <span>{totalStr}</span>
          </div>
        </div>

        <div
          style={{
            display: 'flex',
            gap: 8,
            justifyContent: 'flex-end',
            marginTop: 12,
          }}
        >
          <button onClick={onClose} style={modalStyles.secondary}>
            Close
          </button>
          <button
            onClick={() => onPrint(order, { store, vatRate, receiptBaseUrl })}
            style={modalStyles.primary}
          >
            Print
          </button>
        </div>
      </div>
    </div>
  );
}
