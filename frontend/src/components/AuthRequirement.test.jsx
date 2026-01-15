import React from 'react';
import {render, screen} from '@testing-library/react';
import {MemoryRouter, Route, Routes} from 'react-router-dom';
import {AuthRequirement} from './AuthRequirement';
import {useAuth} from './AuthProvider';

jest.mock('./AuthProvider');
jest.mock('./Forbidden', () => () => <div data-testid="forbidden">Forbidden Access</div>);

describe('AuthRequirement', () => {

    beforeEach(() => {
        jest.clearAllMocks();
    });

    const renderWithRouter = (ui, {initialEntries = ['/protected']} = {}) => {
        return render(
            <MemoryRouter initialEntries={initialEntries}>
                <Routes>
                    <Route path="/login" element={<div>Login Page</div>}/>
                    <Route path="/" element={<div>Home Page</div>}/>
                    <Route path="/custom-redirect" element={<div>Custom Redirect</div>}/>

                    <Route path="/protected" element={ui}>
                        <Route index element={<div>Protected Content</div>}/>
                    </Route>
                </Routes>
            </MemoryRouter>
        );
    };

    it('renders without crashing', () => {
        useAuth.mockReturnValue({
            user: null,
            isAuthenticated: false,
            isLoading: false
        });

        renderWithRouter(<AuthRequirement/>);
    })

    test('returns null when loading', () => {
        useAuth.mockReturnValue({isLoading: true});
        const {container} = renderWithRouter(<AuthRequirement/>);
        expect(container).toBeEmptyDOMElement();
    });

    test('renders outlet when guest-only and not authenticated', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: false, user: null});
        renderWithRouter(<AuthRequirement loggedIn={false}/>);
        expect(screen.getByText('Protected Content')).toBeInTheDocument();
    });

    test('redirects to root when reglar user is authenticated', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: true, user: {role: 'USER'}});
        renderWithRouter(<AuthRequirement loggedIn={false}/>);
        expect(screen.getByText('Home Page')).toBeInTheDocument();
    });

    test('redirects to custom path', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: true, user: {role: 'USER'}});
        renderWithRouter(<AuthRequirement loggedIn={false} redirectTo="/custom-redirect"/>);
        expect(screen.getByText('Custom Redirect')).toBeInTheDocument();
    });

    test('redirects to login when not authenticated', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: false, user: null});
        renderWithRouter(<AuthRequirement/>);
        expect(screen.getByText('Login Page')).toBeInTheDocument();
    });

    test('renders outlet authenticated', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: true, user: {role: 'USER'}});
        renderWithRouter(<AuthRequirement/>);
        expect(screen.getByText('Protected Content')).toBeInTheDocument();
    });

    test('renders outlet role matches user role', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: true, user: {role: 'ADMIN'}});
        renderWithRouter(<AuthRequirement requiredRole="ADMIN"/>);
        expect(screen.getByText('Protected Content')).toBeInTheDocument();
    });

    test('renders forbidden when required rol does not match', () => {
        useAuth.mockReturnValue({isLoading: false, isAuthenticated: true, user: {role: 'USER'}});
        renderWithRouter(<AuthRequirement requiredRole="ADMIN"/>);
        expect(screen.getByTestId('forbidden')).toBeInTheDocument();
        expect(screen.queryByText('Protected Content')).not.toBeInTheDocument();
    });
});