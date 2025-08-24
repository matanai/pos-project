import React from 'react';
import { styles as s } from '../lib/styles';
import { money } from '../lib/money';

export default function ProductsGrid({ products, onAdd }) {
  return (
    <div style={s.productsGrid}>
      {products.map((p) => (
        <div key={p.id} style={s.card}>
          {p.photoUrl && (
            <img
              src={p.photoUrl}
              alt={p.name}
              style={{
                width: '100%',
                height: 120,
                objectFit: 'cover',
                borderRadius: 12,
                marginBottom: 8,
              }}
            />
          )}
          <div style={{ fontWeight: 700 }}>{p.name}</div>
          <div style={{ opacity: 0.85, margin: '6px 0', fontWeight: 600 }}>
            {money(p.price)}
          </div>
          <div
            style={{
              fontSize: 12,
              color: '#6b7280',
              fontFamily:
                'ui-monospace, SFMono-Regular, Menlo, Consolas, monospace',
            }}
          >
            {p.barcode}
          </div>
          <button
            onClick={() => onAdd(p)}
            style={{ ...s.secondary, marginTop: 8 }}
            className="no-print"
          >
            Add
          </button>
        </div>
      ))}
    </div>
  );
}
