import React from 'react';
import { styles as s } from '../lib/styles';
import { money } from '../lib/money';

export default function CartList({ items, onInc, onDec }) {
  return (
    <>
      {(items || []).map((ci) => (
        <div key={ci.product.id} style={s.cartRow}>
          <div>
            <div style={{ fontWeight: 700 }}>{ci.product.name}</div>
            <div style={{ fontSize: 12, opacity: 0.6 }}>
              {money(ci.product.price)} each
            </div>
          </div>
          <div
            style={{ display: 'flex', alignItems: 'center', gap: 8 }}
            className="no-print"
          >
            <button onClick={() => onDec(ci.product)} style={s.round}>
              −
            </button>
            <span
              style={{
                minWidth: 32,
                textAlign: 'center',
                fontVariantNumeric: 'tabular-nums',
              }}
            >
              {ci.quantity}
            </span>
            <button onClick={() => onInc(ci.product)} style={s.round}>
              ＋
            </button>
          </div>
          <div
            style={{
              width: 100,
              textAlign: 'right',
              fontVariantNumeric: 'tabular-nums',
            }}
          >
            {money(ci.product.price * ci.quantity)}
          </div>
        </div>
      ))}
    </>
  );
}
