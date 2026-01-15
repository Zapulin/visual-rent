import React from 'react';
import {fireEvent, render, screen} from '@testing-library/react';
import ProductForm from './ProductForm';
import * as ReactQuery from '@tanstack/react-query';
import * as Router from 'react-router-dom';

jest.mock('../services/categoryService');

jest.mock('../components/FormSection', () => ({
    FormSection: ({title, children}) => (
        <div data-testid="form-section">
            <h3>{title}</h3>
            {children}
        </div>
    )
}));

jest.mock('@tanstack/react-query', () => ({
    useQuery: jest.fn(),
}));

jest.mock('react-router-dom', () => ({
    useNavigate: jest.fn(),
}));

describe('ProductForm', () => {
    const mockOnSubmit = jest.fn();
    const mockNavigate = jest.fn();

    const mockCategories = [
        {id: 1, name: 'Electronics'},
        {id: 2, name: 'Furniture'}
    ];

    const mockSubcategories = [
        {id: 11, name: 'Laptops', parentId: 1},
        {id: 12, name: 'Phones', parentId: 1}
    ];

    beforeEach(() => {
        jest.clearAllMocks();
        Router.useNavigate.mockReturnValue(mockNavigate);

        ReactQuery.useQuery.mockImplementation(({queryKey}) => {
            const key = queryKey[0];
            if (key === 'categories') {
                return {data: mockCategories, isLoading: false};
            }
            if (key === 'subcategories') {
                const parentId = queryKey[1];
                if (parentId === 1) return {data: mockSubcategories, isLoading: false};
                return {data: [], isLoading: false};
            }
            return {data: null, isLoading: false};
        });
    });

    test('renders form with empty values', () => {
        render(<ProductForm onSubmit={mockOnSubmit} submitLabel="Create"/>);

        expect(screen.getByLabelText(/nom/i)).toHaveValue('');
        expect(screen.getByLabelText(/descripció/i)).toHaveValue('');
        expect(screen.getByLabelText(/marca/i)).toHaveValue('');
        expect(screen.getByLabelText(/model/i)).toHaveValue('');
        expect(screen.getByPlaceholderText('0.00')).toHaveValue(null);

        expect(screen.getByTestId('categoria-select')).toHaveValue('0');
        expect(screen.queryByTestId('subcategoria-select')).not.toBeInTheDocument();

        expect(screen.getByRole('button', {name: 'Create'})).toBeInTheDocument();
    });

    test('renders form with initial values', () => {
        const initialValues = {
            name: 'Existing Product',
            description: 'Desc',
            brand: 'BrandX',
            model: 'ModelY',
            dailyPrice: 10.50,
            categoryId: 1,
            subCategoryId: 11
        };

        render(<ProductForm initialValues={initialValues} onSubmit={mockOnSubmit} submitLabel="Update"/>);

        expect(screen.getByLabelText(/nom/i)).toHaveValue('Existing Product');
        expect(screen.getByLabelText(/descripció/i)).toHaveValue('Desc');
        expect(screen.getByLabelText(/marca/i)).toHaveValue('BrandX');
        expect(screen.getByLabelText(/model/i)).toHaveValue('ModelY');
        expect(screen.getByPlaceholderText('0.00')).toHaveValue(10.50);

        expect(screen.getByTestId('categoria-select')).toHaveValue('1');
        expect(screen.getByTestId('subcategoria-select')).toHaveValue('11');

        expect(screen.getByRole('button', {name: 'Update'})).toBeInTheDocument();
    });

    test('updates fields and calls onSubmit', () => {
        render(<ProductForm onSubmit={mockOnSubmit} submitLabel="Save"/>);

        fireEvent.change(screen.getByLabelText(/nom/i), {target: {value: 'Canon EOS'}});
        fireEvent.change(screen.getByLabelText(/descripció/i), {target: {value: 'BOn estat'}});
        fireEvent.change(screen.getByLabelText(/marca/i), {target: {value: 'Canon'}});
        fireEvent.change(screen.getByLabelText(/model/i), {target: {value: 'EOS 9000D'}});
        fireEvent.change(screen.getByPlaceholderText('0.00'), {target: {value: '20.00'}});

        const categorySelect = screen.getByTestId('categoria-select');
        fireEvent.change(categorySelect, {target: {value: '1'}});

        const subcategorySelect = screen.getByTestId('subcategoria-select');
        fireEvent.change(subcategorySelect, {target: {value: '11'}});

        const submitBtn = screen.getByRole('button', {name: 'Save'});
        fireEvent.click(submitBtn);

        expect(mockOnSubmit).toHaveBeenCalledWith({
            name: 'Canon EOS',
            description: 'BOn estat',
            brand: 'Canon',
            model: 'EOS 9000D',
            dailyPrice: '20.00',
            categoryId: 11
        });
    });

    test('uses parent category if no subcategory is selected', () => {
        render(<ProductForm onSubmit={mockOnSubmit} submitLabel="Save"/>);

        const categorySelect = screen.getByTestId('categoria-select');
        fireEvent.change(categorySelect, {target: {value: '2'}});

        fireEvent.change(screen.getByLabelText(/nom/i), {target: {value: 'Test'}});

        const submitBtn = screen.getByRole('button', {name: 'Save'});
        fireEvent.click(submitBtn);

        expect(mockOnSubmit).toHaveBeenCalledWith(expect.objectContaining({
            categoryId: 2
        }));
    });

    test('resets subcategory when category changes', () => {
        const initialValues = {categoryId: 1, subCategoryId: 11};
        render(<ProductForm initialValues={initialValues} onSubmit={mockOnSubmit} submitLabel="Save"/>);

        const categorySelect = screen.getByTestId('categoria-select');
        expect(screen.getByTestId('subcategoria-select')).toBeInTheDocument();

        fireEvent.change(categorySelect, {target: {value: '2'}});

        expect(screen.queryByTestId('subcategoria-select')).not.toBeInTheDocument();
    });

    test('disables submit button when editing', () => {
        const initialValues = {name: 'Original'};
        render(<ProductForm initialValues={initialValues} onSubmit={mockOnSubmit} requireDirty={true}
                            submitLabel="Save"/>);

        const submitBtn = screen.getByRole('button', {name: 'Save'});
        expect(submitBtn).toBeDisabled();

        fireEvent.change(screen.getByLabelText(/nom/i), {target: {value: 'Changed'}});
        expect(submitBtn).toBeEnabled();
    });

    test('shows loading on save', () => {
        render(<ProductForm onSubmit={mockOnSubmit} isPending={true} loadingLabel="Saving..."/>);

        const submitBtn = screen.getByTestId('submit-button');
        expect(submitBtn).toBeDisabled();
        expect(submitBtn).toHaveTextContent('Saving...');
    });

    test('navigates back', () => {
        render(<ProductForm onSubmit={mockOnSubmit} submitLabel="Save"/>);

        const cancelBtn = screen.getByText('Tornar');
        fireEvent.click(cancelBtn);

        expect(mockNavigate).toHaveBeenCalledWith(-1);
    });
});