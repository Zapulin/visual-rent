import {catalogHttp} from './httpService';
import {getCategories, readCategory} from "./categoryService";

jest.mock('./httpService', () => ({
    catalogHttp: {
        get: jest.fn(),
    },
}));

describe('Category service', () => {
    afterEach(() => {
        jest.clearAllMocks();
    });

    // call to getCategories
    describe('getCategories', () => {
        it('should fetch root categories when no parent ID is provided', async () => {
            const mockCategories = [{id: 1, name: 'Electronics'}];
            const mockResponse = {data: mockCategories};
            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await getCategories();

            expect(catalogHttp.get).toHaveBeenCalledWith('/categories/search');
            expect(result).toEqual(mockCategories);
        });

        it('should fetch subcategories when a parent ID is provided', async () => {
            const parentId = 5;
            const mockSubcategories = [{id: 10, name: 'Laptops'}];
            const mockResponse = {data: mockSubcategories};
            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await getCategories(parentId);

            expect(catalogHttp.get).toHaveBeenCalledWith(`/categories/search?parentId=${parentId}`);
            expect(result).toEqual(mockSubcategories);
        });
    });

    // call to readCategory
    describe('readCategory', () => {
        it('should fetch a single category by ID', async () => {
            const categoryId = 42;
            const mockCategory = { id: 42, name: 'Camara' };
            const mockResponse = { data: mockCategory };

            catalogHttp.get.mockResolvedValue(mockResponse);

            const result = await readCategory(categoryId);

            expect(catalogHttp.get).toHaveBeenCalledWith(`/categories/${categoryId}`);
            expect(result).toEqual(mockCategory);
        });
    });
})