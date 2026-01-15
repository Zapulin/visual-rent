import React, { useEffect, useState } from 'react';
import { useAuth } from '../components/AuthProvider';
import { getSessionsByUser, getDigitalItemsBySession, createSession, addDigitalItem } from '../services/digitalSessionService';
import DigitalItemCard from '../components/DigitalItemCard';

const SessionsPage = () => {
  const { user } = useAuth();
  const [sessions, setSessions] = useState([]);
  const [selectedSession, setSelectedSession] = useState(null);
  const [digitalItems, setDigitalItems] = useState([]);
  const [showAddItem, setShowAddItem] = useState(false);
  const [itemForm, setItemForm] = useState({ description: '', link: '', lat: '', lon: '' });
  const handleAddItemChange = (e) => {
    const { name, value } = e.target;
    setItemForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleAddItemSubmit = async (e) => {
    e.preventDefault();
    if (!selectedSession) return;
    try {
      const randomId = Math.floor(Math.random() * 99) + 1;
      const dynamicUrl = `https://s3-amazon.com/git1run/digital-service?sessionId=${selectedSession.id}&itemId=${randomId}`;
      const newItem = await addDigitalItem({
        ...itemForm,
        digitalSessionId: selectedSession.id,
        lat: itemForm.lat ? Number(itemForm.lat) : null,
        lon: itemForm.lon ? Number(itemForm.lon) : null,
        link: dynamicUrl,
      });
      console.log('addDigitalItem response:', newItem);
      setDigitalItems((prev) => [...prev, newItem]);
      setItemForm({ description: '', link: '', lat: '', lon: '' });
      setShowAddItem(false);
    } catch (err) {
      console.error('Error adding item:', err);
      alert(`Error adding item: ${err?.message || err}`);
    }
  };


  useEffect(() => {
    if (user?.email) {
      getSessionsByUser(user.email)
        .then(setSessions)
        .catch(() => setSessions([]));
    }
  }, [user]);


  const handleSelectSession = (session) => {
    if (!session?.id) return;
    setSelectedSession(session);
    getDigitalItemsBySession(session.id)
      .then(setDigitalItems)
      .catch(() => setDigitalItems([]));
  };


  // Placeholder for modal/form logic
  const handleCreateSession = async () => {
    // Example: prompt for description
    const description = window.prompt('Enter session description:');
    if (!description) return;
    try {
      await createSession({ description, email: user.email });
      // Reload sessions after creation to get full data
      if (user?.email) {
        const updatedSessions = await getSessionsByUser(user.email);
        setSessions(updatedSessions);
      }
    } catch (e) {
      console.error('Error creating session:', e);
      alert(`Error creating session: ${e?.message || e}`);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      {/* Top navigation bar with session tabs */}
      <nav className="bg-white shadow border-b px-4 py-3 flex items-center gap-4 overflow-x-auto">
        <button className="py-1 px-3 rounded bg-blue-600 text-white font-semibold hover:bg-blue-700 transition" onClick={handleCreateSession}>
          + Nova Sessió
        </button>
        <div className="flex gap-2 flex-1">
          {sessions.length === 0 ? (
            <span className="italic text-gray-400 ml-2">No hi ha sessions</span>
          ) : (
            sessions.map((session) => (
              <button
                key={session.id}
                className={`py-2 px-4 rounded-t-lg border-b-2 font-medium transition whitespace-nowrap ${selectedSession?.id === session.id ? 'border-blue-600 bg-blue-50 text-blue-700' : 'border-transparent bg-gray-100 text-gray-700 hover:bg-gray-200'}`}
                onClick={() => handleSelectSession(session)}
              >
                {session.description || <span className="italic text-gray-400">Sense descripció</span>}
              </button>
            ))
          )}
        </div>
      </nav>
      {/* Main content */}
      <main className="flex-1 px-4 py-8">
        <div className="w-full max-w-6xl mx-auto">
          {selectedSession ? (
            <>
              <div className="flex items-center justify-end mb-6">
                <button
                  className="py-2 px-5 rounded bg-blue-500 text-white font-semibold hover:bg-blue-600 transition"
                  onClick={() => setShowAddItem((v) => !v)}
                >
                  {showAddItem ? 'Cancelar' : 'Afegir Element'}
                </button>
              </div>
              {showAddItem && (
                <form className="mb-8 p-6 bg-white rounded-xl shadow-lg border" onSubmit={handleAddItemSubmit}>
                  <div className="mb-4">
                    <label htmlFor="description" className="block mb-1 font-medium text-gray-700">Descripció</label>
                    <input id="description" name="description" value={itemForm.description} onChange={handleAddItemChange} className="input input-bordered w-full" required />
                  </div>
                  <div className="grid grid-cols-2 gap-4 mb-4">
                    <div>
                      <label htmlFor="lat" className="block mb-1 font-medium text-gray-700">Latitud</label>
                      <input id="lat" name="lat" value={itemForm.lat} onChange={handleAddItemChange} className="input input-bordered w-full" required type="number" step="any" min="-90" max="90" />
                    </div>
                    <div>
                      <label htmlFor="lon" className="block mb-1 font-medium text-gray-700">Longitud</label>
                      <input id="lon" name="lon" value={itemForm.lon} onChange={handleAddItemChange} className="input input-bordered w-full" required type="number" step="any" min="-180" max="180" />
                    </div>
                  </div>
                  <button type="submit" className="btn btn-primary mt-6 w-full md:w-auto">Afegeix Element</button>
                </form>
              )}
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {digitalItems.map((item) => (
                  <DigitalItemCard key={item.id} item={item} />
                ))}
              </div>
            </>
          ) : (
            <div className="text-gray-500 text-center text-lg mt-24">Selecciona una sessió per veure els seus elements digitals.</div>
          )}
        </div>
      </main>
    </div>
  );
};

export default SessionsPage;
