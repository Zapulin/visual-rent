import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import NewProduct from './NewProduct';

const mockNavigate = jest.fn();
jest.mock('react-router-dom', () => ({
    useNavigate: () => mockNavigate,
}));

const mockToastShow = jest.fn();
jest.mock('../components/Toast', () => ({
    toast: {
        show: (message, css) => mockToastShow(message, css),
    },
}));


const mockCreateProduct = jest.fn();
const mockGetCategories = jest.fn();
jest.mock('../services/productService', () => ({
    createProduct: (data) => mockCreateProduct(data),
}));
jest.mock('../services/categoryService', () => ({
    getCategories: (id) => mockGetCategories(id),
}));



const mockCategories = [
    { id: 10, name: 'Cámaras' },
    { id: 20, name: 'Difusores' },
];
const mockSubcategories = [
    { id: 101, name: 'Cámaras de fotos' },
    { id: 102, name: 'Cámaras de video' },
];

const renderWithClient = (ui) => {
    const queryClient = new QueryClient({
        defaultOptions: {
            logger: {
                log: console.log,
                warn: console.warn,
                error: process.env.NODE_ENV === 'test' ? () => {} : console.error,
            },
            queries: {
                retry: false,
            },
        },
    });
    return render(
        <QueryClientProvider client={queryClient}>
            {ui}
        </QueryClientProvider>
    );
};


describe('Alta de producte', () => {

    beforeEach(() => {
        jest.clearAllMocks();

        // dummy categories
        mockGetCategories.mockImplementation((id) => {
            if (id === null) {
                return Promise.resolve(mockCategories);
            }
            if (id === 10) {
                return Promise.resolve(mockSubcategories);
            }
            return Promise.resolve([]);
        });

        // dummy products
        mockCreateProduct.mockResolvedValue(456);
    });

    it('should render the form and fill it', async () => {
        renderWithClient(<NewProduct />);
        expect(screen.queryByRole('option', { name: 'Cámaras' })).not.toBeInTheDocument();

        await waitFor(() => {
            expect(mockGetCategories).toHaveBeenCalledWith(null);
            expect(screen.getByRole('option', { name: 'Cámaras' })).toBeInTheDocument();
        });

        expect(screen.getByRole('heading', { name: /alta producte/i })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Crear' })).toBeInTheDocument();
    });

    it('should look for subcategories', async () => {
        renderWithClient(<NewProduct />);

        await waitFor(() => {
            expect(screen.getByRole('option', { name: 'Cámaras' })).toBeInTheDocument();
        });

        expect(screen.queryByLabelText(/subcategoria/i)).not.toBeInTheDocument();
        fireEvent.change(screen.getByTestId('categoria-select'), {
            target: { value: '10' }
        });

        await waitFor(() => {
            expect(mockGetCategories).toHaveBeenCalledWith(10);
            const subcategorySelect = screen.getByTestId('subcategoria-select');
            expect(subcategorySelect).toBeInTheDocument();
            expect(screen.getByRole('option', { name: 'Cámaras de fotos' })).toBeInTheDocument();
        });
    });

    it('should navigate back', async () => {
        renderWithClient(<NewProduct />);

        await waitFor(() => expect(mockGetCategories).toHaveBeenCalled());

        fireEvent.click(screen.getByRole('button', { name: /tornar/i }));

        expect(mockNavigate).toHaveBeenCalledWith(-1);
    });

    it('should successfully submit and show toast', async () => {
        renderWithClient(<NewProduct />);

        await waitFor(() => expect(screen.getByRole('option', { name: 'Cámaras' })).toBeInTheDocument());

        fireEvent.change(screen.getByPlaceholderText(/nom del producte/i), { target: { value: 'Canon EOS + 35mm' } });
        fireEvent.change(screen.getByPlaceholderText(/descripció del producte/i), { target: { value: 'Versio 2023' } });
        fireEvent.change(screen.getByPlaceholderText(/marca del producte/i), { target: { value: 'Canon' } });
        fireEvent.change(screen.getByPlaceholderText(/model del producte/i), { target: { value: 'EOS' } });
        fireEvent.change(screen.getByTestId('categoria-select'), { target: { value: '10' } });
        fireEvent.change(screen.getByPlaceholderText('0.00'), { target: { value: '50.00' } });

        fireEvent.click(screen.getByRole('button', { name: 'Crear' }));

        const expectedPayload = {
            name: 'Canon EOS + 35mm',
            description: 'Versio 2023',
            dailyPrice: '50.00',
            model: 'EOS',
            brand: 'Canon',
            categoryId: 10
        };

        await waitFor(() => {
            expect(mockCreateProduct).toHaveBeenCalledWith(expectedPayload);
            expect(mockToastShow).toHaveBeenCalledWith("El producte s'ha creat correctament. ID: #456", 'success');
            expect(mockNavigate).toHaveBeenCalledWith('/admin/products/456/view');
        });
    });

    it('should handle submit error', async () => {
        const apiError = new Error('Network connection failed');
        mockCreateProduct.mockRejectedValue(apiError);

        renderWithClient(<NewProduct />);

        await waitFor(() => expect(screen.getByRole('option', { name: 'Cámaras' })).toBeInTheDocument());

        fireEvent.change(screen.getByPlaceholderText(/nom del producte/i), { target: { value: 'Canon EOS + 35mm' } });
        fireEvent.change(screen.getByPlaceholderText(/descripció del producte/i), { target: { value: 'Versio 2023' } });
        fireEvent.change(screen.getByPlaceholderText(/marca del producte/i), { target: { value: 'Canon' } });
        fireEvent.change(screen.getByPlaceholderText(/model del producte/i), { target: { value: 'EOS' } });
        fireEvent.change(screen.getByTestId('categoria-select'), { target: { value: '10' } });
        fireEvent.change(screen.getByPlaceholderText('0.00'), { target: { value: '50.00' } });

        fireEvent.click(screen.getByRole('button', { name: 'Crear' }));

        await waitFor(() => {
            expect(mockCreateProduct).toHaveBeenCalled();
            expect(mockToastShow).toHaveBeenCalledWith(`Error creant el producte: ${apiError}`, 'error');
            expect(mockNavigate).not.toHaveBeenCalled();
        });
    });
});