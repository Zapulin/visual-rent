import React from 'react';
import { render, screen } from '@testing-library/react';
import About from '../pages/About';

jest.mock('../components/TeamMember', () => ({ 
    __esModule: true,
    default: ({ name, role, description }) => (
        <div data-testid="team-member">
            <h3>{name}</h3>
            <p>{role}</p>
            <p>{description}</p>
        </div>
    ),
}));


describe('About Component', () => {

    test('should render the main sections and titles', () => {
        render(<About />);

        expect(screen.getByRole('heading', { name: /qui som/i })).toBeInTheDocument();
        
        expect(screen.getByRole('heading', { name: /el nostre equip/i })).toBeInTheDocument();
        
        expect(screen.getByRole('heading', { name: /els nostres valors/i })).toBeInTheDocument();

        expect(screen.getByText(/som una empresa compromesa amb la innovació/i)).toBeInTheDocument();
    });

    test('should render all 7 team members from the list', () => {
        render(<About />);
        
        const teamMembers = screen.getAllByTestId('team-member');
        expect(teamMembers).toHaveLength(7);

        // Verifica que hi hagi 2 'Desenvolupador Full Stack'
        expect(screen.getAllByText('Desenvolupador Full Stack')).toHaveLength(2);
        
        // Verifica que hi hagi 2 'Desenvolupador Backend'
        expect(screen.getAllByText('Desenvolupador Backend')).toHaveLength(2);

        expect(screen.getByText('Mario Zappulla')).toBeInTheDocument();
        expect(screen.getByText('Zakaria Akarouch')).toBeInTheDocument();
        expect(screen.getByText(/centrat en documentar i garantir la qualitat/i)).toBeInTheDocument();
    });

    test('should render all three core values', () => {
        render(<About />);
        
        expect(screen.getByRole('heading', { name: /innovació/i, level: 3 })).toBeInTheDocument();
        expect(screen.getByRole('heading', { name: /qualitat/i, level: 3 })).toBeInTheDocument();
        expect(screen.getByRole('heading', { name: /confiança/i, level: 3 })).toBeInTheDocument();

        expect(screen.getByText(/mantenim els més alts estàndards en tot el que fem/i)).toBeInTheDocument();
    });
});