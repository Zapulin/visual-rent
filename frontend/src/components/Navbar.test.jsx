import {render, screen} from '@testing-library/react';
import {BrowserRouter} from 'react-router-dom';
import Navbar from './Navbar';
import {useAuth} from './AuthProvider';

jest.mock('./AuthProvider', () => ({
    useAuth: jest.fn()
}));

const renderWithRouter = (ui) => {
    return render(
        <BrowserRouter>
            {ui}
        </BrowserRouter>
    );
};

describe('Navbar Component', () => {
    beforeEach(() => {
        jest.clearAllMocks();
    });

    test('should render', () => {
        useAuth.mockReturnValue({isAuthenticated: false});

        renderWithRouter(<Navbar/>);

        expect(screen.getByText('Photo&Film4You')).toBeInTheDocument();
        expect(screen.getByText('Home')).toBeInTheDocument();
        expect(screen.getByText('Qui Som')).toBeInTheDocument();
    });

    test('should show to login when logged out', () => {
        useAuth.mockReturnValue({isAuthenticated: false});

        renderWithRouter(<Navbar/>);

        const loginLink = screen.getByText(/iniciar sessió/i);
        expect(loginLink).toBeInTheDocument();
        expect(loginLink).toHaveAttribute('href', '/login');
        expect(screen.queryByText(/tancar sessió/i)).not.toBeInTheDocument();
    });

    test('should show logout on logged in', () => {
        useAuth.mockReturnValue({isAuthenticated: true});

        renderWithRouter(<Navbar/>);

        const logoutLink = screen.getByText(/tancar sessi/i);
        expect(logoutLink).toBeInTheDocument();

        expect(logoutLink.tagName).toBe('BUTTON');

        expect(screen.queryByText(/iniciar sessi/i)).not.toBeInTheDocument();
    });

    test('should show to new product when admin', () => {
        useAuth.mockReturnValue({isAuthenticated: true, user: {role: 'ADMIN'}});

        renderWithRouter(<Navbar/>);

        const newProductLink = screen.getByText(/Alta Producte/i);
        expect(newProductLink).toBeInTheDocument();
        expect(newProductLink).toHaveAttribute('href', '/admin/products/new');
    });

    test('should show content review link for admin', () => {
        useAuth.mockReturnValue({isAuthenticated: true, user: {role: 'ADMIN'}});

        renderWithRouter(<Navbar/>);

        const reviewLink = screen.getByText(/Revisio de Continguts/i);
        expect(reviewLink).toBeInTheDocument();
        expect(reviewLink).toHaveAttribute('href', '/admin/revisio');
    });

    test('should show sessions button for user', () => {
        useAuth.mockReturnValue({isAuthenticated: true, user: {role: 'USER'}});

        renderWithRouter(<Navbar/>);

        const sessionsLink = screen.getByText(/sessions/i);
        expect(sessionsLink).toBeInTheDocument();
        expect(sessionsLink).toHaveAttribute('href', '/sessions');
    });
});