import {catalogHttp} from "./httpService";

export const getCategories = async (categoriaPare) => {
    return catalogHttp.get('/categories/search'+(categoriaPare ? `?parentId=${categoriaPare}` : '')).then(response => response.data);
};

export const readCategory = async (id) => {
    return catalogHttp.get(`/categories/${id}`).then(response => response.data);
};