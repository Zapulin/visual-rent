import React from 'react';
import {fireEvent, render, screen} from '@testing-library/react';
import ViewProduct from './ViewProduct';
import {toast} from '../components/Toast';
import * as ReactQuery from '@tanstack/react-query';
import * as Router from 'react-router-dom';

jest.mock('../components/Toast', () => ({
    toast: {show: jest.fn()}
}));

jest.mock('../components/EditProductItemsModal', () => ({productData}) => (
    <dialog id={`items_modal_${productData?.id}`} data-testid="modal">
        Mock Modal for {productData?.name}
    </dialog>
));

jest.mock('../components/FormSection', () => ({title, children}) => (
    <div data-testid="form-section">
        <h3>{title}</h3>
        {children}
    </div>
));

jest.mock('@tanstack/react-query', () => ({
    useQuery: jest.fn(),
    useMutation: jest.fn(),
}));

jest.mock('react-router-dom', () => ({
    useNavigate: jest.fn(),
    useParams: jest.fn(),
}));

beforeAll(() => {
    HTMLDialogElement.prototype.showModal = jest.fn();
    HTMLDialogElement.prototype.close = jest.fn();
});

describe('ViewProduct', () => {
    const mockNavigate = jest.fn();
    const mockMutate = jest.fn();

    const mockProduct = {
        id: 1,
        name: 'Camara Canon EOS 9000',
        description: 'Camara en bon estat, us professional',
        brand: 'Canon',
        model: 'EOS',
        dailyPrice: 50,
        categoryId: 10
    };

    const mockChildCategory = {id: 10, name: 'Fotos', parentId: 5};
    const mockParentCategory = {id: 5, name: 'Cameras', parentId: null};
    const mockItems = [{serialNumber: 'SN-1'}];

    beforeEach(() => {
        jest.clearAllMocks();
        Router.useNavigate.mockReturnValue(mockNavigate);
        Router.useParams.mockReturnValue({productId: '1'});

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
                                 productError = null,
                                 product = mockProduct
                             } = {}) => {
        ReactQuery.useQuery.mockImplementation(({queryKey}) => {
            const key = queryKey[0];
            const id = queryKey[1];

            if (key === 'producte') {
                return {
                    data: product,
                    isLoading: productLoading,
                    error: productError
                };
            }

            if (key === 'category') {
                if (id === 10) return {data: mockChildCategory, isLoading: false};
                if (id === 5) return {data: mockParentCategory, isLoading: false};
                return {data: null, isLoading: false};
            }

            if (key === 'productItems') {
                return {data: mockItems, isLoading: false};
            }

            return {data: null, isLoading: false};
        });
    };

    test('redirects if no productId', () => {
        Router.useParams.mockReturnValue({});

        render(<ViewProduct/>);

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining("Error"), 'error');
        expect(mockNavigate).toHaveBeenCalledWith('/');
    });

    test('renders loading state', () => {
        setupQueryMocks({productLoading: true});
        render(<ViewProduct/>);
        expect(screen.getByText('Carregant producte...')).toBeInTheDocument();
    });

    test('renders error state', () => {
        setupQueryMocks({productError: 'Network Error', product: null});
        render(<ViewProduct/>);
        expect(screen.getByText(/Error carregant el producte: Network Error/i)).toBeInTheDocument();
    });

    test('renders product correctly', () => {
        setupQueryMocks();
        render(<ViewProduct/>);

        expect(screen.getByText('Editar Producte #1')).toBeInTheDocument();
        expect(screen.getByText('Camara Canon EOS 9000')).toBeInTheDocument();
        expect(screen.getByText('Camara en bon estat, us professional')).toBeInTheDocument();

        expect(screen.getByText('Cameras')).toBeInTheDocument();
        expect(screen.getByText('Fotos')).toBeInTheDocument();
        expect(screen.getByText('50')).toBeInTheDocument();
    });

    test('redirects to edit form', () => {
        setupQueryMocks();
        render(<ViewProduct/>);

        const editBtn = screen.getByText('Editar');
        fireEvent.click(editBtn);

        expect(mockNavigate).toHaveBeenCalledWith('/admin/products/1/edit');
    });

    test('opens items modals', () => {
        setupQueryMocks();
        render(<ViewProduct/>);

        const manageBtn = screen.getByText(/Gestionar articles/i);
        fireEvent.click(manageBtn);

        expect(HTMLDialogElement.prototype.showModal).toHaveBeenCalled();
    });

    test('handles product deletion', () => {
        setupQueryMocks();
        const confirmSpy = jest.spyOn(window, 'confirm');
        confirmSpy.mockReturnValue(true);

        render(<ViewProduct/>);

        const deleteBtn = screen.getByText('Eliminar');
        fireEvent.click(deleteBtn);

        expect(confirmSpy).toHaveBeenCalledWith(expect.stringContaining('segur que vols esborrar'));
        expect(mockMutate).toHaveBeenCalled();
    });

    test('cancels deletion on no confirm', () => {
        setupQueryMocks();
        jest.spyOn(window, 'confirm').mockReturnValue(false);

        render(<ViewProduct/>);

        const deleteBtn = screen.getByText('Eliminar');
        fireEvent.click(deleteBtn);

        expect(mockMutate).not.toHaveBeenCalled();
    });

    test('shows loading spinner inside delete button while pending', () => {
        setupQueryMocks();
        ReactQuery.useMutation.mockReturnValue({
            mutate: mockMutate,
            isPending: true
        });

        render(<ViewProduct/>);

        expect(screen.queryByText('Eliminar')).not.toBeInTheDocument();
        const spinnerButton = screen.getByRole('button', { name: /loading/i });
        expect(spinnerButton).toBeInTheDocument();
    });

    test('handles successful deletion', () => {
        setupQueryMocks();

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return {mutate: jest.fn(), isPending: false};
        });

        render(<ViewProduct/>);

        mutationOptions.onSuccess();

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining('correctament'), 'success');
        expect(mockNavigate).toHaveBeenCalledWith('/products');
    });

    test('handles deletion error', () => {
        setupQueryMocks();

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return {mutate: jest.fn(), isPending: false};
        });

        render(<ViewProduct/>);

        mutationOptions.onError('Failed to delete');

        expect(toast.show).toHaveBeenCalledWith(expect.stringContaining('Error esborrant'), 'error');
    });
});