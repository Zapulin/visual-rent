import React, { useEffect, useState } from 'react';
import { getAllDigitalItems, approveDigitalItem, rejectDigitalItem } from '../services/digitalItemService';

const ContentReview = () => {
  const [pendingItems, setPendingItems] = useState([]);
  const [loading, setLoading] = useState(true);

  const handleChangeStatus = async (id, newStatus) => {
    setLoading(true);
    try {
      let result;
      if (newStatus === 'AVAILABLE') {
        result = await approveDigitalItem(id);
      } else if (newStatus === 'NOT_AVAILABLE') {
        result = await rejectDigitalItem(id);
      }
      if (result === true) {
        setPendingItems(prev => prev.filter(item => item.id !== id));
      } else {
        alert('No s\'ha pogut actualitzar l\'estat.');
        console.error('Status update failed:', result);
      }
    } catch (err) {
      alert('Error en la petició.');
      console.error('Error updating status:', err);
    }
    setLoading(false);
  };

  useEffect(() => {
    const fetchPendingItems = async () => {
      setLoading(true);
      try {
        const allItems = await getAllDigitalItems();
        setPendingItems(allItems.filter(item => item.status === 'REVIEW_PENDING'));
      } catch (err) {
        console.error('Error carregant digital items', err);
        setPendingItems([]);
      }
      setLoading(false);
    };
    fetchPendingItems();
  }, []);

  let content;
  if (loading) {
      content = <div>Carregant...</div>;
  } else if (pendingItems.length === 0) {
      content = <div className="text-gray-500">No hi ha contingut pendent de revisió.</div>;
  } else {
      content = <table className="min-w-full bg-white rounded shadow">
          <thead>
          <tr>
              <th className="px-4 py-2 border">ID</th>
              <th className="px-4 py-2 border">Descripció</th>
              <th className="px-4 py-2 border">Link</th>
              <th className="px-4 py-2 border">Lat</th>
              <th className="px-4 py-2 border">Lon</th>
              <th className="px-4 py-2 border">Status</th>
          </tr>
          </thead>
          <tbody>
          {pendingItems.map(item => (
              <tr key={item.id}>
                  <td className="px-4 py-2 border">{item.id}</td>
                  <td className="px-4 py-2 border">{item.description}</td>
                  <td className="px-4 py-2 border"><a href={item.link} target="_blank" rel="noopener noreferrer" className="text-blue-600 underline">{item.link}</a></td>
                  <td className="px-4 py-2 border">{item.lat}</td>
                  <td className="px-4 py-2 border">{item.lon}</td>
                  <td className="px-4 py-2 border">{item.status}</td>
                  <td className="px-4 py-2 border">
                      <button
                          className="bg-green-500 hover:bg-green-600 text-white px-2 py-1 rounded mr-2"
                          onClick={() => handleChangeStatus(item.id, 'AVAILABLE')}
                      >Aprovar</button>
                      <button
                          className="bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded"
                          onClick={() => handleChangeStatus(item.id, 'NOT_AVAILABLE')}
                      >Denegar</button>
                  </td>
              </tr>
          ))}
          </tbody>
      </table>
  }

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <h1 className="text-2xl font-bold mb-6">Revisió de Continguts Pendents</h1>
      {content}
    </div>
  );
};

  // ...existing code...
export default ContentReview;
