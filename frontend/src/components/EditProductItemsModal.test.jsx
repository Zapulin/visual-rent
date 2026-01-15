import React from 'react';
import {fireEvent, render, screen} from '@testing-library/react';
import EditProductItemsModal from './EditProductItemsModal';
import * as ReactQuery from '@tanstack/react-query';
import * as itemService from '../services/itemService';
import {toast} from './Toast';

jest.mock('../services/productService');
jest.mock('../services/itemService');
jest.mock('./Toast', () => ({
    toast: {show: jest.fn()}
}));

jest.mock('@tanstack/react-query', () => ({
    useQuery: jest.fn(),
    useMutation: jest.fn(),
    useQueryClient: jest.fn(),
}));
jest.mock('./ProductItemForm', () => ({initialData, onSave, saveLabel, readOnlySerial}) => (
    <div data-testid="mock-item-form">
        <span>{initialData.serialNumber ? `Item: ${initialData.serialNumber}` : 'New Item Form'}</span>
        <button
            onClick={() => onSave({
                serialNumber: initialData.serialNumber || 'Nou numero serie',
                status: 'OPERATIONAL'
            })}
        >
            {saveLabel || 'Save Update'}
        </button>
    </div>
));

describe('EditProductItemsModal', () => {
    const mockProductData = {id: 1, name: 'Camara Canon'};
    const mockInvalidateQueries = jest.fn();

    const mockMutateCreate = jest.fn();
    const mockMutateUpdate = jest.fn();

    beforeEach(() => {
        jest.clearAllMocks();

        ReactQuery.useQueryClient.mockReturnValue({
            invalidateQueries: mockInvalidateQueries
        });

        ReactQuery.useMutation.mockImplementation((options) => {
            return {
                mutate: options.mutationFn.toString().includes('createItem') ? mockMutateCreate : mockMutateUpdate,
                isPending: false
            };
        });
    });

    test('renders correctly', () => {
        ReactQuery.useQuery.mockReturnValue({
            data: undefined,
            isLoading: true
        });

        render(<EditProductItemsModal productData={mockProductData}/>);

        expect(screen.getByText('Carregant producte...')).toBeInTheDocument();
    });

    test('renders no items', () => {
        ReactQuery.useQuery.mockReturnValue({
            data: [],
            isLoading: false
        });

        render(<EditProductItemsModal productData={mockProductData}/>);

        expect(screen.getByText('No hi ha articles per a aquest producte.')).toBeInTheDocument();
        expect(screen.getByText('Nou article:')).toBeInTheDocument();
    });

    test('renders list of items', () => {
        const mockItems = [
            {serialNumber: 'num1', status: 'OPERATIONAL'},
            {serialNumber: 'num2', status: 'NON_OPERATIONAL'}
        ];

        ReactQuery.useQuery.mockReturnValue({
            data: mockItems,
            isLoading: false
        });

        render(<EditProductItemsModal productData={mockProductData}/>);

        expect(screen.getByText('Item: num1')).toBeInTheDocument();
        expect(screen.getByText('Item: num2')).toBeInTheDocument();
    });

    test('calls create when submitted', () => {
        ReactQuery.useQuery.mockReturnValue({data: [], isLoading: false});

        ReactQuery.useMutation.mockImplementation((options) => {
            return {mutate: mockMutateCreate, isPending: false};
        });

        render(<EditProductItemsModal productData={mockProductData}/>);

        const createBtn = screen.getByText('Crear');
        fireEvent.click(createBtn);

        expect(mockMutateCreate).toHaveBeenCalledWith({
            serialNumber: 'Nou numero serie',
            status: 'OPERATIONAL'
        });
    });

    test('calls update mutation saved', () => {
        const mockItems = [{serialNumber: 'Antic num serie', status: 'NON_OPERATIONAL'}];

        ReactQuery.useQuery.mockReturnValue({data: mockItems, isLoading: false});
        itemService.updateItem.mockResolvedValue({});

        const mockUpdateFn = jest.fn();
        ReactQuery.useMutation.mockReturnValueOnce({mutate: jest.fn(), isPending: false})
            .mockReturnValueOnce({mutate: mockUpdateFn, isPending: false});

        render(<EditProductItemsModal productData={mockProductData}/>);

        const updateBtn = screen.getByText('Save Update');
        fireEvent.click(updateBtn);

        expect(mockUpdateFn).toHaveBeenCalledWith({
            serialNumber: 'Antic num serie',
            status: 'OPERATIONAL'
        });
    });

    test('invalidates queries on save', async () => {
        ReactQuery.useQuery.mockReturnValue({data: [], isLoading: false});

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return {mutate: jest.fn(), isPending: false};
        });

        render(<EditProductItemsModal productData={mockProductData}/>);
        mutationOptions.onSuccess();
        expect(mockInvalidateQueries).toHaveBeenCalledWith({
            queryKey: ['productItems', mockProductData.id]
        });
    });

    test('shows toast on error', () => {
        ReactQuery.useQuery.mockReturnValue({data: [], isLoading: false});

        let mutationOptions;
        ReactQuery.useMutation.mockImplementation((options) => {
            mutationOptions = options;
            return {mutate: jest.fn(), isPending: false};
        });

        render(<EditProductItemsModal productData={mockProductData}/>);

        const errorMsg = "fail";
        mutationOptions.onError(errorMsg);

        expect(toast.show).toHaveBeenCalledWith(
            expect.stringContaining(errorMsg),
            'error'
        );
    });
});