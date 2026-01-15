import React, { useEffect, useState } from 'react';
import PropTypes from 'prop-types';
import { fetchNotifications, deleteNotification } from '../services/notificationService';

export default function NotificationsDropdown({ userId, onClose }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    fetchNotifications(userId, { page: 0, size: 10 }).then(data => {
      if (!mounted) return;
      setNotifications(data || []);
    }).catch(() => setNotifications([])).finally(() => mounted && setLoading(false));

    return () => { mounted = false; };
  }, [userId]);

  const onDelete = async (id) => {
    const previous = notifications;
    setNotifications(prev => prev.filter(n => n.id !== id));
    try {
      await deleteNotification(userId, id);
    } catch (err) {
      setNotifications(previous);
      alert('No s\'ha pogut eliminar la notificació', err);
    }
  };

  return (
    <div className="p-3">
      <div className="flex justify-between items-center mb-2">
        <strong>Notificacions</strong>
        <button onClick={onClose} aria-label="Tancar" className="text-sm text-gray-600">Tancar</button>
      </div>

      {loading && <div className="text-sm text-gray-600">Carregant...</div>}

      {!loading && notifications.length === 0 && (
        <div className="text-sm text-gray-600">No tens notificacions</div>
      )}

      <ul className="space-y-2 max-h-64 overflow-auto">
        {notifications.map(n => (
          <li key={n.id} className={`p-2 rounded ${n.read ? 'bg-gray-100' : 'bg-white'}`}>
            <div className="flex justify-between items-start">
              <div>
                <div className="text-sm font-medium">{n.message}</div>
                <div className="text-xs text-gray-500">{new Date(n.createdAt).toLocaleString()}</div>
              </div>
              <div className="ml-2 flex flex-col items-end">
                <button onClick={() => onDelete(n.id)} className="text-xs text-red-600 mt-1">Eliminar</button>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
NotificationsDropdown.propTypes = {
    userId: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
    onClose: PropTypes.func.isRequired,
};
