export async function renderAdmin(container: HTMLElement): Promise<void> {
  container.innerHTML = '';
  const root = document.createElement('div');
  root.className = 'admin';
  const h = document.createElement('h2');
  h.textContent = 'Gestión del consultorio';
  root.appendChild(h);
  const p = document.createElement('p');
  p.textContent = 'Profesionales / Sillones / Prestaciones / Horarios (sin endpoints: placeholders)';
  root.appendChild(p);
  const btn = document.createElement('button');
  btn.textContent = 'Ficha clínica';
  btn.disabled = true;
  root.appendChild(btn);
  const btn2 = document.createElement('button');
  btn2.textContent = 'Registrar seña';
  btn2.disabled = true;
  root.appendChild(btn2);
  container.appendChild(root);
}