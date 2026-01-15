import { fetchNotifications, fetchUnreadCount, deleteNotification, markNotificationRead } from './notificationService';
import { notificationHttp } from './httpService';

jest.mock('./httpService', () => ({
  notificationHttp: {
    get: jest.fn(),
    delete: jest.fn(),
    patch: jest.fn()
  }
}));

afterEach(() => { jest.resetAllMocks(); });

test('fetchNotifications returns data', async () => {
  notificationHttp.get.mockResolvedValueOnce({ data: [{ id: 1, message: 'hi' }] });
  const res = await fetchNotifications(5, { page:0, size:10 });
  expect(res).toEqual([{ id: 1, message: 'hi' }]);
});

test('fetchUnreadCount handles object response', async () => {
  notificationHttp.get.mockResolvedValueOnce({ data: { count: 3 } });
  const c = await fetchUnreadCount(5);
  expect(c).toBe(3);
});

test('fetchUnreadCount handles number response', async () => {
  notificationHttp.get.mockResolvedValueOnce({ data: 4 });
  const c = await fetchUnreadCount(5);
  expect(c).toBe(4);
});

test('deleteNotification throws on non-ok', async () => {
  notificationHttp.delete.mockRejectedValueOnce(new Error('fail'));
  await expect(deleteNotification(5, 1)).rejects.toThrow();
});

test('markNotificationRead throws on non-ok', async () => {
  notificationHttp.patch.mockRejectedValueOnce(new Error('fail'));
  await expect(markNotificationRead(5, 1, true)).rejects.toThrow();
});
