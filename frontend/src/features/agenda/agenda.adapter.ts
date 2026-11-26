/** Intervalo del propio turno o slot. `serviceId` se ignora a propósito (AS-1). */
export interface Interval {
  startAt?: string;
  endAt?: string;
  startLocal?: string;
  endLocal?: string;
  serviceId?: string;
}

const MINUTE_MS = 60_000;
const DAY_MINUTES = 24 * 60;

function instantMillis(value: string | undefined): number {
  if (!value) return Number.NaN;
  const millis = Date.parse(value);
  return Number.isNaN(millis) ? Number.NaN : millis;
}

function localMinutes(value: string | undefined): number {
  if (!value) return Number.NaN;
  const match = /(\d{1,2}):(\d{2})(?::\d{2})?$/.exec(value);
  if (!match) return Number.NaN;
  const hours = Number(match[1]);
  const minutes = Number(match[2]);
  if (hours > 23 || minutes > 59) return Number.NaN;
  return hours * 60 + minutes;
}

/** Duración calculada del intervalo; nunca se deriva de una prestación. */
export function durationMinutes(interval: Interval): number {
  const fromInstant = instantMillis(interval.startAt);
  const toInstant = instantMillis(interval.endAt);
  let minutes = Math.round((toInstant - fromInstant) / MINUTE_MS);

  if (!Number.isFinite(minutes) || minutes <= 0) {
    const fromLocal = localMinutes(interval.startLocal);
    const toLocal = localMinutes(interval.endLocal);
    minutes = toLocal - fromLocal;
    if (minutes < 0 && Number.isFinite(minutes)) minutes += DAY_MINUTES;
  }

  return Number.isFinite(minutes) && minutes > 0 ? minutes : 0;
}

export function appointmentDuration(appointment: Interval): number {
  return durationMinutes(appointment);
}

export function slotDuration(slot: Interval): number {
  return durationMinutes(slot);
}

export const DEFAULT_TIME_ZONE = 'America/Argentina/Buenos_Aires';

export interface DateRange {
  /** Instante ISO-8601 enviado como `from`. */
  from: string;
  /** Instante ISO-8601 enviado como `to` (23:59 local). */
  to: string;
  /** Fecha local de inicio, usada para agrupar los días de la semana. */
  fromLocalDate: string;
}

interface LocalParts {
  year: number;
  month: number;
  day: number;
  hour: number;
  minute: number;
}

function parseLocalDateTime(value: string): LocalParts {
  const match = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})$/.exec(value);
  if (!match) throw new Error('Fecha local inválida; se espera yyyy-MM-ddTHH:mm');
  return {
    year: Number(match[1]),
    month: Number(match[2]),
    day: Number(match[3]),
    hour: Number(match[4]),
    minute: Number(match[5]),
  };
}

function asUtcMillis(parts: LocalParts): number {
  return Date.UTC(parts.year, parts.month - 1, parts.day, parts.hour, parts.minute);
}

const zoneFormatters = new Map<string, Intl.DateTimeFormat>();

function zonedParts(instant: Date, timeZone: string): LocalParts {
  let formatter = zoneFormatters.get(timeZone);
  if (!formatter) {
    formatter = new Intl.DateTimeFormat('en-US', {
      timeZone,
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      hourCycle: 'h23',
    });
    zoneFormatters.set(timeZone, formatter);
  }
  const values: Record<string, number> = {};
  for (const part of formatter.formatToParts(instant)) {
    if (part.type !== 'literal') values[part.type] = Number(part.value);
  }
  return {
    year: values.year ?? 0,
    month: values.month ?? 0,
    day: values.day ?? 0,
    hour: values.hour ?? 0,
    minute: values.minute ?? 0,
  };
}

/**
 * Interpreta `yyyy-MM-ddTHH:mm` como hora local de la clínica y devuelve un
 * instant ISO-8601. Nunca usa `new Date(textoLocal)`, que lo trataría como UTC.
 */
export function localDateTimeToInstant(value: string, timeZone: string = DEFAULT_TIME_ZONE): string {
  const target = asUtcMillis(parseLocalDateTime(value));
  let candidate = target;
  // Segunda pasada para resolver el offset en bordes de cambio de horario.
  for (let attempt = 0; attempt < 2; attempt += 1) {
    const shown = asUtcMillis(zonedParts(new Date(candidate), timeZone));
    const next = target - (shown - candidate);
    if (next === candidate) break;
    candidate = next;
  }
  return new Date(candidate).toISOString();
}

function pad2(value: number): string {
  return String(value).padStart(2, '0');
}

export function todayLocalDate(timeZone: string = DEFAULT_TIME_ZONE): string {
  const parts = zonedParts(new Date(), timeZone);
  return `${parts.year}-${pad2(parts.month)}-${pad2(parts.day)}`;
}

export function shiftLocalDate(localDate: string, days: number): string {
  const { year, month, day } = parseLocalDateTime(`${localDate}T00:00`);
  return new Date(Date.UTC(year, month - 1, day + days)).toISOString().slice(0, 10);
}

export function mondayOf(localDate: string): string {
  const { year, month, day } = parseLocalDateTime(`${localDate}T00:00`);
  const weekday = new Date(Date.UTC(year, month - 1, day)).getUTCDay();
  return shiftLocalDate(localDate, weekday === 0 ? -6 : 1 - weekday);
}

export function weekDays(mondayLocal: string): string[] {
  return Array.from({ length: 7 }, (_, index) => shiftLocalDate(mondayLocal, index));
}

export function formatLocalDate(localDate: string, timeZone: string = DEFAULT_TIME_ZONE): string {
  const instant = new Date(localDateTimeToInstant(`${localDate}T12:00`, timeZone));
  return new Intl.DateTimeFormat('es-AR', {
    timeZone,
    weekday: 'short',
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  }).format(instant);
}

export function rangeForDay(localDate: string, timeZone: string = DEFAULT_TIME_ZONE): DateRange {
  return {
    from: localDateTimeToInstant(`${localDate}T00:00`, timeZone),
    to: localDateTimeToInstant(`${localDate}T23:59`, timeZone),
    fromLocalDate: localDate,
  };
}

export function rangeForWeek(mondayLocal: string, timeZone: string = DEFAULT_TIME_ZONE): DateRange {
  const sunday = shiftLocalDate(mondayLocal, 6);
  return {
    from: localDateTimeToInstant(`${mondayLocal}T00:00`, timeZone),
    to: localDateTimeToInstant(`${sunday}T23:59`, timeZone),
    fromLocalDate: mondayLocal,
  };
}

export interface AgendaQueryFilters {
  professionalId?: string;
  chairId?: string;
  durationMinutes?: number;
}

/** Mismo constructor para `agenda` y `availability`; omite parámetros vacíos. */
export function buildQuery(path: string, range: DateRange, filters: AgendaQueryFilters): string {
  const params = new URLSearchParams({ from: range.from, to: range.to });
  if (filters.professionalId) params.set('professionalId', filters.professionalId);
  if (filters.chairId) params.set('chairId', filters.chairId);
  if (filters.durationMinutes !== undefined) {
    params.set('durationMinutes', String(filters.durationMinutes));
  }
  return `${path}?${params.toString()}`;
}
