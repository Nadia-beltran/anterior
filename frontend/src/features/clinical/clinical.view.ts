export async function renderClinical(container: HTMLElement): Promise<void> {
  container.innerHTML = '';
  const root = document.createElement('div');
  root.className = 'clinical';
  const h = document.createElement('h2');
  h.textContent = 'Ficha clínica (fuera del MVP)';
  root.appendChild(h);
  const btn = document.createElement('button');
  btn.textContent = 'Registrar seña';
  btn.disabled = true;
  root.appendChild(btn);
  container.appendChild(root);
}