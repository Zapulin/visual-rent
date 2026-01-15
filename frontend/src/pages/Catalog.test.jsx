import React from 'react';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import Catalog from './Catalog';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import * as productService from '../services/productService';
import * as categoryService from '../services/categoryService';
import * as alertService from '../services/alertService';

jest.mock('../services/httpService');

jest.mock('../services/productService', () => ({
    getAllProducts: jest.fn(),
}));

jest.mock('../services/categoryService', () => ({
    getCategories: jest.fn(),
}));

jest.mock('../services/alertService', () => ({
    getAlertsByUserAndInterval: jest.fn().mockResolvedValue([]),
}));

jest.mock('../components/Toast', () => ({
    toast: { show: jest.fn() }
}));

jest.mock('../components/AuthProvider', () => ({
    useAuth: () => ({
        user: { id: 1, role: 'USER', email: 'test@test.com' }
    })
}));

jest.mock('../components/ProductCard', () => {
    return function DummyProductCard(props) {
        return <div data-testid="product-card">{props.name}</div>;
    };
});

const productsMock = [
    { id: 1, name: 'P1', dailyPrice: 1.0, categoryId: 10 },
    { id: 2, name: 'P2', dailyPrice: 2.0, categoryId: 20 },
];
const categoriesMock = [
    { id: 10, name: 'Cat A' },
    { id: 20, name: 'Cat B' },
];

describe('Catalog page', () => {
    let queryClient;

    beforeEach(() => {
        jest.clearAllMocks();

        productService.getAllProducts.mockResolvedValue(productsMock);
        categoryService.getCategories.mockResolvedValue(categoriesMock);
        alertService.getAlertsByUserAndInterval.mockResolvedValue([]);

        queryClient = new QueryClient({
            defaultOptions: { queries: { retry: false } }
        });
    });

    const renderCatalog = () => {
        return render(
            <QueryClientProvider client={queryClient}>
                <Catalog />
            </QueryClientProvider>
        );
    };

    it('renders multiple ProductCard components based on fetched products', async () => {
        renderCatalog();
        await waitFor(() => expect(productService.getAllProducts).toHaveBeenCalled());
        expect(await screen.findByText('P1')).toBeInTheDocument();
        expect(await screen.findByText('P2')).toBeInTheDocument();
    });

    it('shows empty state when no products', async () => {
        productService.getAllProducts.mockResolvedValue([]);
        renderCatalog();
        await waitFor(() => expect(productService.getAllProducts).toHaveBeenCalled());
        expect(await screen.findByText('No hi ha productes disponibles.')).toBeInTheDocument();
    });

    it('search button is disabled until both dates are set, then enabled', async () => {
        renderCatalog();
        await waitFor(() => expect(productService.getAllProducts).toHaveBeenCalled());

        const start = screen.getByLabelText(/Data d'inici/i);
        const end = screen.getByLabelText(/Data final/i);
        const buscar = screen.getByRole('button', { name: /Buscar/i });

        expect(buscar).toBeDisabled();

        fireEvent.change(start, { target: { value: '2026-01-01' } });
        fireEvent.change(end, { target: { value: '2026-01-03' } });

        expect(buscar).not.toBeDisabled();
    });

    it('shows instruction message when not searched yet', async () => {
        renderCatalog();
        await waitFor(() => expect(productService.getAllProducts).toHaveBeenCalled());
        expect(screen.getByText(/Selecciona les dates al calendari/i)).toBeInTheDocument();
    });
});