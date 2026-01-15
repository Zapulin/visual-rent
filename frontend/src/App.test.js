import { render, screen } from '@testing-library/react';
import App from './App';

jest.mock('./routes/AppRoutes', () => () => <div data-testid="mock-routes">Mocked Routes</div>);
jest.mock('./components/AuthProvider', () => ({
    AuthProvider: ({ children }) => <div data-testid="mock-auth">{children}</div>
}));

test('renders App with all providers', () => {
    render(<App />);
    expect(screen.getByText('Mocked Routes')).toBeInTheDocument();
    expect(screen.getByTestId('mock-auth')).toBeInTheDocument();
});