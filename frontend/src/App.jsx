import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  getProducts,
  addItem as apiAddItem,
  getCart,
  setQty,
  removeItem,
  clearCart,
  checkout,
  scan,
} from './api';
import { styles as s } from './lib/styles';
import { money } from './lib/money';
import { printReceipt } from './lib/receipt';
import CameraScanner from './components/CameraScanner';
import ReceiptModal from './components/ReceiptModal';
import ProductsGrid from './components/ProductsGrid';
import CartList from './components/CartList';
import ScannerControls from './components/ScannerControls';
import CheckoutPanel from './components/CheckoutPanel';
import { usePaymentMethods } from './hooks/usePaymentMethods';
import { useSerial } from './hooks/useSerial';

// --- Store / receipt config ---
const STORE = {
  name: 'Simple POS',
  address: 'Torikatu 29, 20100 Joensuu',
  phone: '+029 170 0860',
  vatNumber: 'FI12345678',
  logoDataUrl: '',
};
const VAT_RATE = 0.24;
const RECEIPT_BASE_URL = '';

export default function App() {
  const [checkingOut, setCheckingOut] = useState(false);
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState({ items: [], total: 0 });
  const [scanCode, setScanCode] = useState('');
  const [payMethod, setPayMethod] = useState('CASH');
  const [amountPaid, setAmountPaid] = useState('');
  const [showReceipt, setShowReceipt] = useState(false);
  const [lastOrder, setLastOrder] = useState(null);
  const [scannerSource, setScannerSource] = useState('keyboard');
  const [showCamera, setShowCamera] = useState(false);
  const scanRef = useRef(null);
  const lastItem = useMemo(
    () => (cart.items || [])[(cart.items || []).length - 1]?.product,
    [cart]
  );

  useEffect(() => {
    getProducts().then(setProducts);
    refreshCart();
  }, []);

  const refreshCart = () => getCart().then(setCart);

  // payment methods
  const { methods, lastRefresh: lastMethodsRefresh } =
    usePaymentMethods(payMethod);

  useEffect(() => {
    if (!methods.length) {
      return;
    }

    const current = methods.find((m) => m.code === payMethod);

    if (current && current.available !== false) {
      return;
    }

    const preferred =
      methods.find((m) => m.code === 'CASH' && m.available) ||
      methods.find((m) => m.available);

    if (preferred) {
      setPayMethod(preferred.code);
    }
  }, [methods, payMethod]);

  // serial scanner
  const { serialState, connectSerial, disconnectSerial } = useSerial((code) =>
    handleScannedCode(code)
  );

  // scan helpers
  const beep = () => {
    try {
      const ctx = new (window.AudioContext || window.webkitAudioContext)();
      const o = ctx.createOscillator();
      const g = ctx.createGain();
      o.type = 'square';
      o.frequency.value = 650;
      o.connect(g);
      g.connect(ctx.destination);
      g.gain.setValueAtTime(0.05, ctx.currentTime);
      o.start();
      o.stop(ctx.currentTime + 0.07);
    } catch (_) {}
  };

  const focusScan = () => scanRef.current?.focus();

  const handleScannedCode = async (code) => {
    if (!code) return;
    try {
      const p = await scan(code);
      await apiAddItem(p.id, 1);
      await refreshCart();
      beep();
    } catch {
      beep();
      alert('Code not found');
    } finally {
      focusScan();
    }
  };

  // cart actions
  const add = async (p) => {
    await apiAddItem(p.id, 1);
    await refreshCart();
    focusScan();
  };

  const inc = async (p) => {
    const line = cart.items.find((i) => i.product.id === p.id);
    await setQty(p.id, (line?.quantity || 0) + 1);
    await refreshCart();
  };

  const dec = async (p) => {
    const line = cart.items.find((i) => i.product.id === p.id);
    const q = Math.max(0, (line?.quantity || 0) - 1);
    if (q === 0) await removeItem(p.id);
    else await setQty(p.id, q);
    await refreshCart();
  };

  const doScan = async (e) => {
    e?.preventDefault?.();
    if (!scanCode) return;
    const code = scanCode.trim();
    setScanCode('');
    await handleScannedCode(code);
  };

  const [autoTotalForNonCash, setAutoTotalForNonCash] = useState(true);

  const isCash = payMethod === 'CASH';

  const doCheckout = async () => {
    if (checkingOut) {
      return;
    }

    setCheckingOut(true);

    const m = (methods || []).find((x) => x.code === payMethod);

    if (m && m.available === false) {
      alert(
        `${m.displayName || payMethod} is currently unavailable. Please choose another method.`
      );
      setCheckingOut(false);
      return;
    }

    const total = cart.total || 0;

    const paid = isCash ? parseFloat(amountPaid || 0) : total;

    if (isCash && paid < total) {
      alert(
        `Cash received (${money(paid)}) is less than total (${money(total)}).`
      );
      return;
    }
    try {
      const order = await checkout({
        method: payMethod,
        amountPaid: paid,
        externalRef: '',
      });
      setLastOrder(order);
      setShowReceipt(true);
      setAmountPaid('');
      setPayMethod('CASH');
      await refreshCart();
      focusScan();
    } catch (e) {
      alert(
        `Checkout failed: ${e?.message || 'method unavailable or network error'}`
      );
    } finally {
      setCheckingOut(false);
    }
  };

  // availability banner
  const methodOptions = methods?.length
    ? methods
    : [
        { code: 'CASH', displayName: 'Cash', available: true },
        { code: 'CARD', displayName: 'Card', available: true },
        { code: 'MOBILE', displayName: 'Mobile', available: true },
      ];

  const isUp = (code) => {
    const m = methodOptions.find((x) => x.code === code);
    return m ? m.available !== false : true;
  };

  const cashUp = isUp('CASH');
  const cardUp = isUp('CARD');
  const mobileUp = isUp('MOBILE');

  let availabilityMessage = null;

  if (!(cashUp && cardUp && mobileUp)) {
    if (!cashUp && !cardUp && !mobileUp) availabilityMessage = 'No payments';
    else if (cashUp && cardUp && !mobileUp)
      availabilityMessage = 'Cash and card only';
    else if (cashUp && !cardUp && !mobileUp) availabilityMessage = 'Cash only';
    else if (!cashUp && cardUp && !mobileUp) availabilityMessage = 'Card only';
    else if (!cashUp && !cardUp && mobileUp)
      availabilityMessage = 'Mobile only';
    else if (!cashUp && cardUp && mobileUp)
      availabilityMessage = 'Card and mobile only';
    else if (cashUp && !cardUp && mobileUp)
      availabilityMessage = 'Cash and mobile only';
  }

  return (
    <div style={s.shell}>
      {/* LEFT: products + scanner source */}
      <div style={s.leftWrap}>
        <h1 style={s.h1}>Simple POS</h1>

        <div style={s.sectionHeader}>Products</div>
        <form
          onSubmit={doScan}
          style={{ display: 'flex', gap: 8, marginBottom: 8 }}
        >
          <input
            id="scan-input"
            ref={scanRef}
            placeholder={`Scan code…${lastItem ? ' (last: ' + lastItem.name + ')' : ''}`}
            value={scanCode}
            onChange={(e) => setScanCode(e.target.value)}
            style={s.input}
          />
          <button type="submit" style={s.primary} className="no-print">
            Add by Scan ⏎
          </button>
        </form>

        <div style={{ fontSize: 12, color: '#6b7280', marginBottom: 6 }}>
          Scanner source: {scannerSource === 'keyboard' && 'Keyboard'}
          {scannerSource === 'serial' &&
            (serialState.connected
              ? 'Serial (connected)'
              : 'Serial (not connected)')}
          {scannerSource === 'camera' && 'Camera'}
        </div>

        <ScannerControls
          scannerSource={scannerSource}
          setScannerSource={setScannerSource}
          serialState={serialState}
          connectSerial={connectSerial}
          disconnectSerial={disconnectSerial}
          openCamera={() => setShowCamera(true)}
        />

        <ProductsGrid products={products} onAdd={add} />
      </div>

      {/* RIGHT: Cart + payments */}
      <aside style={s.rightCol}>
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginBottom: 8,
          }}
        >
          <div style={{ fontSize: 22, fontWeight: 900 }}>Cart</div>
          <div style={{ fontWeight: 700 }}>
            Total: <span style={s.total}>{money(cart.total || 0)}</span>
          </div>
        </div>
        <div style={s.dividerH} />
        <CartList items={cart.items} onInc={inc} onDec={dec} />
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            marginTop: 12,
            fontWeight: 800,
          }}
        >
          <span>Subtotal</span>
          <span style={{ fontVariantNumeric: 'tabular-nums' }}>
            {money(cart.total || 0)}
          </span>
        </div>

        <CheckoutPanel
          cart={cart}
          payMethod={payMethod}
          setPayMethod={setPayMethod}
          amountPaid={amountPaid}
          setAmountPaid={setAmountPaid}
          methods={methods}
          lastMethodsRefresh={lastMethodsRefresh}
          autoTotalForNonCash={autoTotalForNonCash}
          setAutoTotalForNonCash={setAutoTotalForNonCash}
          doCheckout={doCheckout}
          onClear={() => {
            if (confirm('Clear cart?')) clearCart().then(refreshCart);
          }}
          availabilityMessage={availabilityMessage}
          checkingOut={checkingOut}
        />
      </aside>

      {/* Modals */}
      <ReceiptModal
        open={showReceipt}
        order={lastOrder}
        onClose={() => {
          setShowReceipt(false);
          setLastOrder(null);
        }}
        onPrint={printReceipt}
        store={STORE}
        vatRate={VAT_RATE}
        receiptBaseUrl={RECEIPT_BASE_URL}
      />
      {showCamera && scannerSource === 'camera' && (
        <CameraScanner
          onCode={(c) => handleScannedCode(c)}
          onClose={() => setShowCamera(false)}
        />
      )}
    </div>
  );
}
