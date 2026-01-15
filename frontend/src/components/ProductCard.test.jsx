import React from 'react';
import {render, screen, fireEvent, waitFor} from '@testing-library/react';
import ProductCard from './ProductCard';
import { MemoryRouter } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { useAuth } from "./AuthProvider";
import * as productService from '../services/productService';
import * as alertService from "../services/alertService";
import {toast} from "./Toast";

jest.mock("./AuthProvider", () => ({
    useAuth: jest.fn(),
}));
jest.mock("../services/alertService", () => ({
    createAlert: jest.fn(),
}));
jest.mock("./Toast", () => ({
    toast: {
        show: jest.fn(),
    }
}));
const mockNavigate = jest.fn();
jest.mock("react-router-dom", () => ({
    ...jest.requireActual("react-router-dom"),
    useNavigate: () => mockNavigate,
}));

describe('ProductCard', () => {
    let queryClient;

    beforeEach(() => {
        queryClient = new QueryClient({
            defaultOptions: { queries: { retry: false } }
        });
        jest.clearAllMocks();
    });

    const renderComponent = (ui) => {
        return render(
            <QueryClientProvider client={queryClient}>
                <MemoryRouter>
                    {ui}
                </MemoryRouter>
            </QueryClientProvider>
        );
    };

    it('renders name, category, price and available indicator', () => {
        useAuth.mockReturnValue({
            isAuthenticated: true,
            user: { id: 1, role: 'USER' }
        });

        renderComponent(
            <ProductCard
                id={1}
                name="Test Product"
                category="Category A"
                price="10 €/día"
                dailyPrice={10}
                imageUrl="test-image.png"
                available={true}
                showAvailability={true}
                startDate="2025-01-01"
                endDate="2025-01-02"
            />
        );

        expect(screen.getByText('Test Product')).toBeInTheDocument();
        expect(screen.getByText('Category A')).toBeInTheDocument();
        expect(screen.getByText('10 €/día')).toBeInTheDocument();
        expect(screen.getByText('Available')).toBeInTheDocument();

        const dot = document.querySelector('.bg-green-400');
        expect(dot).toBeInTheDocument();

        const btn = screen.getByRole('button', {name: /Add Test Product to cart/i});
        expect(btn).toBeInTheDocument();
    });

    it('shows Rented when available is false and cart button is NOT present', () => {
        useAuth.mockReturnValue({
            isAuthenticated: true,
            user: { id: 1, role: 'USER' }
        });

        renderComponent(
            <ProductCard
                id={1}
                name="Test Product"
                category="Category A"
                price="10 €/día"
                dailyPrice={10}
                imageUrl="test-image.png"
                available={false}
                showAvailability={true}
                startDate="2025-01-01"
                endDate="2025-01-02"
            />
        );

        expect(screen.getByText('Rented')).toBeInTheDocument();

        const dot = document.querySelector('.bg-red-400');
        expect(dot).toBeInTheDocument();

        expect(
            screen.queryByRole('button', { name: /Add Test Product to cart/i })
        ).not.toBeInTheDocument();
    });

    it('opens modal, shows serial, days and total and calls onConfirmAdd on confirm', async () => {
        useAuth.mockReturnValue({
            isAuthenticated: true,
            user: { id: 1, role: 'USER' }
        });

        const spy = jest.spyOn(productService, 'getProductItems').mockResolvedValue([{ serialNumber: 'SN-TEST-1' }]);
        const onConfirm = jest.fn();

        const { findByText, findByRole } = renderComponent(
            <ProductCard
                id={5}
                name="Camera Test"
                category="Photo"
                price="15 €/día"
                dailyPrice={15}
                imageUrl="img.png"
                available={true}
                showAvailability={true}
                startDate={'2026-01-01'}
                endDate={'2026-01-03'}
                onConfirmAdd={onConfirm}
            />
        );

        const cartBtn = document.querySelector('[aria-label="Add Camera Test to cart"]');
        expect(cartBtn).toBeTruthy();

        fireEvent.click(cartBtn);

        expect(await findByText(/Resum de la compra/i)).toBeInTheDocument();
        expect(await findByText(/SN-TEST-1/)).toBeInTheDocument();
        expect(await findByText('3')).toBeInTheDocument();
        expect(await findByText(/45.00/)).toBeInTheDocument();

        const confirmBtn = await findByRole('button', { name: /Confirmar/i });
        fireEvent.click(confirmBtn);

        expect(onConfirm).toHaveBeenCalledWith(5, 'Camera Test', '2026-01-01', '2026-01-03');

        spy.mockRestore();
    });

    it('handles create alert', async () => {
        useAuth.mockReturnValue({ isAuthenticated: true, user: { id: 99 } });

        alertService.createAlert.mockResolvedValue({ success: true });

        renderComponent(
            <ProductCard
                id={1} name="Rented Item" available={false} subscribed={false}
                startDate="2025-01-01" endDate="2025-01-05"
            />
        );

        const subBtn = screen.getByRole('button');
        fireEvent.click(subBtn);

        await waitFor(() => {
            expect(alertService.createAlert).toHaveBeenCalledWith(1, 99, "2025-01-01", "2025-01-05");
            expect(toast.show).toHaveBeenCalledWith(expect.stringMatching(/subscrit correctament/i), 'success');
        });
    });

    it('handles error in create alert', async () => {
        useAuth.mockReturnValue({ isAuthenticated: true, user: { id: 99 } });

        const errorMsg = "Network Error";
        alertService.createAlert.mockRejectedValue(new Error(errorMsg));

        renderComponent(
            <ProductCard
                id={1} name="Rented Item" available={false} subscribed={false}
                startDate="2025-01-01" endDate="2025-01-05"
            />
        );

        const subBtn = screen.getByRole('button');
        fireEvent.click(subBtn);

        await waitFor(() => {
            expect(toast.show).toHaveBeenCalledWith(`Error: ${errorMsg}`, 'error');
        });
    });

    it('redirects to login if unauthenticated when subscribe', () => {
        useAuth.mockReturnValue({
            isAuthenticated: false,
            user: null
        });

        renderComponent(
            <ProductCard
                id={1} name="Rented Item" available={false}
                startDate="2025-01-01" endDate="2025-01-02"
            />
        );

        const subBtn = screen.getByRole('button');
        fireEvent.click(subBtn);

        expect(mockNavigate).toHaveBeenCalledWith("/login");
    });

    it('shows already subscribed', () => {
        useAuth.mockReturnValue({ isAuthenticated: true, user: { id: 1 } });

        renderComponent(
            <ProductCard
                id={1} name="Rented Item" available={false} subscribed={true}
            />
        );

        const greenSpan = document.querySelector('.bg-green-500');
        expect(greenSpan).toBeInTheDocument();

        const subBtn = screen.queryByRole('button');
        expect(subBtn).not.toBeInTheDocument();
    });

    it('handles error when fetching items for modal (Lines 43-44)', async () => {
        useAuth.mockReturnValue({ isAuthenticated: true });

        jest.spyOn(productService, 'getProductItems').mockRejectedValue(new Error("Fetch failed"));

        const alertSpy = jest.spyOn(window, 'alert').mockImplementation(() => {});
        jest.spyOn(console, 'error').mockImplementation(() => {});

        renderComponent(
            <ProductCard id={1} available={true} showAvailability={true} startDate="2025-01-01" endDate="2025-01-02" dailyPrice={10}/>
        );

        fireEvent.click(screen.getByLabelText(/Add/i));

        await waitFor(() => {
            expect(alertSpy).toHaveBeenCalledWith(expect.stringMatching(/No s'ha pogut obtenir/));
        });

        alertSpy.mockRestore();
    });
});