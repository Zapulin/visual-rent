import { catalogHttp } from './httpService';
import {
    createProduct,
    readProduct,
    updateProduct,
    deleteProduct,
    getProductItems,
    getAllProducts
} from "./productService";

jest.mock('./httpService', () => ({
    catalogHttp: {
        post: jest.fn(),
        get: jest.fn(),
        delete: jest.fn(),
    },
}));

describe('Product service', () => {
    afterEach(() => {
        jest.clearAllMocks();
    });

    // call to createProduct
    describe('createProduct', () => {
        const mockProduct = { name: 'New Product', price: 100 };

        it('should return product ID when creation is successful', async () => {
            const mockResponse = { status: 201, data: 1 };
            catalogHttp.post.mockResolvedValue(mockResponse);

            const result = await createProduct(mockProduct);

            expect(catalogHttp.post).toHaveBeenCalledWith('/products', mockProduct, { withCredentials: true });
            expect(result).toBe(1);
        });

        it('should throw an error when status is not 201', async () => {
            const mockResponse = {
                status: 400,
                data: { message: 'Invalid product data' }
            };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(createProduct(mockProduct)).rejects.toThrow('Invalid product data');
        });

        it('should throw a default error message if response has no message', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(createProduct(mockProduct)).rejects.toThrow('Error creating product.');
        });
    });

    // call to readProduct
    describe('readProduct', () => {
        const productId = 1;

        it('should return product details', async () => {
            const mockData = { id: 1, name: 'Canon eos' };
            const mockResponse = { status: 200, data: mockData };
            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await readProduct(productId);

            expect(catalogHttp.get).toHaveBeenCalledWith(`/products/${productId}`, { withCredentials: true });
            expect(result).toEqual(mockData);
        });

        it('should throw an error on not 200', async () => {
            const mockResponse = { status: 404, data: { message: 'Not found' } };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(readProduct(productId)).rejects.toThrow('Not found');
        });

        it('should throw a default error message', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(readProduct(productId)).rejects.toThrow('Error reading product.');
        });
    });

    // call to updateProduct
    describe('updateProduct', () => {
        const productId = 1;
        const productData = { name: 'Camara nikon' };

        it('should return updated product id', async () => {
            const mockResponse = { status: 200, data: 1 };
            catalogHttp.post.mockResolvedValue(mockResponse);

            const result = await updateProduct(productId, productData);

            expect(catalogHttp.post).toHaveBeenCalledWith(`/products/${productId}`, productData, { withCredentials: true });
            expect(result).toBe(1);
        });

        it('should throw an error when status is not 200', async () => {
            const mockResponse = { status: 400, data: { message: 'Error update' } };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(updateProduct(productId, productData)).rejects.toThrow('Error update');
        });

        it('should throw a default error', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.post.mockResolvedValue(mockResponse);

            await expect(updateProduct(productId, productData)).rejects.toThrow('Error editing product.');
        });
    });

    // call to deleteProduct
    describe('deleteProduct', () => {
        const productId = 1;

        it('should delete product successfully', async () => {
            const mockResponse = { status: 200 };
            catalogHttp.delete.mockResolvedValue(mockResponse);

            await deleteProduct(productId);

            expect(catalogHttp.delete).toHaveBeenCalledWith(`/products/${productId}`, { withCredentials: true });
        });

        it('should throw an error on not 200', async () => {
            const mockResponse = { status: 403, data: { message: 'Fail' } };
            catalogHttp.delete.mockResolvedValue(mockResponse);

            await expect(deleteProduct(productId)).rejects.toThrow('Fail');
        });

        it('should throw a default error message', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.delete.mockResolvedValue(mockResponse);

            await expect(deleteProduct(productId)).rejects.toThrow('Error removing product.');
        });
    });

    // call to getProductItems
    describe('getProductItems', () => {
        const productId = 1;

        it('should return list of items', async () => {
            const mockItems = [{ serialNumber: 'Num1' }, { serialNumber: 'Num2' }];
            const mockResponse = { status: 200, data: mockItems };
            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await getProductItems(productId);

            expect(catalogHttp.get).toHaveBeenCalledWith(`/products/${productId}/items`, { withCredentials: true });
            expect(result).toEqual(mockItems);
        });

        it('should throw an error when status is not 200', async () => {
            const mockResponse = { status: 404, data: { message: 'Product not found' } };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(getProductItems(productId)).rejects.toThrow('Product not found');
        });

        it('should throw a default error message if response has no message', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(getProductItems(productId)).rejects.toThrow('Error getting product items.');
        });
    });

    // call to getAllProducts
    describe('getAllProducts', () => {
        it('should return all products when successful', async () => {
            const mockProducts = [{ id: 1 }, { id: 2 }];
            const mockResponse = { status: 200, data: mockProducts };
            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await getAllProducts();

            expect(catalogHttp.get).toHaveBeenCalledWith('/products');
            expect(result).toEqual(mockProducts);
        });

        it('should throw an error when status is not 200', async () => {
            const mockResponse = { status: 500, data: { message: 'Server error' } };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(getAllProducts()).rejects.toThrow('Server error');
        });

        it('should throw a default error message if response has no message', async () => {
            const mockResponse = { status: 500, data: {} };
            catalogHttp.get.mockResolvedValue(mockResponse);

            await expect(getAllProducts()).rejects.toThrow('Error obtaining products.');
        });
    });
})