import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import EditProduct from './EditProduct';
import * as ReactQuery from '@tanstack/react-query';
import * as Router from 'react-router-dom';
import { toast } from '../components/Toast';

jest.mock('../services/productService');
jest.mock('../services/categoryService');
jest.mock('../components/Toast', () => ({
    toast: { show: jest.fn() }
}));

jest.mock('../components/ProductForm', () => ({
    ProductForm: ({ initialValues, onSubmit, submitLabel }) => (
        <div data-testid="product-form">
            <span>Form Loaded: {initialValues.name}</span>
            <button
                onClick={() => onSubmit({ name: 'Updated Name' })}
                data-testid="submit-btn"
            >
                {submitLabel}
            </button>
        </div>
    )
}));

jest.mock('@tanstack/react-query', () => ({
    useQuery: jest.fn(),
    useMutation: jest.fn(),
    useQueryClient: jest.fn(),
}));

jest.mock('react-router-dom', () => ({
    useNavigate: jest.fn(),
    useParams: jest.fn(),
}));

describe('EditProduct', () => {
    const mockNavigate = jest.fn();
    const mockInvalidateQueries = jest.fn();
    const mockMutate = jest.fn();

    const mockProduct = {
        id: 100,
        name: 'Camara Nikon',
        description: 'Test Desc',
        brand: 'BrandX',
        model: 'ModelY',
        dailyPrice: 50,
        categoryId: 10
    };

    const mockChildCategory = { id: 10, name: 'Child Cat', parentId: 5 };

    beforeEach(() => {
        jest.clearAllMocks();
        Router.useNavigate.mockReturnValue(mockNavigate);
        Router.useParams.mockReturnValue({ productId: '100' });

        ReactQuery.useQueryClient.mockReturnValue({
            invalidateQueries: mockInvalidateQueries.mockResolvedValue({})
        });

        ReactQuery.useQuery.mockReturnValue({
            data: undefined,
            isLoading: false,
            error: null
        });

        ReactQuery.useMutation.mockReturnValue({
            mutate: mockMutate,
            isPending: false
        });
    });

    const setupQueryMocks = ({
                                 productLoading = false,
                                 catLoading = false,
                                 product = mockProduct,
                                 category = mockChildCategory
                             } = {}) => {
        ReactQuery.useQuery.mockImplementation(({ queryKey }) => {
            const key = queryKey[0];

            if (key === 'producte') {
                return {
                    data: product,
                    isLoading: productLoading,
                    error: null
                };
            }
            if (key === 'category') {
                return {
                    data: category,
                    isLoading: catLoading,
                    error: null
                };
            }
            return { data: null, isLoading: false, error: null };
        });
    };

    test('redirects if no productId is present', () => {
        Router.useParams.mockReturnValue({});

        render(<EditProduct />);

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining('Error'), 'error');
        expect(mockNavigate).toHaveBeenCalledWith('/');
    });

    test('shows loading', () => {
        setupQueryMocks({ productLoading: true });
        render(<EditProduct />);
        expect(screen.getByText('Carregant producte...')).toBeInTheDocument();
    });

    test('renders form', () => {
        setupQueryMocks({ product: mockProduct, category: mockChildCategory });

        render(<EditProduct />);

        expect(screen.getByTestId('product-form')).toBeInTheDocument();
        expect(screen.getByText('Form Loaded: Camara Nikon')).toBeInTheDocument();
    });

    test('calls mutation on form submit', () => {
        setupQueryMocks();
        render(<EditProduct />);

        const submitBtn = screen.getByTestId('submit-btn');
        submitBtn.click();

        expect(mockMutate).toHaveBeenCalledWith({ name: 'Updated Name' });
    });

    test('handles mutation success', async () => {
        setupQueryMocks();

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return { mutate: jest.fn(), isPending: false };
        });

        render(<EditProduct />);

        await mutationOptions.onSuccess(100);

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining('correctament'), 'success');
        expect(mockInvalidateQueries).toHaveBeenCalledWith({ queryKey: ['producte', '100'] });

        await waitFor(() => {
            expect(mockNavigate).toHaveBeenCalledWith('/admin/products/100/view');
        });
    });

    test('handles submit error', () => {
        setupQueryMocks();

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return { mutate: jest.fn(), isPending: false };
        });

        render(<EditProduct />);

        mutationOptions.onError('Network Error');

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining('Error editant'), 'error');
    });

    test('calculates initial values correctly', () => {
        const rootCategory = { id: 5, name: 'Camara Fotos', parentId: null };
        const productWithRootCat = { ...mockProduct, categoryId: 5 };

        setupQueryMocks({ product: productWithRootCat, category: rootCategory });

        render(<EditProduct />);
        expect(screen.getByTestId('product-form')).toBeInTheDocument();
        expect(screen.getByText('Form Loaded: Camara Nikon')).toBeInTheDocument();
    });
});