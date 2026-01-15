import {fireEvent, render, screen, waitFor} from '@testing-library/react';
import Login from './Login';
import {QueryClient, QueryClientProvider} from '@tanstack/react-query';
import * as loginService from '../services/loginService';
import {useAuth} from '../components/AuthProvider';
import {useNavigate, useSearchParams} from 'react-router-dom';

jest.mock('../services/loginService', () => ({
    __esModule: true,
    login: jest.fn(() => Promise.resolve({}))
}));
jest.mock('../components/AuthProvider', () => ({
    useAuth: jest.fn(),
}));
jest.mock('react-router-dom', () => ({
    ...jest.requireActual('react-router-dom'),
    useNavigate: jest.fn(),
    useSearchParams: jest.fn(),
}));

const mockNavigate = jest.fn();
const mockLoadLogin = jest.fn();

const renderWithProviders = (ui) => {
    const client = new QueryClient({
        defaultOptions: {
            queries: {retry: false},
            mutations: {retry: false},
        },
    })
    return render(
        <QueryClientProvider client={client}>
            {ui}
        </QueryClientProvider>
    );
};

describe('Login Component', () => {

    beforeEach(() => {
        jest.clearAllMocks();
        useNavigate.mockReturnValue(mockNavigate);
        useAuth.mockReturnValue({loadLogin: mockLoadLogin});
        useSearchParams.mockReturnValue([new URLSearchParams()]);
    });

    test('should render', () => {
        renderWithProviders(<Login/>);

        expect(screen.getByRole('heading', {name: /inici de sessió/i})).toBeInTheDocument();
        expect(screen.getByLabelText(/usuari/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/contrasenya/i)).toBeInTheDocument();
        expect(screen.getByRole('button', {name: /iniciar sessió/i})).toBeInTheDocument();
    });

    test('should catch state properly from inputs', () => {
        renderWithProviders(<Login/>);

        const userInput = screen.getByLabelText(/usuari/i);
        const passwordInput = screen.getByLabelText(/contrasenya/i);

        fireEvent.change(userInput, {target: {value: 'testuser@example.com'}});
        fireEvent.change(passwordInput, {target: {value: 'secret123'}});

        expect(userInput.value).toBe('testuser@example.com');
        expect(passwordInput.value).toBe('secret123');
    });

    test('handles successful login', async () => {
        const mockUserResponse = {token: '123', name: 'Test User'};
        loginService.login.mockResolvedValue(mockUserResponse);

        renderWithProviders(<Login/>);

        fireEvent.change(screen.getByLabelText(/usuari/i), {target: {value: 'user'}});
        fireEvent.change(screen.getByLabelText(/contrasenya/i), {target: {value: 'pass'}});

        fireEvent.click(screen.getByRole('button', {name: /iniciar sessió/i}));

        await waitFor(() => {
            expect(loginService.login).toHaveBeenCalledWith({email: 'user', password: 'pass'});
            expect(mockLoadLogin).toHaveBeenCalledWith(mockUserResponse);
            expect(mockNavigate).toHaveBeenCalledWith('/');
        });
    });

    test('should redirect', async () => {
        loginService.login.mockResolvedValue({});

        const params = new URLSearchParams();
        params.set('redirect', '/dashboard');
        useSearchParams.mockReturnValue([params]);

        renderWithProviders(<Login/>);

        fireEvent.change(screen.getByLabelText(/usuari/i), {target: {value: 'u'}});
        fireEvent.change(screen.getByLabelText(/contrasenya/i), {target: {value: 'p'}});
        fireEvent.click(screen.getByRole('button', {name: /iniciar sessió/i}));

        await waitFor(() => {
            expect(mockNavigate).toHaveBeenCalledWith('/dashboard');
        });
    });

    test('should show invalid credentials alert', async () => {
        const error401 = {status: 401, message: 'Unauthorized'};
        loginService.login.mockRejectedValue(error401);

        renderWithProviders(<Login/>);

        fireEvent.click(screen.getByRole('button', {name: /iniciar sessió/i}));

        await waitFor(() => {
            expect(screen.getByText('Usuari o contrasenya incorrectes.')).toBeInTheDocument();
        });
        expect(mockNavigate).not.toHaveBeenCalled();
    });

    test('should show failed requests', async () => {
        const errorGeneric = {status: 500, message: 'Server exploded'};
        loginService.login.mockRejectedValue(errorGeneric);

        renderWithProviders(<Login/>);

        fireEvent.click(screen.getByRole('button', {name: /iniciar sessió/i}));

        await waitFor(() => {
            expect(screen.getByText('Error: Server exploded')).toBeInTheDocument();
        });
    });
});