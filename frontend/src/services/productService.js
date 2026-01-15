import {catalogHttp} from "./httpService";

/**
 *
 * @param productData
 * @returns {Promise<Number>} The ID of the created product.
 */
export const createProduct = async (productData) => {
    const response = await catalogHttp.post('/products', productData, { withCredentials: true });

    if (response.status !== 201) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error creating product.');
    }

    return response.data;
};


// @returns {Promise<productData>} The details of the product.
export const readProduct = async (productId) => {
    const response = await catalogHttp.get(`/products/${productId}`, { withCredentials: true });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error reading product.');
    }

    return response.data;
};

// @returns {Promise<Number>} The ID of the updated product.
export const updateProduct = async (productId, productData) => {
    const response = await catalogHttp.post(`/products/${productId}`, productData, { withCredentials: true });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error editing product.');
    }

    return response.data;
};

export const deleteProduct = async (productId) => {
    const response = await catalogHttp.delete(`/products/${productId}`, { withCredentials: true });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error removing product.');
    }
};

/**
 *
 * @param productId
 * @returns {Promise<List>} List of items for the product.
 */
export const getProductItems = async (productId) => {
    const response = await catalogHttp.get(`/products/${productId}/items`, { withCredentials: true });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error getting product items.');
    }
    return response.data;
};

/**
 *
 * @returns {Promise<List>} The list of the products (catalog).
 */
export const getAllProducts = async () => {
    const response = await catalogHttp.get("/products");

    if (response.status !== 200) {
        const errorData = response.data;
        throw new Error(errorData.message || 'Error obtaining products.');
    }

    return response.data;
}