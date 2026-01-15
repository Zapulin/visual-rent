import { userHttp } from "./httpService";

export const getUserById = async (userId) => {
    const response = await userHttp.get(`/users/${userId}`, {
        withCredentials: true
    });
    return response.data;
};

export const updateUser = async (userId, userData) => {
    const response = await userHttp.put(`/users/${userId}`, userData, {
        withCredentials: true
    });
    return response.data;
};
