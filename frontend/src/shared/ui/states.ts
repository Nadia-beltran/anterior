export function loadingState(text = 'Cargando…'): HTMLElement {
  const el = document.createElement('div');
  el.setAttribute('role', 'status');
  el.textContent = text;
  return el;
}

export function emptyState(text = 'Sin resultados'): HTMLElement {
  const el = document.createElement('div');
  el.setAttribute('role', 'status');
  el.textContent = text;
  return el;
}

export function errorState(message: string): HTMLElement {
  const el = document.createElement('div');
  el.setAttribute('role', 'alert');
  el.textContent = message;
  return el;
}
