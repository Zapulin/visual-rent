import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Home from './Home';

jest.mock('../components/ProductCard', () => {
    return function DummyProductCard(props) {
        return <div data-testid="product-card">{props.name}</div>;
    };
});

jest.mock('../services/productService', () => ({
    getAllProducts: jest.fn().mockResolvedValue([])
}));

describe('Home page', () => {
    it('renders without crashing and shows featured section', () => {
        render(<MemoryRouter><Home /></MemoryRouter>);
        expect(screen.getByText(/Productes destacats/i)).toBeTruthy();
    });
});

describe('Home categories', () => {
    it('renders the categories section and links', () => {
        render(<MemoryRouter><Home /></MemoryRouter>);
        expect(screen.getByText(/Cerca per categoria/i)).toBeInTheDocument();

        expect(screen.getByRole('link', { name: /Fotografia/i })).toBeInTheDocument();
        expect(screen.getByRole('link', { name: /Video/i })).toBeInTheDocument();
    });
});