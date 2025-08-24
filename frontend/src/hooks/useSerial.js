import { useCallback, useState } from 'react';

export function useSerial(onCode) {
  const [serialState, setSerialState] = useState({
    connected: false,
    port: null,
    info: '',
  });

  const describePort = (port) => {
    try {
      const i = port.getInfo?.();
      if (!i) return 'Serial connected';
      const v = i.usbVendorId ? '0x' + i.usbVendorId.toString(16) : '';
      const p = i.usbProductId ? '0x' + i.usbProductId.toString(16) : '';
      return `USB ${v}/${p}`;
    } catch {
      return 'Serial connected';
    }
  };

  const readSerial = async (port) => {
    const reader = port.readable.getReader();
    const decoder = new TextDecoder();
    let buf = '';
    try {
      for (;;) {
        const { value, done } = await reader.read();
        if (done) break;
        if (!value) continue;
        buf += decoder.decode(value);
        let parts = buf.split(/\r?\n/);
        buf = parts.pop();
        for (const line of parts) {
          const code = line.trim();
          if (code) onCode(code);
        }
      }
    } catch (e) {
      console.warn('Serial read error:', e);
    } finally {
      reader.releaseLock();
      try {
        await port.close();
      } catch {}
      setSerialState({ connected: false, port: null, info: '' });
    }
  };

  const connectSerial = useCallback(async () => {
    if (!('serial' in navigator)) {
      alert('WebSerial not supported in this browser.');
      return;
    }
    try {
      const port = await navigator.serial.requestPort();
      await port.open({ baudRate: 9600 });
      setSerialState({ connected: true, port, info: describePort(port) });
      readSerial(port);
    } catch (e) {
      console.warn('Serial connect error:', e);
    }
  }, []);

  const disconnectSerial = useCallback(async () => {
    const port = serialState.port;
    if (port) {
      try {
        await port.close();
      } catch {}
    }
    setSerialState({ connected: false, port: null, info: '' });
  }, [serialState.port]);

  return { serialState, connectSerial, disconnectSerial };
}
