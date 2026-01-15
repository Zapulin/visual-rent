import {catalogHttp} from "./httpService";

// @returns {Promise<Number>} The ID of the created product.
export const createItem = async (productId, serialNumber) => {
    const response = await catalogHttp.post('/items', {productId, serialNumber}, { withCredentials: true });

    if (response.status !== 201) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error creating item.');
    }

    return response.data;
};

export const updateItem = async (serialNumber, operational) => {
    const response = await catalogHttp.patch(`/items/${serialNumber}`, operational, { withCredentials: true, headers: {'Content-Type': 'application/json'} });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error updating item.');
    }
};