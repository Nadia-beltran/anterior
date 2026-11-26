import { login } from '../../auth';
import { session } from '../../shared/auth/session';
import { consumeReturnPath } from '../../shared/guards/sessionGuard';
import { errorState } from '../../shared/ui/states';

const LOGIN_ERROR_MESSAGE = 'No pudimos iniciar sesión. Revisá tus credenciales.';

function navigateAfterLogin(path: string): void {
  const target = path.startsWith('/') && !path.startsWith('//') ? path : '/agenda';
  window.history.pushState({}, '', target);
  window.dispatchEvent(new PopStateEvent('popstate'));
}

export function renderLogin(container: HTMLElement): void {
  container.innerHTML = `
    <section class="login">
      <h1>Iniciar sesión</h1>
      <form class="login-form">
        <label for="login-email">Email</label>
        <input id="login-email" name="email" type="email" autocomplete="username" required />
        <label for="login-password">Contraseña</label>
        <input id="login-password" name="password" type="password" autocomplete="current-password" required />
        <button type="submit">Ingresar</button>
      </form>
      <div class="login-feedback" aria-live="polite"></div>
    </section>
  `;

  const form = container.querySelector('form');
  const feedback = container.querySelector<HTMLElement>('.login-feedback');
  if (!form || !feedback) return;

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    feedback.replaceChildren();

    const emailInput = form.elements.namedItem('email');
    const passwordInput = form.elements.namedItem('password');
    if (!(emailInput instanceof HTMLInputElement) || !(passwordInput instanceof HTMLInputElement)) return;

    try {
      const access = await login(emailInput.value, passwordInput.value);
      session.set(access);
      navigateAfterLogin(consumeReturnPath());
    } catch {
      feedback.appendChild(errorState(LOGIN_ERROR_MESSAGE));
    }
  });
}
