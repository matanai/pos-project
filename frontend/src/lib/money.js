export const fmt2 = (n) => Number(n || 0).toFixed(2);
export const money = (n) => `€${fmt2(n)}`;

export function splitVat(gross, vatRate) {
  const vatComponent = vatRate > 0 ? gross * (vatRate / (1 + vatRate)) : 0;
  const net = gross - vatComponent;
  return { net, vatComponent };
}
