import React from 'react';
import {act, render, screen, waitFor} from '@testing-library/react';
import {toast, ToastContainer} from './Toast';

jest.useFakeTimers();
describe('ToastContainer', () => {
    afterEach(() => {
        jest.clearAllTimers();
        jest.clearAllMocks();
    });

    it('should not show anything', () => {
        render(<ToastContainer/>);
        const toastElement = screen.queryByText(/./i);
        expect(toastElement).toBeNull();
    });

    it('should show the toast message and style', () => {
        render(<ToastContainer/>);
        act(() => {
            toast.show('Operation successful!', 'success');
        });

        const toastMessage = screen.getByText('Operation successful!');
        expect(toastMessage).toBeInTheDocument();
        expect(toastMessage.closest('.alert')).toHaveClass('alert-success');
    });

    it('should hide the toast after 5 seconds', async () => {
        render(<ToastContainer/>);
        // IS there
        act(() => toast.show('Hello world.'));
        expect(screen.getByText('Hello world.')).toBeInTheDocument();
        // After 4.9s is still there
        act(() => jest.advanceTimersByTime(4900));
        expect(screen.getByText('Hello world.')).toBeInTheDocument();
        // After +0.1s not there anymore
        act(() => jest.advanceTimersByTime(200));
        await waitFor(() => {
            expect(screen.queryByText('Hello world.')).not.toBeInTheDocument();
        });
    });
});