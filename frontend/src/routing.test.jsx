import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import AppRoutes from './routes/AppRoutes';

function renderAt(path) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </MemoryRouter>,
  );
}

async function login(user, email) {
  await user.type(await screen.findByLabelText(/correo/i), email);
  await user.type(screen.getByLabelText(/contraseña/i), 'Clave123*');
  await user.click(screen.getByRole('button', { name: /ingresar/i }));
}

test('sin sesión, una ruta protegida redirige al login', async () => {
  renderAt('/paciente/chat');
  expect(await screen.findByRole('heading', { name: /iniciar sesión/i })).toBeInTheDocument();
});

test('el paciente entra a su interfaz y navega por sus pantallas con datos simulados', async () => {
  const user = userEvent.setup();
  renderAt('/login');
  await login(user, 'paciente@demo.com');
  expect(await screen.findByRole('heading', { name: 'Asistente virtual' })).toBeInTheDocument();

  await user.click(screen.getByRole('link', { name: 'Doctores' }));
  expect(await screen.findByText('Carlos Mendoza')).toBeInTheDocument();

  await user.click(screen.getByRole('link', { name: 'Mi perfil' }));
  expect(await screen.findByText('12345678')).toBeInTheDocument();
});

test('el paciente no puede entrar a la interfaz de recepción', async () => {
  const user = userEvent.setup();
  renderAt('/recepcion/doctores');
  await login(user, 'paciente@demo.com');
  expect(await screen.findByRole('heading', { name: /acceso denegado/i })).toBeInTheDocument();
});

test('la recepcionista navega por doctores, pacientes y citas con datos simulados', async () => {
  const user = userEvent.setup();
  renderAt('/login');
  await login(user, 'recepcion@demo.com');
  expect(await screen.findByText('Carlos Mendoza')).toBeInTheDocument();

  await user.click(screen.getByRole('link', { name: 'Pacientes' }));
  expect(await screen.findByText('Maria Lopez')).toBeInTheDocument();

  await user.click(screen.getByRole('link', { name: 'Citas' }));
  expect(await screen.findByText('CONFIRMADA')).toBeInTheDocument();
});

test('cerrar sesión devuelve al login y quita el acceso', async () => {
  const user = userEvent.setup();
  renderAt('/login');
  await login(user, 'recepcion@demo.com');
  await user.click(await screen.findByRole('button', { name: /cerrar sesión/i }));
  expect(await screen.findByRole('heading', { name: /iniciar sesión/i })).toBeInTheDocument();
});

test('credenciales incorrectas muestran un error', async () => {
  const user = userEvent.setup();
  renderAt('/login');
  await user.type(await screen.findByLabelText(/correo/i), 'paciente@demo.com');
  await user.type(screen.getByLabelText(/contraseña/i), 'mala-clave');
  await user.click(screen.getByRole('button', { name: /ingresar/i }));
  expect(await screen.findByRole('alert')).toHaveTextContent(/incorrectos/i);
});
