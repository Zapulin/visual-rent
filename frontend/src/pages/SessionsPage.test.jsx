import React from 'react';
import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import SessionsPage from './SessionsPage';
import * as digitalSessionService from '../services/digitalSessionService';
import { useAuth } from '../components/AuthProvider';

jest.mock('../components/AuthProvider', () => ({
  useAuth: jest.fn(),
}));

jest.mock('../services/digitalSessionService', () => ({
  getSessionsByUser: jest.fn(),
  getDigitalItemsBySession: jest.fn(),
  createSession: jest.fn(),
  addDigitalItem: jest.fn(),
}));

describe('SessionsPage', () => {
  beforeEach(() => {
    useAuth.mockReturnValue({ user: { email: 'test@example.com' } });
    digitalSessionService.getSessionsByUser.mockResolvedValue([
      { id: 1, description: 'Sessió 1' },
      { id: 2, description: 'Sessió 2' },
    ]);
    digitalSessionService.getDigitalItemsBySession.mockResolvedValue([
      { id: 10, description: 'Item 1', link: 'https://item1', status: 'AVAILABLE' },
    ]);
  });

  it('renders session tabs and selects a session', async () => {
    render(<SessionsPage />);
    const sessionBtn = await screen.findByText('Sessió 1');
    expect(sessionBtn).toBeInTheDocument();
    expect(screen.getByText('Sessió 2')).toBeInTheDocument();
    await act(async () => {
      fireEvent.click(sessionBtn);
    });
    expect(await screen.findByText('Item 1')).toBeInTheDocument();
  });

  it('shows message when no session selected', () => {
    digitalSessionService.getSessionsByUser.mockResolvedValue([]);
    render(<SessionsPage />);
    expect(screen.getByText(/No hi ha sessions/i)).toBeInTheDocument();
  });

  it('can open and close add item form', async () => {
    render(<SessionsPage />);
    const sessionBtn = await screen.findByText('Sessió 1');
    await act(async () => {
      fireEvent.click(sessionBtn);
    });
    await act(async () => {
      fireEvent.click(screen.getByText('Afegir Element'));
    });
    expect(screen.getByLabelText(/Descripció/i)).toBeInTheDocument();
    await act(async () => {
      fireEvent.click(screen.getByText('Cancelar'));
    });
    expect(screen.queryByLabelText(/Descripció/i)).not.toBeInTheDocument();
  });
});
