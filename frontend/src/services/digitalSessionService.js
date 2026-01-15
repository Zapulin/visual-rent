import { digitalHttp } from "./httpService";

// Get all digital sessions
export const getAllDigitalSessions = async () => {
  const response = await digitalHttp.get("/digital/allDigital", { withCredentials: true });
  return response.data;
};

// Get sessions for a user by email
export const getSessionsByUser = async (email) => {
  const response = await digitalHttp.get(`/digital/digitalByUser?email=${encodeURIComponent(email)}`, { withCredentials: true });
  return response.data;
};

// Create a new digital session
export const createSession = async (sessionData) => {
  const response = await digitalHttp.post("/digital/createDigital", sessionData, { withCredentials: true });
  return response.data;
};

// Get a digital session by ID
export const getDigitalSessionById = async (sessionId) => {
  const response = await digitalHttp.get(`/digital/${sessionId}`, { withCredentials: true });
  return response.data;
};

// Get digital items for a session
export const getDigitalItemsBySession = async (sessionId) => {
  const response = await digitalHttp.get(`/digitalItem/digitalItemBySession?digitalSessionId=${sessionId}`, { withCredentials: true });
  return response.data;
};

// Add a digital item to a session
export const addDigitalItem = async (itemData) => {
  const response = await digitalHttp.post("/digitalItem/addItem", itemData, { withCredentials: true });
  return response.data;
};
