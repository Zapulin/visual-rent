import axios from 'axios';

export const catalogHttp = axios.create({
    baseURL: process.env.REACT_APP_CATALOG_URL
});
export const userHttp = axios.create({
    baseURL: process.env.REACT_APP_USER_URL,
    withCredentials: true
});
export const rentalHttp = axios.create({
    baseURL: process.env.REACT_APP_RENTAL_URL,
    withCredentials: true
});
export const digitalHttp = axios.create({
    baseURL: process.env.REACT_APP_DIGITAL_URL,
    withCredentials: true
});
export const notificationHttp = axios.create({
    baseURL: process.env.REACT_APP_NOTIFICATION_URL,
    withCredentials: true
});