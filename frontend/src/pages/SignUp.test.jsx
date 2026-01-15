import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import SignUp from './SignUp';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import * as signupService from '../services/signupService';
import { useNavigate } from 'react-router-dom';

jest.mock('../services/signupService', () => ({
    __esModule: true,
    signup: jest.fn(),
}));

jest.mock('react-router-dom', () => ({
    ...jest.requireActual('react-router-dom'),
    useNavigate: jest.fn(),
}));

const mockNavigate = jest.fn();

const renderWithProviders = (ui) => {
    const client = new QueryClient({
        defaultOptions: {
            queries: { retry: false },
            mutations: { retry: false },
        },
    })
    return render(
        <QueryClientProvider client={client}>
            {ui}
        </QueryClientProvider>
    );
};

describe('SignUp Component', () => {

    beforeEach(() => {
        jest.clearAllMocks();
        useNavigate.mockReturnValue(mockNavigate);
        jest.useFakeTimers();
        signupService.signup.mockResolvedValue({});
    });

    afterEach(() => {
        jest.useRealTimers();
    });

    test('should render all fields and the title', () => {
        renderWithProviders(<SignUp />);
        expect(screen.getByRole('heading', { name: /registre/i })).toBeInTheDocument();
        expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /registrar/i })).toBeInTheDocument();
    });

    test('should catch state properly from inputs', () => {
        renderWithProviders(<SignUp />);
        const emailInput = screen.getByLabelText(/email/i);
        const nameInput = screen.getByLabelText(/nom complet/i);
        fireEvent.change(emailInput, { target: { value: 'test@uoc.edu' } });
        fireEvent.change(nameInput, { target: { value: 'Test Name' } });
        expect(emailInput.value).toBe('test@uoc.edu');
        expect(nameInput.value).toBe('Test Name');
    });

    test('handles successful registration and redirects to login', async () => {
        renderWithProviders(<SignUp />);
        fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'success@test.com' } });
        fireEvent.change(screen.getByLabelText(/contrasenya/i), { target: { value: 'pass123' } });

        fireEvent.click(screen.getByRole('button', { name: /registrar/i }));

        await waitFor(() => {
            expect(signupService.signup).toHaveBeenCalled();
            expect(screen.getByText('Usuari creat correctament!')).toBeInTheDocument();
        });

        jest.advanceTimersByTime(2000);
        expect(mockNavigate).toHaveBeenCalledWith('/login');
    });

    test('should show alert for 400 (Email Exists) and cover return branch', async () => {
        const error400 = { status: 400, message: 'L\'email ja existeix' };
        signupService.signup.mockRejectedValue(error400);

        renderWithProviders(<SignUp />);
        fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'existing@test.com' } });
        fireEvent.change(screen.getByLabelText(/contrasenya/i), { target: { value: 'p' } });

        fireEvent.click(screen.getByRole('button', { name: /registrar/i }));

        await waitFor(() => {
            expect(screen.getByText("L'email ja existeix o les dades no son vàlides.")).toBeInTheDocument();
        });
        expect(mockNavigate).not.toHaveBeenCalled();
    });

    test('should show alert for a generic failed request (e.g., 500)', async () => {
        const errorGeneric = { status: 500, message: 'Internal Server Error' };
        signupService.signup.mockRejectedValue(errorGeneric);

        renderWithProviders(<SignUp />);
        fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'fail@test.com' } });
        fireEvent.change(screen.getByLabelText(/contrasenya/i), { target: { value: 'p' } });

        fireEvent.click(screen.getByRole('button', { name: /registrar/i }));

        await waitFor(() => {
            expect(screen.getByText('Error al registrar: Internal Server Error')).toBeInTheDocument();
        });
    });

    test('should show generic error message if error object lacks message property', async () => {
        // Simula un error sense missatge explícit
        const errorNoMessage = { status: 500 }; 
        signupService.signup.mockRejectedValue(errorNoMessage);

        renderWithProviders(<SignUp />);
        fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'failnomessage@test.com' } });
        fireEvent.change(screen.getByLabelText(/contrasenya/i), { target: { value: 'p' } });

        fireEvent.click(screen.getByRole('button', { name: /registrar/i }));

        await waitFor(() => {
            // Espera el missatge de reserva definit al component
            expect(screen.getByText('Error al registrar: Error desconegut. Intenta-ho de nou.')).toBeInTheDocument();
        });
    });

    test('should disable button and show loading state when submitting', async () => {
        // Mock que mai es resol per mantenir l'estat isPending
        signupService.signup.mockReturnValue(new Promise(() => {})); 

        renderWithProviders(<SignUp />);
        const registerButton = screen.getByRole('button', { name: /registrar/i });
        fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'loading@test.com' } });
        fireEvent.change(screen.getByLabelText(/contrasenya/i), { target: { value: 'loadingpass' } });

        fireEvent.click(registerButton);

        // El botó canvia a l'estat de càrrega
        expect(registerButton).toBeDisabled();
        expect(screen.getByText(/registrant\.\.\./i)).toBeInTheDocument();
        
        expect(mockNavigate).not.toHaveBeenCalled();
    });
});