import { useEffect, useState } from 'react';
import { getPaymentMethods } from '../api';

export function usePaymentMethods(currentMethod) {
  const [methods, setMethods] = useState([]); // [{code, displayName, available}]
  const [lastRefresh, setLastRefresh] = useState(null);

  useEffect(() => {
    let mounted = true;

    const load = async () => {
      try {
        const list = await getPaymentMethods();
        if (!mounted) return;
        setMethods(list);
        setLastRefresh(new Date());
      } catch (e) {
        console.warn('[payments] availability failed:', e);
      }
    };

    load().then((r) => {
      /* nop */
    });
    const t = setInterval(load, 60_000 + Math.floor(Math.random() * 2000));
    const onFocus = () => load();
    window.addEventListener('focus', onFocus);

    return () => {
      mounted = false;
      clearInterval(t);
      window.removeEventListener('focus', onFocus);
    };
  }, [currentMethod]);

  return { methods, lastRefresh };
}
