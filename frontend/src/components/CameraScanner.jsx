import React, { useEffect, useRef, useState } from 'react';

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
    width: 520,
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
};

export default function CameraScanner({ onCode, onClose }) {
  const videoRef = useRef(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    let stream;
    let timer;
    let detector;

    (async () => {
      try {
        if ('BarcodeDetector' in window) {
          detector = new window.BarcodeDetector({
            formats: [
              'ean_13',
              'ean_8',
              'code_128',
              'upc_a',
              'upc_e',
              'code_39',
              'qr_code',
            ],
          });
        } else {
          console.warn('BarcodeDetector API not available');
          onClose?.();
          return;
        }

        stream = await navigator.mediaDevices.getUserMedia({
          video: { facingMode: 'environment' },
        });
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
          await videoRef.current.play();
          setReady(true);
        }

        timer = setInterval(async () => {
          if (!videoRef.current || videoRef.current.readyState < 2) return;
          try {
            const codes = await detector.detect(videoRef.current);
            if (codes && codes.length) {
              const val = codes[0].rawValue || codes[0].raw || '';
              if (val) {
                onCode(val.trim());
                onClose?.();
              }
            }
          } catch {}
        }, 250);
      } catch (e) {
        console.warn('CameraScanner error:', e);
        onClose?.();
      }
    })();

    return () => {
      if (timer) clearInterval(timer);
      if (videoRef.current) videoRef.current.pause();
      if (stream) stream.getTracks().forEach((t) => t.stop());
    };
  }, [onCode, onClose]);

  return (
    <div style={modalStyles.backdrop} onClick={onClose} className="no-print">
      <div style={modalStyles.modal} onClick={(e) => e.stopPropagation()}>
        <div style={modalStyles.header}>
          <div style={{ fontWeight: 800 }}>Camera Scanner</div>
          <button onClick={onClose} style={modalStyles.close}>
            ×
          </button>
        </div>
        <div
          style={{ borderRadius: 12, overflow: 'hidden', background: '#000' }}
        >
          <video
            ref={videoRef}
            playsInline
            muted
            style={{ width: '100%', height: 320, objectFit: 'cover' }}
          />
        </div>
        <div style={{ marginTop: 8, fontSize: 12, color: '#6b7280' }}>
          {ready ? 'Point the camera at a barcode…' : 'Starting camera…'}
        </div>
      </div>
    </div>
  );
}
