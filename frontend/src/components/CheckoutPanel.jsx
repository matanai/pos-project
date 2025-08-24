import React, { useMemo } from 'react';
import { styles as s } from '../lib/styles';
import { money } from '../lib/money';

const spinnerStyle = {
  width: 18,
  height: 18,
  border: '2px solid rgba(255,255,255,0.4)',
  borderTopColor: '#fff',
  borderRadius: '50%',
  animation: 'spin 1s linear infinite',
};

// Inject keyframes globally (once)
if (
  typeof document !== 'undefined' &&
  !document.getElementById('checkout-spinner-style')
) {
  const style = document.createElement('style');
  style.id = 'checkout-spinner-style';
  style.innerHTML = `
    @keyframes spin {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }
  `;
  document.head.appendChild(style);
}

export default function CheckoutPanel({
  cart,
  payMethod,
  setPayMethod,
  amountPaid,
  setAmountPaid,
  methods,
  lastMethodsRefresh,
  autoTotalForNonCash,
  setAutoTotalForNonCash,
  doCheckout,
  onClear,
  availabilityMessage,
  checkingOut,
}) {
  const isCash = payMethod === 'CASH';
  const quickPays = useMemo(() => {
    const t = Number(cart.total || 0);
    return [t, 10, 20, 50].filter((v, i, a) => a.indexOf(v) === i);
  }, [cart.total]);
  const methodOptions = methods?.length
    ? methods
    : [
        { code: 'CASH', displayName: 'Cash', available: true },
        { code: 'CARD', displayName: 'Card', available: true },
        { code: 'MOBILE', displayName: 'Mobile', available: true },
      ];

  return (
    <div style={{ marginTop: 12, display: 'grid', gap: 8 }}>
      <label
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 8,
          userSelect: 'none',
        }}
        className="no-print"
      >
        <input
          type="checkbox"
          checked={autoTotalForNonCash}
          onChange={(e) => setAutoTotalForNonCash(e.target.checked)}
        />
        <span>Auto-use total for Card/Mobile</span>
      </label>

      <label className="no-print">Payment method:</label>
      <select
        value={payMethod}
        onChange={(e) => {
          const m = e.target.value;
          setPayMethod(m);
          if (m !== 'CASH' && autoTotalForNonCash) setAmountPaid('');
        }}
        style={s.select}
        className="no-print"
      >
        {methodOptions.map((m) => (
          <option key={m.code} value={m.code} disabled={m.available === false}>
            {m.displayName}
            {m.available === false ? ' (unavailable)' : ''}
          </option>
        ))}
      </select>
      <div style={{ fontSize: 12, color: '#6b7280' }} className="no-print">
        {lastMethodsRefresh
          ? `Methods checked: ${lastMethodsRefresh.toLocaleTimeString()}`
          : 'Checking methods…'}
      </div>

      {availabilityMessage && (
        <div
          style={{
            background: '#fff3cd',
            border: '1px solid #ffe58f',
            padding: '8px 12px',
            borderRadius: 10,
          }}
        >
          {availabilityMessage}
        </div>
      )}

      <label className="no-print">Amount paid:</label>
      <div
        style={{
          display: 'flex',
          gap: 8,
          flexWrap: 'wrap',
          alignItems: 'center',
        }}
        className="no-print"
      >
        <input
          type="number"
          step="0.01"
          value={amountPaid}
          onChange={(e) => setAmountPaid(e.target.value)}
          placeholder={money(cart.total || 0)}
          disabled={!isCash}
          style={{
            ...s.input,
            maxWidth: 180,
            ...(isCash
              ? {}
              : {
                  background: '#f3f4f6',
                  color: '#6b7280',
                  cursor: 'not-allowed',
                }),
          }}
          title={isCash ? '' : 'Amount is auto = order total for Card/Mobile'}
        />
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
          {quickPays.map((a) => (
            <button
              key={a}
              type="button"
              onClick={() =>
                setAmountPaid(String(a.toFixed ? a.toFixed(2) : a))
              }
              disabled={!isCash}
              style={{
                ...s.chip,
                opacity: isCash ? 1 : 0.5,
                pointerEvents: isCash ? 'auto' : 'none',
              }}
              className="no-print"
            >
              {`€${Number(a).toFixed(2)}`}
            </button>
          ))}
        </div>
      </div>

      <div
        style={{ display: 'flex', gap: 8, marginTop: 8, flexWrap: 'wrap' }}
        className="no-print"
      >
        <button
          onClick={doCheckout}
          disabled={(cart.total || 0) === 0 || checkingOut}
          style={s.pay}
          title={checkingOut ? 'Processing…' : 'Checkout'}
        >
          {checkingOut ? (
            <span style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span style={spinnerStyle}></span>
              Processing…
            </span>
          ) : (
            'Checkout'
          )}
        </button>
        <button onClick={onClear} style={s.danger}>
          Clear
        </button>
      </div>
    </div>
  );
}
