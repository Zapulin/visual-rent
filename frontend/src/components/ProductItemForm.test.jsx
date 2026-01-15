import React from 'react';
import {fireEvent, render, screen} from '@testing-library/react';
import ProductItemForm from './ProductItemForm';

describe('ProductItemForm', () => {
    const mockOnSave = jest.fn();

    beforeEach(() => {
        jest.clearAllMocks();
    });

    test('renders correctly', () => {
        const initialData = {serialNumber: 'SN-123', status: 'NON_OPERATIONAL'};

        render(<ProductItemForm initialData={initialData} onSave={mockOnSave}/>);

        const input = screen.getByLabelText(/numero de serie/i);
        const select = screen.getByLabelText(/estat/i);
        const button = screen.getByRole('button', {name: /guardar/i});

        expect(input).toHaveValue('SN-123');
        expect(select).toHaveValue('NON_OPERATIONAL');
        expect(button).toBeDisabled();
    });

    test('enables save button when serial number changes', () => {
        const data = {serialNumber: '', status: 'OPERATIONAL'};
        render(<ProductItemForm initialData={data} onSave={mockOnSave}/>);

        const input = screen.getByLabelText(/numero de serie/i);
        const button = screen.getByRole('button', {name: /guardar/i});

        fireEvent.change(input, {target: {value: 'New-Serial'}});

        expect(button).toBeEnabled();
    });

    test('calls onSave with correct data when submitted', () => {
        const initialData = {serialNumber: 'old num', status: 'OPERATIONAL'};
        render(<ProductItemForm initialData={initialData} onSave={mockOnSave}/>);

        const input = screen.getByLabelText(/numero de serie/i);
        const select = screen.getByLabelText(/estat/i);
        const button = screen.getByRole('button', {name: /guardar/i});

        fireEvent.change(input, {target: {value: 'nou num'}});
        fireEvent.change(select, {target: {value: 'NON_OPERATIONAL'}});
        fireEvent.click(button);

        expect(mockOnSave).toHaveBeenCalledTimes(1);
        expect(mockOnSave).toHaveBeenCalledWith({
            serialNumber: 'nou num',
            status: 'NON_OPERATIONAL'
        });
    });

    test('respects readOnlySerial prop', () => {
        render(<ProductItemForm readOnlySerial={true} onSave={mockOnSave}/>);

        const input = screen.getByLabelText(/numero de serie/i);
        expect(input).toBeDisabled();
    });

    test('respects readOnlyStatus prop', () => {
        render(<ProductItemForm readOnlyStatus={true} onSave={mockOnSave}/>);

        const select = screen.getByLabelText(/estat/i);
        expect(select).toBeDisabled();
    });

    test('disables all inputs and button when isLoading is true', () => {
        render(<ProductItemForm isLoading={true} onSave={mockOnSave}/>);

        expect(screen.getByLabelText(/numero de serie/i)).toBeDisabled();
        expect(screen.getByLabelText(/estat/i)).toBeDisabled();

        const button = screen.getByRole('button');
        expect(button).toBeDisabled();
        expect(button).toHaveTextContent('...');
    });

    test('updates form state when initialData prop changes', () => {
        const {rerender} = render(
            <ProductItemForm initialData={{serialNumber: 'A', status: 'OPERATIONAL'}}/>
        );

        expect(screen.getByLabelText(/numero de serie/i)).toHaveValue('A');

        rerender(
            <ProductItemForm initialData={{serialNumber: 'B', status: 'NON_OPERATIONAL'}}/>
        );

        expect(screen.getByLabelText(/numero de serie/i)).toHaveValue('B');
        expect(screen.getByLabelText(/estat/i)).toHaveValue('NON_OPERATIONAL');
    });
});