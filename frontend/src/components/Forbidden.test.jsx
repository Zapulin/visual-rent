import {render, screen} from "@testing-library/react";
import Forbidden from "./Forbidden";

describe('Forbidden', () => {
    test('renders the forbidden heading', () => {
        render(<Forbidden />);

        const heading = screen.getByRole('heading', {
            name: /forbidden/i,
            level: 1
        });

        expect(heading).toBeInTheDocument();
    });
});