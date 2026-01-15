import {userHttp} from "./httpService";

// @returns {Promise<Number>} The ID of the created alert.
export const createAlert = async (productId, userId, from, to) => {
    const response = await userHttp.post('/alerts', {
        productId,
        userId,
        from: from,
        to: to
    }, { withCredentials: true });

    if (response.status !== 201) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error subscribing alert.');
    }

    return response.data;
};

export const getAlertsByUserAndInterval = async (userId, from, to) => {
    const response = await userHttp.get(`/alerts/byUserAndInterval?userId=${userId}&fromDate=${from}&toDate=${to}`, { withCredentials: true });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error retrieving alerts.');
    }

    return response.data;
};