import { notificationHttp } from './httpService';

export async function fetchNotifications(userId, { page = 0, size = 20 } = {}) {
  try {
    const response = await notificationHttp.get(`/api/users/${userId}/notifications`, {
      params: { page, size },
      withCredentials: true
    });
    return response.data;
  } catch (err) {
    throw new Error('Error carregant notificacions', { cause: err } );
  }
}

export async function fetchUnreadCount(userId) {
  try {
    const response = await notificationHttp.get(`/api/users/${userId}/notifications/unread-count`, { withCredentials: true });
    const body = response.data;
    if (typeof body === 'object' && body !== null && 'count' in body) return body.count;
    if (typeof body === 'number') return body;
    return 0;
  } catch {
    return 0;
  }
}

export async function deleteNotification(userId, notificationId) {
  try {
    await notificationHttp.delete(`/api/users/${userId}/notifications/${notificationId}`, { withCredentials: true });
  } catch {
    throw new Error('Error borrant notificacions');
  }
}


export async function markNotificationRead(userId, notificationId, read = true) {
  try {
    const response = await notificationHttp.patch(
      `/api/users/${userId}/notifications/${notificationId}`,
      { read },
      { withCredentials: true }
    );
    return response.data;
  } catch {
    throw new Error('Error marcant notificació');
  }
}
