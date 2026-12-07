import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import ChatPage from './ChatPage';

const { sendMessages } = vi.hoisted(() => ({ sendMessages: vi.fn() }));
vi.mock('../../api', () => ({ api: { assistant: { sendMessages } } }));

describe('ChatPage', () => {
  beforeEach(() => sendMessages.mockReset());

  it('sends recent messages and appends the assistant response', async () => {
    sendMessages.mockResolvedValue({ response: 'Estos son los doctores.' });
    render(<ChatPage />);

    fireEvent.change(screen.getByRole('textbox', { name: 'Escribe tu mensaje' }), { target: { value: 'Lista doctores' } });
    fireEvent.click(screen.getByRole('button', { name: 'Enviar mensaje' }));

    expect(await screen.findByText('Estos son los doctores.')).toBeTruthy();
    expect(sendMessages).toHaveBeenCalledWith([{ role: 'user', content: 'Lista doctores' }]);
  });

  it('clears in-memory conversation when restarted', async () => {
    sendMessages.mockResolvedValue({ response: 'Respuesta de prueba.' });
    render(<ChatPage />);
    fireEvent.change(screen.getByRole('textbox', { name: 'Escribe tu mensaje' }), { target: { value: 'Hola' } });
    fireEvent.click(screen.getByRole('button', { name: 'Enviar mensaje' }));
    await screen.findByText('Respuesta de prueba.');
    fireEvent.click(screen.getByRole('button', { name: 'Reiniciar conversación' }));
    await waitFor(() => expect(screen.queryByText('Respuesta de prueba.')).toBeNull());
    expect(screen.getByText('Hola, ¿en qué puedo ayudarte?')).toBeTruthy();
  });
});
