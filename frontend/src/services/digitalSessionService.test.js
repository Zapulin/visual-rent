import { digitalHttp } from './httpService';
import {
  getAllDigitalSessions,
  getSessionsByUser,
  createSession,
  getDigitalSessionById,
  getDigitalItemsBySession,
  addDigitalItem
} from './digitalSessionService';

jest.mock('./httpService', () => ({
  digitalHttp: {
    get: jest.fn(),
    post: jest.fn(),
  },
}));

describe('digitalSessionService', () => {
  afterEach(() => {
    jest.clearAllMocks();
  });

  it('getAllDigitalSessions returns data', async () => {
    const mockData = [{ id: 1 }];
    digitalHttp.get.mockResolvedValue({ data: mockData });
    const result = await getAllDigitalSessions();
    expect(digitalHttp.get).toHaveBeenCalledWith('/digital/allDigital', { withCredentials: true });
    expect(result).toEqual(mockData);
  });

  it('getSessionsByUser returns data', async () => {
    const mockData = [{ id: 2 }];
    digitalHttp.get.mockResolvedValue({ data: mockData });
    const email = 'test@example.com';
    const result = await getSessionsByUser(email);
    expect(digitalHttp.get).toHaveBeenCalledWith(`/digital/digitalByUser?email=${encodeURIComponent(email)}`, { withCredentials: true });
    expect(result).toEqual(mockData);
  });

  it('createSession posts data', async () => {
    const sessionData = { description: 'desc' };
    digitalHttp.post.mockResolvedValue({ data: { id: 3 } });
    const result = await createSession(sessionData);
    expect(digitalHttp.post).toHaveBeenCalledWith('/digital/createDigital', sessionData, { withCredentials: true });
    expect(result).toEqual({ id: 3 });
  });

  it('getDigitalSessionById returns data', async () => {
    digitalHttp.get.mockResolvedValue({ data: { id: 4 } });
    const result = await getDigitalSessionById(4);
    expect(digitalHttp.get).toHaveBeenCalledWith('/digital/4', { withCredentials: true });
    expect(result).toEqual({ id: 4 });
  });

  it('getDigitalItemsBySession returns data', async () => {
    digitalHttp.get.mockResolvedValue({ data: [{ id: 5 }] });
    const result = await getDigitalItemsBySession(5);
    expect(digitalHttp.get).toHaveBeenCalledWith('/digitalItem/digitalItemBySession?digitalSessionId=5', { withCredentials: true });
    expect(result).toEqual([{ id: 5 }]);
  });

  it('addDigitalItem posts data', async () => {
    const itemData = { description: 'item' };
    digitalHttp.post.mockResolvedValue({ data: { id: 6 } });
    const result = await addDigitalItem(itemData);
    expect(digitalHttp.post).toHaveBeenCalledWith('/digitalItem/addItem', itemData, { withCredentials: true });
    expect(result).toEqual({ id: 6 });
  });
});
