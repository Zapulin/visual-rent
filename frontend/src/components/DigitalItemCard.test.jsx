import React from 'react';
import { render, screen } from '@testing-library/react';
import DigitalItemCard from './DigitalItemCard';

describe('DigitalItemCard', () => {
  const baseItem = {
    description: 'Test Digital Item',
    link: 'https://example.com',
    status: 'AVAILABLE',
  };

  it('renders description and link', () => {
    render(<DigitalItemCard item={baseItem} />);
    expect(screen.getByText('Test Digital Item')).toBeInTheDocument();
    expect(screen.getByText('https://example.com')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'https://example.com' })).toHaveAttribute('href', 'https://example.com');
  });

  it('shows NOT_AVAILABLE overlay', () => {
    const item = { ...baseItem, status: 'REVIEW_PENDING' };
    render(<DigitalItemCard item={item} />);
    expect(screen.getByText('Contingut en revisio')).toBeInTheDocument();
  });

  it('shows REVIEW_PENDING overlay', () => {
    const item = { ...baseItem, status: 'NOT_AVAILABLE' };
    render(<DigitalItemCard item={item} />);
    expect(screen.getByText(/ha estat eliminat per incompliment/i)).toBeInTheDocument();
  });
});
