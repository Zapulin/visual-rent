import {userHttp} from "./httpService";

// @returns {Promise<String>} The ID Token of the logged in user..
export const login = async (loginData) => {
    const response = await userHttp.post('/auth/login', loginData, {
        withCredentials: true
    });

    if (response.status !== 200) {
        const errorData = await response.data;
        throw new Error(errorData.message || 'Error logging in.');
    }

    return response.data;
};

export const me = async () => {
    return userHttp.get('/auth/me', { withCredentials: true });
};
