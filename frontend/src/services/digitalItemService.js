import { digitalHttp } from './httpService';

export const getAllDigitalItems = async () => {
  const response = await digitalHttp.get('/digitalItem/allItems', { withCredentials: true });
  return response.data;
};

export const approveDigitalItem = async (id) => {
  const response = await digitalHttp.patch(`/digitalItem/approveDigitalItem/${id}`, {}, { withCredentials: true });
  return response.data;
};

export const rejectDigitalItem = async (id) => {
  const response = await digitalHttp.patch(`/digitalItem/rejectDigitalItem/${id}`, {}, { withCredentials: true });
  return response.data;
};