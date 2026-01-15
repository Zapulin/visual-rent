import { createItem, updateItem } from './itemService';
import { catalogHttp } from './httpService';

jest.mock('./httpService', () => ({
    catalogHttp: {
        post: jest.fn(),
        patch: jest.fn(),
    },
}));

describe('Item service', () => {
    beforeEach(() => {
        jest.clearAllMocks();
    });

    // Call to createItem
    describe('createItem', () => {
        it('should create an item successfully', async () => {
            const mockResponse = { status: 201, data: { id: 100 } };
            catalogHttp.post.mockResolvedValue(mockResponse);

            const result = await createItem(1, 'SN-123');

            expect(catalogHttp.post).toHaveBeenCalledWith(
                '/items',
                { productId: 1, serialNumber: 'SN-123' },
                { withCredentials: true }
            );
            expect(result).toEqual({ id: 100 });
        });

        it('should throw an error when status is not 201', async () => {
            const mockResponse = { status: 400, data: { message: 'Duplicate serial' } };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(createItem(1, 'SN-123')).rejects.toThrow('Duplicate serial');
        });

        it('should throw a default error message if none provided', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(createItem(1, 'SN-123')).rejects.toThrow('Error creating item.');
        });
    });

    // Call to updateItem
    describe('updateItem', () => {
        it('should update an item successfully', async () => {
            const mockResponse = { status: 200 };
            catalogHttp.patch.mockResolvedValue(mockResponse);

            await updateItem('SN-123', true);

            expect(catalogHttp.patch).toHaveBeenCalledWith(
                '/items/SN-123',
                true,
                {
                    withCredentials: true,
                    headers: { 'Content-Type': 'application/json' }
                }
            );
        });

        it('should throw an error when status is not 200', async () => {
            const mockResponse = { status: 404, data: { message: 'Item not found' } };
            catalogHttp.patch.mockResolvedValue(mockResponse);

            await expect(updateItem('SN-123', false)).rejects.toThrow('Item not found');
        });

        it('should throw a default error message if none provided', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.patch.mockResolvedValue(mockResponse);

            await expect(updateItem('SN-123', false)).rejects.toThrow('Error updating item.');
        });
    });
});