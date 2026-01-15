import { rentalHttp } from './httpService';
import { getRentalsByProductItem, isProductAvailable, createRental } from './rentalService';

jest.mock('./httpService', () => ({
    rentalHttp: {
        get: jest.fn(),
        post: jest.fn()
    }
}));

describe('rentalService', () => {
    afterEach(() => jest.clearAllMocks());

    describe('getRentalsByProductItem', () => {
        it('should return rentals list when status 200', async () => {
            const mockData = [{ id: 1 }];
            rentalHttp.get.mockResolvedValue({ status: 200, data: mockData });

            const response = await getRentalsByProductItem('item1');
            expect(rentalHttp.get).toHaveBeenCalledWith('/rentals/searchByItem/item1');
            expect(response).toEqual(mockData);
        });

        it('should throw when not status 200', async () => {
            rentalHttp.get.mockResolvedValue({ status: 404, data: { message: 'Not found' } });
            await expect(getRentalsByProductItem('item1')).rejects.toThrow('Not found');
        });
    });

    describe('isProductAvailable', () => {
        it('should return true when backend returns true', async () => {
            rentalHttp.post.mockResolvedValue({ status: 200, data: true });
            const response = await isProductAvailable(1, '01/01/2026', '02/01/2026');
            expect(rentalHttp.post).toHaveBeenCalledWith('/rentals/isAvailable', { productId: 1, startDate: '01/01/2026', endDate: '02/01/2026' });
            expect(response).toBe(true);
        });

        it('should throw on non-200', async () => {
            rentalHttp.post.mockResolvedValue({ status: 500, data: { message: 'Err' } });
            await expect(isProductAvailable(1, '01/01/2026', '02/01/2026')).rejects.toThrow('Err');
        });
    });

    describe('createRental', () => {
        it('should return data when 201', async () => {
            rentalHttp.post.mockResolvedValue({ status: 201, data: 42 });
            const payload = { userId: 1, productId: 2, startDate: '01/01/2026', endDate: '02/01/2026' };
            const response = await createRental(payload);
            expect(rentalHttp.post).toHaveBeenCalledWith('/rentals', payload);
            expect(response).toBe(42);
        });

        it('should throw when response is not 200/201', async () => {
            rentalHttp.post.mockResolvedValue({ status: 400, data: { message: 'Bad' } });
            await expect(createRental({})).rejects.toThrow('Bad');
        });
    });
});

