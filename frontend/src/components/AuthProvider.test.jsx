import React from 'react';
import {act, render, screen, waitFor} from '@testing-library/react';
import {QueryClient, QueryClientProvider} from '@tanstack/react-query';
import {AuthProvider, useAuth} from './AuthProvider';
import {me} from '../services/loginService';

jest.mock('../services/loginService');

jest.mock('axios', () => ({
    create: () => ({
        post: jest.fn(),
        get: jest.fn(),
        interceptors: {
            request: {use: jest.fn(), eject: jest.fn()},
            response: {use: jest.fn(), eject: jest.fn()}
        }
    })
}));

const localStorageMock = (() => {
    let store = {};
    return {
        getItem: jest.fn((key) => store[key] || null),
        setItem: jest.fn((key, value) => {
            store[key] = value.toString();
        }),
        removeItem: jest.fn((key) => {
            delete store[key];
        }),
        clear: jest.fn(() => {
            store = {};
        }),
    };
})();

Object.defineProperty(window, 'localStorage', {
    value: localStorageMock,
});

const DummyChildren = () => {
    const {user, isAuthenticated, isLoading, isError, logout, loadLogin} = useAuth();

    if (isLoading) return <div>Loading...</div>;
    if (isError) return <div>Error detected</div>;

    return (
        <div>
            <div data-testid="auth-status">{isAuthenticated ? 'Authenticated' : 'anon'}</div>
            <div data-testid="user-email">{user ? user.email : 'error'}</div>
            <button onClick={() => loadLogin({email: 'user@uoc.edu'})}>User Login</button>
            <button onClick={logout}>Logout</button>
        </div>
    );
};

// copy from NewProduct test
const createTestWrapper = () => {
    const queryClient = new QueryClient({
        defaultOptions: {
            queries: {
                retry: false,
            },
        },
    });

    return ({children}) => (
        <QueryClientProvider client={queryClient}>
            <AuthProvider>{children}</AuthProvider>
        </QueryClientProvider>
    );
};

describe('AuthProvider', () => {
    beforeEach(() => {
        jest.clearAllMocks();
        localStorageMock.clear();
    });

    it('should show cached info and fetch /me', async () => {
        const storedUser = {email: 'stored@test.com', id: 1};
        localStorageMock.getItem.mockReturnValue(JSON.stringify(storedUser));

        me.mockResolvedValue({data: storedUser});

        const Wrapper = createTestWrapper();
        render(<DummyChildren/>, {wrapper: Wrapper});

        expect(screen.getByTestId('auth-status')).toHaveTextContent('Authenticated');
        expect(screen.getByTestId('user-email')).toHaveTextContent('stored@test.com');
    });

    it('should erase all on failed /me', async () => {
        const error = new Error('Unauthorized');
        me.mockRejectedValue(error);

        localStorageMock.getItem.mockReturnValue(JSON.stringify({email: 'old@test.com'}));

        const Wrapper = createTestWrapper();
        render(<DummyChildren/>, {wrapper: Wrapper});

        await waitFor(() => {
            expect(screen.getByText('Error detected')).toBeInTheDocument();
        });

        await waitFor(() => {
            expect(localStorageMock.removeItem).toHaveBeenCalledWith('user:info');
        });
    });

    it('should update local storage on login', async () => {
        me.mockResolvedValue({data: null});
        const Wrapper = createTestWrapper();
        render(<DummyChildren/>, {wrapper: Wrapper});

        await waitFor(() => expect(screen.getByTestId('auth-status')).toHaveTextContent('anon'));

        const loginBtn = screen.getByText('User Login');
        act(() => {
            loginBtn.click();
        });
        await waitFor(() => {
            expect(screen.getByTestId('user-email')).toHaveTextContent('user@uoc.edu');
        });
    });
});