import React from 'react';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import NotificationsDropdown from './NotificationsDropdown';
import * as service from '../services/notificationService';

jest.mock('../services/notificationService');

describe('NotificationsDropdown', () => {
  const mockData = [
    { id: 1, message: 'm1', read: false, createdAt: new Date().toISOString() },
    { id: 2, message: 'm2', read: true, createdAt: new Date().toISOString() }
  ];

  beforeEach(() => {
    service.fetchNotifications.mockResolvedValue(mockData);
    service.fetchUnreadCount.mockResolvedValue(1);
    service.deleteNotification.mockResolvedValue();
    service.markNotificationRead.mockResolvedValue();
  });

  afterEach(() => { jest.resetAllMocks(); });

  test('renders notifications and can delete', async () => {
    render(<NotificationsDropdown userId={5} onClose={() => {}} />);

    expect(screen.getByText(/Notificacions/i)).toBeInTheDocument();

    await waitFor(() => expect(service.fetchNotifications).toHaveBeenCalled());

    expect(await screen.findByText('m1')).toBeInTheDocument();
    expect(await screen.findByText('m2')).toBeInTheDocument();

    // delete button
    const deleteButtons = await screen.findAllByText(/Eliminar/i);
    fireEvent.click(deleteButtons[0]);
    await waitFor(() => expect(service.deleteNotification).toHaveBeenCalled());
  });
});
