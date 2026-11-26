import './agenda.css';
import { request } from '../../shared/api/http';
import { ProblemDetailError } from '../../shared/api/problem';
import { emptyState, errorState, loadingState } from '../../shared/ui/states';
import {
  appointmentDuration,
  buildQuery,
  formatLocalDate,
  localDateTimeToInstant,
  mondayOf,
  rangeForDay,
  rangeForWeek,
  shiftLocalDate,
  slotDuration,
  todayLocalDate,
  weekDays,
  type DateRange,
} from './agenda.adapter';
import {
  filterCancelled,
  groupByProfessional,
  normalizeStatus,
  parseConflict,
  statusLabel,
  validateCreateForm,
} from './agenda.logic';
import type { AgendaAppointment, AgendaResponse, AvailabilitySlot } from './agenda.types';

type ViewMode = 'day' | 'week';

interface AgendaFilters {
  professionalId: string;
  chairId: string;
  showCancelled: boolean;
  durationMinutes: number;
}

interface AgendaState {
  anchorDate: string;
  mode: ViewMode;
  range: DateRange;
  filters: AgendaFilters;
  agenda: AgendaResponse | null;
  slots: AvailabilitySlot[];
  error: string | null;
  formOpen: boolean;
  formMessage: string;
  dialog: { kind: 'reschedule' | 'cancel'; id: string } | null;
  dialogMessage: string;
}

interface AppointmentView extends AgendaAppointment {
  professionalId: string;
  statusNormalized: string;
  statusText: string;
  duration: number;
}

interface LabeledValue {
  value: string;
  label: string;
}

let state: AgendaState;
let host: HTMLElement | null = null;

function initialState(anchorDate: string): AgendaState {
  return {
    anchorDate,
    mode: 'day',
    range: rangeForDay(anchorDate),
    filters: { professionalId: '', chairId: '', showCancelled: false, durationMinutes: 30 },
    agenda: null,
    slots: [],
    error: null,
    formOpen: false,
    formMessage: '',
    dialog: null,
    dialogMessage: '',
  };
}

function localTime(value: string): string {
  return value.includes('T') ? value.slice(11, 16) : value;
}

function visibleAppointments(): AppointmentView[] {
  if (!state.agenda) return [];
  const all = state.agenda.groups.flatMap((group) =>
    group.appointments.map((appointment) => ({ ...appointment, professionalId: group.professionalId })),
  );
  return filterCancelled(all, state.filters.showCancelled).map((appointment) => ({
    ...appointment,
    statusNormalized: normalizeStatus(appointment.status),
    statusText: statusLabel(appointment.status),
    duration: appointmentDuration(appointment),
  }));
}

function appointmentRow(appointment: AppointmentView): HTMLElement {
  const row = document.createElement('article');
  row.className = 'agenda-row';
  row.dataset.status = appointment.statusNormalized;

  const time = document.createElement('div');
  time.className = 'agenda-row__time';
  time.textContent = `${localTime(appointment.startLocal)} – ${localTime(appointment.endLocal)}`;
  row.appendChild(time);

  const duration = document.createElement('div');
  duration.className = 'agenda-row__duration';
  duration.textContent = `${appointment.duration} min · calculado del turno`;
  row.appendChild(duration);

  const meta = document.createElement('div');
  meta.className = 'agenda-row__meta';
  meta.textContent = `Paciente ${appointment.patientId} · ${appointment.serviceId} · Sillón ${appointment.chairId}`;
  row.appendChild(meta);

  const badge = document.createElement('span');
  badge.className = 'agenda-status';
  badge.dataset.status = appointment.statusNormalized;
  badge.textContent = appointment.statusText;
  row.appendChild(badge);

  const actions = document.createElement('div');
  actions.className = 'agenda-row__actions';
  actions.appendChild(rowAction('Reprogramar', 'reschedule', appointment.id));
  actions.appendChild(rowAction('Cancelar turno', 'cancel', appointment.id));
  row.appendChild(actions);
  return row;
}

function rowAction(label: string, kind: 'reschedule' | 'cancel', id: string): HTMLButtonElement {
  const element = document.createElement('button');
  element.type = 'button';
  element.className = 'agenda__button';
  element.dataset.action = kind;
  element.dataset.id = id;
  element.textContent = label;
  element.addEventListener('click', () => {
    state.dialog = { kind, id };
    state.dialogMessage = '';
    render();
  });
  return element;
}

function slotList(): HTMLElement {
  const aside = document.createElement('aside');
  aside.className = 'agenda__slots';
  aside.setAttribute('aria-label', 'Horarios libres');
  const heading = document.createElement('h2');
  heading.textContent = 'Horarios libres';
  aside.appendChild(heading);
  for (const slot of state.slots) {
    const card = document.createElement('article');
    card.className = 'slot-free';
    card.textContent = `Libre · ${localTime(slot.startLocal)} – ${localTime(slot.endLocal)} · ${slotDuration(slot)} min`;
    aside.appendChild(card);
  }
  return aside;
}

function professionalGroup(professionalId: string, appointments: AppointmentView[]): HTMLElement {
  const section = document.createElement('section');
  section.className = 'pro-group';
  const heading = document.createElement('h2');
  heading.textContent = `Profesional ${professionalId}`;
  section.appendChild(heading);
  for (const appointment of appointments) section.appendChild(appointmentRow(appointment));
  return section;
}

function button(label: string, action: string, active = false): HTMLButtonElement {
  const element = document.createElement('button');
  element.type = 'button';
  element.className = 'agenda__button';
  element.dataset.action = action;
  element.textContent = label;
  element.setAttribute('aria-pressed', String(active));
  element.addEventListener('click', () => {
    void changeView(action);
  });
  return element;
}

function select(id: string, label: string, options: LabeledValue[], selected: string): HTMLElement {
  const wrapper = document.createElement('label');
  wrapper.className = 'agenda__field';
  wrapper.htmlFor = id;
  wrapper.textContent = label;
  const element = document.createElement('select');
  element.id = id;
  const all = document.createElement('option');
  all.value = '';
  all.textContent = 'Todos';
  element.appendChild(all);
  for (const option of options) {
    const item = document.createElement('option');
    item.value = option.value;
    item.textContent = option.label;
    element.appendChild(item);
  }
  element.value = selected;
  element.addEventListener('change', () => {
    if (id === 'agenda-profesional') state.filters.professionalId = element.value;
    if (id === 'agenda-sillon') state.filters.chairId = element.value;
    void applyFilters();
  });
  wrapper.appendChild(element);
  return wrapper;
}

function filterOptions(field: 'professionalId' | 'chairId'): LabeledValue[] {
  const values = new Set<string>();
  for (const appointment of visibleAppointments()) values.add(appointment[field]);
  return [...values].map((value) => ({
    value,
    label: field === 'professionalId' ? `Profesional ${value}` : `Sillón ${value}`,
  }));
}

function textField(id: string, label: string, type = 'text'): HTMLElement {
  const wrapper = document.createElement('label');
  wrapper.className = 'agenda__field';
  wrapper.htmlFor = id;
  wrapper.textContent = label;
  const input = document.createElement('input');
  input.id = id;
  input.type = type;
  wrapper.appendChild(input);
  return wrapper;
}

function dialogButton(label: string, action: string): HTMLButtonElement {
  const element = document.createElement('button');
  element.type = 'button';
  element.className = 'agenda__button';
  element.dataset.action = action;
  element.textContent = label;
  element.addEventListener('click', () => {
    if (action === 'cancel-dialog') {
      state.dialog = null;
      state.dialogMessage = '';
      render();
    }
  });
  return element;
}

function renderDialog(): HTMLElement {
  const dialog = document.createElement('section');
  dialog.className = 'agenda__form';
  dialog.setAttribute('role', 'dialog');
  dialog.setAttribute('aria-label', state.dialog?.kind === 'cancel' ? 'Cancelar turno' : 'Reprogramar turno');
  if (state.dialog?.kind === 'reschedule') {
    dialog.appendChild(textField('reschedule-start', 'Nuevo inicio', 'datetime-local'));
    dialog.appendChild(textField('reschedule-professional', 'Profesional'));
    dialog.appendChild(textField('reschedule-chair', 'Sillón'));
    const submit = dialogButton('Guardar cambios', 'reschedule-submit');
    submit.addEventListener('click', () => {
      void submitReschedule();
    });
    dialog.appendChild(submit);
  } else {
    dialog.appendChild(textField('cancel-reason', 'Motivo de cancelación'));
    const submit = dialogButton('Confirmar cancelación', 'cancel-submit');
    submit.addEventListener('click', () => {
      void submitCancel();
    });
    dialog.appendChild(submit);
  }
  dialog.appendChild(dialogButton('Cerrar', 'cancel-dialog'));
  if (state.dialogMessage) {
    const message = document.createElement('p');
    message.className = 'agenda__form-message';
    message.setAttribute('role', 'alert');
    message.textContent = state.dialogMessage;
    dialog.appendChild(message);
  }
  return dialog;
}

async function submitReschedule(): Promise<void> {
  if (!state.dialog) return;
  const value = (id: string): string => host?.querySelector<HTMLInputElement>(`#${id}`)?.value.trim() ?? '';
  const fields = {
    newStartAt: value('reschedule-start'),
    professionalId: value('reschedule-professional'),
    chairId: value('reschedule-chair'),
  };
  if (!fields.newStartAt || !fields.professionalId || !fields.chairId) {
    state.dialogMessage = 'Nuevo inicio, profesional y sillón son requeridos';
    render();
    return;
  }
  try {
    await request(`/api/appointments/${state.dialog.id}/reschedule`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        ...fields,
        newStartAt: localDateTimeToInstant(fields.newStartAt),
      }),
    });
    state.dialog = null;
    state.dialogMessage = '';
    await load();
  } catch (error) {
    state.dialogMessage = error instanceof ProblemDetailError
      ? parseConflict(error, error.status).message
      : parseConflict(error).message;
    render();
  }
}

async function submitCancel(): Promise<void> {
  if (!state.dialog) return;
  const reason = host?.querySelector<HTMLInputElement>('#cancel-reason')?.value.trim() ?? '';
  if (!reason) {
    state.dialogMessage = 'Motivo de cancelación requerido';
    render();
    return;
  }
  try {
    await request(`/api/appointments/${state.dialog.id}/cancel`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reason }),
    });
    state.dialog = null;
    state.dialogMessage = '';
    await load();
  } catch (error) {
    state.dialogMessage = error instanceof ProblemDetailError
      ? parseConflict(error, error.status).message
      : parseConflict(error).message;
    render();
  }
}

function createForm(): HTMLElement {
  const form = document.createElement('form');
  form.className = 'agenda__form';
  form.setAttribute('aria-label', 'Nuevo turno');
  form.appendChild(textField('create-patient', 'Paciente'));
  form.appendChild(textField('create-service', 'Prestación'));
  form.appendChild(textField('create-professional', 'Profesional'));
  form.appendChild(textField('create-chair', 'Sillón'));
  form.appendChild(textField('create-start', 'Inicio', 'datetime-local'));

  const submit = button('Guardar turno', 'create-submit');
  submit.addEventListener('click', (event) => event.preventDefault());
  form.appendChild(submit);

  if (state.formMessage) {
    const message = document.createElement('p');
    message.className = 'agenda__form-message';
    message.setAttribute('role', 'alert');
    message.textContent = state.formMessage;
    form.appendChild(message);
  }
  form.addEventListener('submit', (event) => {
    event.preventDefault();
    void submitCreate();
  });
  submit.addEventListener('click', () => {
    void submitCreate();
  });
  return form;
}

async function submitCreate(): Promise<void> {
  const value = (id: string): string => host?.querySelector<HTMLInputElement>(`#${id}`)?.value ?? '';
  const values = {
    patientId: value('create-patient').trim(),
    serviceId: value('create-service').trim(),
    professionalId: value('create-professional').trim(),
    chairId: value('create-chair').trim(),
    startAt: value('create-start'),
    durationMinutes: state.filters.durationMinutes,
  };
  const errors = validateCreateForm(values);
  if (errors.length > 0) {
    state.formMessage = errors.join(' · ');
    render();
    return;
  }

  try {
    await request('/api/appointments', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        patientId: values.patientId,
        serviceId: values.serviceId,
        professionalId: values.professionalId,
        chairId: values.chairId,
        startAt: localDateTimeToInstant(values.startAt),
      }),
    });
    state.formOpen = false;
    state.formMessage = '';
    await load();
  } catch (error) {
    const problem = error instanceof ProblemDetailError
      ? parseConflict(error, error.status)
      : parseConflict(error);
    state.formMessage = problem.message;
    render();
  }
}

function renderToolbar(): HTMLElement {
  const toolbar = document.createElement('div');
  toolbar.className = 'agenda__toolbar';
  toolbar.appendChild(button('Nuevo turno', 'new'));
  return toolbar;
}

function renderControls(): HTMLElement {
  const controls = document.createElement('div');
  controls.className = 'agenda__controls';

  const navigation = document.createElement('div');
  navigation.className = 'agenda__nav';
  navigation.appendChild(button('Anterior', 'prev'));
  const period = document.createElement('span');
  period.className = 'agenda__period';
  period.textContent = state.mode === 'day'
    ? formatLocalDate(state.anchorDate)
    : `${formatLocalDate(mondayOf(state.anchorDate))} – ${formatLocalDate(shiftLocalDate(mondayOf(state.anchorDate), 6))}`;
  navigation.appendChild(period);
  navigation.appendChild(button('Siguiente', 'next'));
  controls.appendChild(navigation);

  const modes = document.createElement('div');
  modes.className = 'agenda__modes';
  modes.setAttribute('role', 'group');
  modes.setAttribute('aria-label', 'Vista de agenda');
  modes.appendChild(button('Día', 'mode-day', state.mode === 'day'));
  modes.appendChild(button('Semana', 'mode-week', state.mode === 'week'));
  controls.appendChild(modes);

  const filters = document.createElement('div');
  filters.className = 'agenda__filters';
  filters.appendChild(select('agenda-profesional', 'Profesional', filterOptions('professionalId'), state.filters.professionalId));
  filters.appendChild(select('agenda-sillon', 'Sillón', filterOptions('chairId'), state.filters.chairId));
  controls.appendChild(filters);
  return controls;
}

async function refreshRange(range: DateRange): Promise<void> {
  state.range = range;
  await load();
}

async function changeView(action: string): Promise<void> {
  if (action === 'new') {
    state.formOpen = !state.formOpen;
    state.formMessage = '';
    render();
    return;
  }
  if (action === 'retry') {
    await load();
    return;
  }
  if (action === 'prev' || action === 'next') {
    const delta = action === 'next' ? 1 : -1;
    if (state.mode === 'week') {
      state.anchorDate = shiftLocalDate(state.anchorDate, delta * 7);
    } else {
      state.anchorDate = shiftLocalDate(state.anchorDate, delta);
    }
    await refreshRange(state.mode === 'week' ? rangeForWeek(mondayOf(state.anchorDate)) : rangeForDay(state.anchorDate));
    return;
  }
  if (action === 'mode-week' || action === 'mode-day') {
    state.mode = action === 'mode-week' ? 'week' : 'day';
    const range = state.mode === 'week' ? rangeForWeek(mondayOf(state.anchorDate)) : rangeForDay(state.anchorDate);
    await refreshRange(range);
  }
}

async function applyFilters(): Promise<void> {
  await load();
}

function renderAgendaContent(): HTMLElement {
  const root = document.createElement('div');
  root.className = 'agenda';

  const heading = document.createElement('h1');
  heading.textContent = state.mode === 'day' ? 'Agenda del día' : 'Agenda semanal';
  root.appendChild(heading);
  root.appendChild(renderControls());

  const range = document.createElement('p');
  range.className = 'agenda__range';
  range.textContent = state.mode === 'day'
    ? state.range.fromLocalDate
    : `${state.range.fromLocalDate} al ${shiftLocalDate(mondayOf(state.range.fromLocalDate), 6)}`;
  root.appendChild(range);

  const filtered = visibleAppointments().filter((appointment) =>
    (!state.filters.professionalId || appointment.professionalId === state.filters.professionalId)
    && (!state.filters.chairId || appointment.chairId === state.filters.chairId));

  if (state.mode === 'week') {
    root.appendChild(weekLayout(filtered));
    return root;
  }

  const grouped = groupByProfessional(filtered);
  const layout = document.createElement('div');
  layout.className = 'agenda-layout';
  const main = document.createElement('div');
  for (const group of state.agenda?.groups ?? []) {
    if (state.filters.professionalId && group.professionalId !== state.filters.professionalId) continue;
    main.appendChild(professionalGroup(group.professionalId, grouped[group.professionalId] ?? []));
  }
  layout.appendChild(main);
  if (state.slots.length > 0) layout.appendChild(slotList());
  root.appendChild(layout);
  return root;
}

function weekLayout(appointments: AppointmentView[]): HTMLElement {
  const grid = document.createElement('div');
  grid.className = 'week-grid';
  for (const day of weekDays(mondayOf(state.anchorDate))) {
    const column = document.createElement('section');
    column.className = 'week-day';
    column.setAttribute('aria-label', formatLocalDate(day));
    const heading = document.createElement('h2');
    heading.textContent = formatLocalDate(day);
    column.appendChild(heading);
    const dayAppointments = appointments.filter((appointment) => appointment.startLocal.startsWith(day));
    const byProfessional = groupByProfessional(dayAppointments);
    for (const [professionalId, items] of Object.entries(byProfessional)) {
      const label = document.createElement('h3');
      label.className = 'week-day__pro';
      label.textContent = `Profesional ${professionalId}`;
      column.appendChild(label);
      for (const appointment of items) column.appendChild(appointmentRow(appointment));
    }
    if (dayAppointments.length === 0) {
      const empty = document.createElement('p');
      empty.className = 'agenda-row__duration';
      empty.textContent = 'Sin turnos para el período';
      column.appendChild(empty);
    }
    grid.appendChild(column);
  }
  return grid;
}

function render(): void {
  if (!host) return;
  if (state.error) {
    const error = errorState(state.error);
    const retry = button('Reintentar', 'retry');
    const wrapper = document.createElement('div');
    wrapper.className = 'agenda__error';
    wrapper.appendChild(error);
    wrapper.appendChild(retry);
    host.replaceChildren(wrapper);
    return;
  }
  if (!state.agenda || state.agenda.groups.length === 0) {
    host.replaceChildren(renderToolbar(), emptyState('Sin turnos para el período'));
    if (state.formOpen) host.appendChild(createForm());
    if (state.dialog) host.appendChild(renderDialog());
    return;
  }
  host.replaceChildren(renderToolbar(), renderAgendaContent());
  if (state.formOpen) host.appendChild(createForm());
  if (state.dialog) host.appendChild(renderDialog());
}

async function load(): Promise<void> {
  if (!host) return;
  host.replaceChildren(loadingState('Cargando agenda…'));
  const agendaRequest = request<AgendaResponse>(buildQuery('/api/agenda', state.range, {
    professionalId: state.filters.professionalId,
    chairId: state.filters.chairId,
  }));
  const slotsRequest = request<{ timezone: string; slots: AvailabilitySlot[] }>(
    buildQuery('/api/appointments/availability', state.range, {
      professionalId: state.filters.professionalId,
      chairId: state.filters.chairId,
      durationMinutes: state.filters.durationMinutes,
    }),
  );
  const [agendaResult, slotsResult] = await Promise.allSettled([agendaRequest, slotsRequest]);

  if (agendaResult.status === 'rejected') {
    state.error = 'No se pudo cargar la agenda. Intente nuevamente.';
    state.agenda = null;
    state.slots = [];
    render();
    return;
  }

  state.agenda = agendaResult.value;
  state.slots = slotsResult.status === 'fulfilled' ? slotsResult.value.slots : [];
  state.error = null;
  render();
}

export async function renderAgenda(
  container: HTMLElement,
  options: { anchorDate?: string } = {},
): Promise<void> {
  host = container;
  state = initialState(options.anchorDate ?? todayLocalDate());
  await load();
}
