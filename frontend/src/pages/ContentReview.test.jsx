import React from 'react';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import ContentReview from './ContentReview';
import * as digitalItemService from '../services/digitalItemService';

jest.mock('../services/digitalItemService');

describe('ContentReview', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('shows loading and then items', async () => {
    digitalItemService.getAllDigitalItems.mockResolvedValue([
      { id: 1, description: 'desc', link: 'http://a', lat: 1, lon: 2, status: 'REVIEW_PENDING' },
    ]);
    render(<ContentReview />);
    expect(screen.getByText(/Carregant/i)).toBeInTheDocument();
    await waitFor(() => expect(screen.getByText('desc')).toBeInTheDocument());
  });

  it('shows empty message if no items', async () => {
    digitalItemService.getAllDigitalItems.mockResolvedValue([]);
    render(<ContentReview />);
    await waitFor(() => expect(screen.getByText(/No hi ha contingut pendent/i)).toBeInTheDocument());
  });

  it('calls approveDigitalItem and removes row', async () => {
    digitalItemService.getAllDigitalItems.mockResolvedValue([
      { id: 2, description: 'desc2', link: 'http://b', lat: 3, lon: 4, status: 'REVIEW_PENDING' },
    ]);
    digitalItemService.approveDigitalItem.mockResolvedValue(true);
    render(<ContentReview />);
    await waitFor(() => expect(screen.getByText('desc2')).toBeInTheDocument());
    fireEvent.click(screen.getByText(/Aprovar/i));
    await waitFor(() => expect(screen.queryByText('desc2')).not.toBeInTheDocument());
  });

  it('calls rejectDigitalItem and removes row', async () => {
    digitalItemService.getAllDigitalItems.mockResolvedValue([
      { id: 3, description: 'desc3', link: 'http://c', lat: 5, lon: 6, status: 'REVIEW_PENDING' },
    ]);
    digitalItemService.rejectDigitalItem.mockResolvedValue(true);
    render(<ContentReview />);
    await waitFor(() => expect(screen.getByText('desc3')).toBeInTheDocument());
    fireEvent.click(screen.getByText(/Denegar/i));
    await waitFor(() => expect(screen.queryByText('desc3')).not.toBeInTheDocument());
  });
});
