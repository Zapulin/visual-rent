import { approveDigitalItem, rejectDigitalItem, getAllDigitalItems } from './digitalItemService';
import { digitalHttp } from './httpService';

jest.mock('./httpService', () => ({
  digitalHttp: {
    get: jest.fn(),
    patch: jest.fn(),
  },
}));

describe('digitalItemService', () => {
  afterEach(() => jest.clearAllMocks());

  it('getAllDigitalItems calls correct endpoint', async () => {
    digitalHttp.get.mockResolvedValue({ data: [{ id: 1 }] });
    const result = await getAllDigitalItems();
    expect(digitalHttp.get).toHaveBeenCalledWith('/digitalItem/allItems', { withCredentials: true });
    expect(result).toEqual([{ id: 1 }]);
  });

  it('approveDigitalItem calls correct endpoint', async () => {
    digitalHttp.patch.mockResolvedValue({ data: true });
    const result = await approveDigitalItem(5);
    expect(digitalHttp.patch).toHaveBeenCalledWith('/digitalItem/approveDigitalItem/5', {}, { withCredentials: true });
    expect(result).toBe(true);
  });

  it('rejectDigitalItem calls correct endpoint', async () => {
    digitalHttp.patch.mockResolvedValue({ data: true });
    const result = await rejectDigitalItem(7);
    expect(digitalHttp.patch).toHaveBeenCalledWith('/digitalItem/rejectDigitalItem/7', {}, { withCredentials: true });
    expect(result).toBe(true);
  });
});
