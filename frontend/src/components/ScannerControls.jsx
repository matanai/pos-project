import React from 'react';
import { styles as s } from '../lib/styles';

export default function ScannerControls({
  scannerSource,
  setScannerSource,
  serialState,
  connectSerial,
  disconnectSerial,
  openCamera,
}) {
  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 12,
        marginBottom: 16,
        flexWrap: 'wrap',
      }}
    >
      <label style={s.badgeWrap}>
        <input
          type="radio"
          name="scanner"
          checked={scannerSource === 'keyboard'}
          onChange={() => setScannerSource('keyboard')}
        />
        <span>Keyboard-wedge</span>
      </label>
      <label style={s.badgeWrap}>
        <input
          type="radio"
          name="scanner"
          checked={scannerSource === 'serial'}
          onChange={() => setScannerSource('serial')}
        />
        <span>WebSerial</span>
      </label>
      {'BarcodeDetector' in window && (
        <label style={s.badgeWrap}>
          <input
            type="radio"
            name="scanner"
            checked={scannerSource === 'camera'}
            onChange={() => setScannerSource('camera')}
          />
          <span>Camera</span>
        </label>
      )}
      {scannerSource === 'serial' && (
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          {!serialState.connected ? (
            <button type="button" onClick={connectSerial} style={s.secondary}>
              Connect serial…
            </button>
          ) : (
            <button
              type="button"
              onClick={disconnectSerial}
              style={s.secondary}
            >
              Disconnect
            </button>
          )}
          <span style={{ fontSize: 12, color: '#6b7280' }}>
            {serialState.connected
              ? `Connected (${serialState.info})`
              : 'Not connected'}
          </span>
        </div>
      )}
      {scannerSource === 'camera' && (
        <button type="button" onClick={openCamera} style={s.secondary}>
          Open camera…
        </button>
      )}
    </div>
  );
}
