import React from 'react';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import EditProfile from './EditProfile';
import { useAuth } from '../components/AuthProvider';
import { getUserById, updateUser } from '../services/userService';
import { toast } from '../components/Toast';

jest.mock('../components/AuthProvider');
jest.mock('../services/userService');
jest.mock('../components/Toast');
jest.mock('react-router-dom', () => ({
    ...jest.requireActual('react-router-dom'),
    useNavigate: () => jest.fn(),
}));

describe('EditProfile', () => {
    const mockUser = {
        id: 1,
        fullName: 'Test User',
        email: 'test@example.com',
        phoneNumber: '123456789',
        role: 'USER'
    };

    beforeEach(() => {
        useAuth.mockReturnValue({
            user: mockUser,
            loadLogin: jest.fn(),
        });
        getUserById.mockResolvedValue(mockUser);
        toast.show = jest.fn();
    });

    afterEach(() => {
        jest.clearAllMocks();
    });

    it('should render the edit profile form', async () => {
        render(
            <BrowserRouter>
                <EditProfile />
            </BrowserRouter>
        );

        await waitFor(() => {
            expect(screen.getByText('Modificar Dades Personals')).toBeInTheDocument();
        });
    });

    it('should load user data on mount', async () => {
        render(
            <BrowserRouter>
                <EditProfile />
            </BrowserRouter>
        );

        await waitFor(() => {
            expect(getUserById).toHaveBeenCalledWith(1);
        });
    });

    it('should display validation errors when fields are empty', async () => {
        render(
            <BrowserRouter>
                <EditProfile />
            </BrowserRouter>
        );

        await waitFor(() => {
            expect(screen.getByLabelText(/Nom Complet/i)).toBeInTheDocument();
        });

        const fullNameInput = screen.getByLabelText(/Nom Complet/i);
        const emailInput = screen.getByLabelText(/Email/i);
        const phoneInput = screen.getByLabelText(/Telèfon/i);

        fireEvent.change(fullNameInput, { target: { value: '' } });
        fireEvent.change(emailInput, { target: { value: '' } });
        fireEvent.change(phoneInput, { target: { value: '' } });

        const submitButton = screen.getByText('Guardar Canvis');
        fireEvent.click(submitButton);

        await waitFor(() => {
            expect(screen.getByText('El nom complet és obligatori')).toBeInTheDocument();
            expect(screen.getByText("L'email és obligatori")).toBeInTheDocument();
            expect(screen.getByText('El telèfon és obligatori')).toBeInTheDocument();
        });
    });

    it('should submit form with valid data', async () => {
        updateUser.mockResolvedValue({});

        render(
            <BrowserRouter>
                <EditProfile />
            </BrowserRouter>
        );

        await waitFor(() => {
            expect(screen.getByLabelText(/Nom Complet/i)).toBeInTheDocument();
        });

        const fullNameInput = screen.getByLabelText(/Nom Complet/i);
        const emailInput = screen.getByLabelText(/Email/i);
        const phoneInput = screen.getByLabelText(/Telèfon/i);

        fireEvent.change(fullNameInput, { target: { value: 'Updated User' } });
        fireEvent.change(emailInput, { target: { value: 'updated@example.com' } });
        fireEvent.change(phoneInput, { target: { value: '987654321' } });

        const submitButton = screen.getByText('Guardar Canvis');
        fireEvent.click(submitButton);

        await waitFor(() => {
            expect(updateUser).toHaveBeenCalledWith(1, {
                fullName: 'Updated User',
                email: 'updated@example.com',
                phoneNumber: '987654321'
            });
            expect(toast.show).toHaveBeenCalledWith('Dades actualitzades correctament', 'success');
        });
    });
});
