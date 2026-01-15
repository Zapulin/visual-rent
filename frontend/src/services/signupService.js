import { userHttp } from "./httpService";

/**
 * Función para registrar un nuevo usuario.
 * @param {object} userData - Datos del usuario (email, fullName, phoneNumber, password)
 * @returns {Promise<object>} - Respuesta de la API
 */
export const signup = async (userData) => {

    const response = await userHttp.post('/users', userData);

    if (response.status !== 201) {
        const errorData = response.data;
        throw new Error(errorData.message || 'Error al registrar el usuario.');
    }

    return response.data;
};