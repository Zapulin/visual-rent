import React from 'react';
import {render, screen} from '@testing-library/react';
import {FormSection} from './FormSection';

describe('FormSection', () => {
    const mockProps = {
        title: 'Informació del producte',
        description: 'Introdueix la informació del producte referent a l\'anunci que es publicarà al catàleg.',
    };

    test('renders title as a level 3 heading and displays description', () => {
        render(
            <FormSection {...mockProps}>
                <div>Child Content</div>
            </FormSection>
        );

        expect(screen.getByRole('heading', {
            name: mockProps.title,
            level: 3
        })).toBeInTheDocument();

        expect(screen.getByText(mockProps.description)).toBeInTheDocument();
    });

    test('renders children correctly', () => {
        render(
            <FormSection {...mockProps}>
                <button>Guarda</button>
                <input placeholder="Nom"/>
            </FormSection>
        );

        expect(screen.getByRole('button', {name: /guarda/i})).toBeInTheDocument();
        expect(screen.getByPlaceholderText('Nom')).toBeInTheDocument();
    });
});