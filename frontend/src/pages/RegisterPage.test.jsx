import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import RegisterPage from './RegisterPage';

const { register } = vi.hoisted(() => ({ register: vi.fn() }));
vi.mock('../auth/AuthContext', () => ({ useAuth: () => ({ register }) }));

describe('RegisterPage', () => {
  beforeEach(() => register.mockReset());

  it('submits all fields required by the backend registration contract', async () => {
    register.mockResolvedValue(undefined);
    render(<MemoryRouter><RegisterPage /></MemoryRouter>);

    fireEvent.change(screen.getByLabelText(/correo/i), { target: { value: 'ana@example.com' } });
    fireEvent.change(screen.getByLabelText(/dni/i), { target: { value: '12345678' } });
    fireEvent.change(screen.getByLabelText(/nombre/i), { target: { value: 'Ana' } });
    fireEvent.change(screen.getByLabelText(/apellido/i), { target: { value: 'Paz' } });
    fireEvent.change(screen.getByLabelText(/celular/i), { target: { value: '+51987654321' } });
    fireEvent.change(screen.getByLabelText(/^contraseña \(8 a 72 caracteres\)$/i), { target: { value: 'Clave123*' } });
    fireEvent.change(screen.getByLabelText(/confirmar contraseña/i), { target: { value: 'Clave123*' } });
    fireEvent.click(screen.getByRole('button', { name: /registrarme/i }));

    await waitFor(() => expect(register).toHaveBeenCalledWith({
      email: 'ana@example.com',
      dni: '12345678',
      first_name: 'Ana',
      last_name: 'Paz',
      phone: '+51987654321',
      password: 'Clave123*',
      confirm_password: 'Clave123*',
    }));
  });
});
