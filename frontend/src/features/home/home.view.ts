export function renderHome(container: HTMLElement): void {
  container.innerHTML = `
    <section class="home">
      <h1>Inicio</h1>
      <p>Accesos rápidos a las secciones del consultorio.</p>
      <nav aria-label="Secciones">
        <a href="/agenda">Agenda</a>
        <a href="/admin">Gestión</a>
        <a href="/audit">Auditoría</a>
      </nav>
    </section>
  `;
}
