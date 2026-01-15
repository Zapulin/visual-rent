import {rentalHttp} from "./httpService";

/**
 *
 * @param {string|number} itemId
 * @returns {Promise<List>} The list of rentals for the item.
 */
export const getRentalsByProductItem = async (itemId) => {
    const response = await rentalHttp.get(`/rentals/searchByItem/${itemId}`);

    if (response.status !== 200) {
        const errorData = response.data;
        throw new Error(errorData.message || 'Error rentals.');
    }

    return response.data;
};

/**
 *
 * @param {string|number} productId
 * @param {string} startDate dd/mm/yyyy
 * @param {string} endDate dd/mm/yyyy
 * @returns {Promise<boolean>} true if available
 */
export const isProductAvailable = async (productId, startDate, endDate) => {
    const payload = {
        productId,
        startDate,
        endDate
    };

    const response = await rentalHttp.post(`/rentals/isAvailable`, payload);

    if (response.status !== 200) {
        const errorData = response.data;
        throw new Error(errorData?.message || 'Error checking availability.');
    }

    // backend returns a Boolean
    return response.data === true;
};

/**
 * Create a rental by calling backend POST /rentals
 * payload: { userId, productId, startDate, endDate }
 */
export const createRental = async (payload) => {
    const response = await rentalHttp.post(`/rentals`, payload);

    if (!(response.status === 200 || response.status === 201)) {
        const errorData = response.data;
        throw new Error(errorData?.message || 'Error creating rental.');
    }

    return response.data;
};
