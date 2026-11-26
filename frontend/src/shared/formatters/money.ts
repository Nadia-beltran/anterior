const numberFormatter = new Intl.NumberFormat('es-AR', {
  maximumFractionDigits: 0,
});

export function formatMoney(amount: number): string {
  return `ARS ${numberFormatter.format(amount)}`;
}
