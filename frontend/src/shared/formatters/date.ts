const formatter = new Intl.DateTimeFormat('es-AR', {
  timeZone: 'America/Argentina/Buenos_Aires',
  weekday: 'short',
  day: 'numeric',
  month: 'short',
  hour: '2-digit',
  minute: '2-digit',
});

export function formatDate(iso: string): string {
  const d = new Date(iso);
  const parts = formatter.formatToParts(d);
  const get = (type: string): string => parts.find((p) => p.type === type)?.value ?? '';
  const wd = get('weekday').toLowerCase().replace('.', '');
  const day = get('day');
  const month = get('month').toLowerCase();
  const hour = get('hour');
  const minute = get('minute');
  return `${wd} ${day} ${month}, ${hour}:${minute}`;
}
