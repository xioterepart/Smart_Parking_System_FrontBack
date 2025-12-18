import React, { useEffect, useMemo, useState } from 'react';
import {
  addParking,
  addSlot,
  fetchParkings,
  fetchSlots,
  releaseSlot,
  reserveSlot,
} from './api.js';

function App() {
  const [parkings, setParkings] = useState([]);
  const [slots, setSlots] = useState([]);
  const [selectedParkingId, setSelectedParkingId] = useState('');
  const [user, setUser] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const [newParking, setNewParking] = useState({ name: '', address: '', capacity: '' });
  const [newSlotLocation, setNewSlotLocation] = useState('');

  const selectedParking = useMemo(
    () => parkings.find((p) => String(p.id) === String(selectedParkingId)),
    [parkings, selectedParkingId],
  );

  useEffect(() => {
    loadParkings();
  }, []);

  useEffect(() => {
    if (selectedParkingId) {
      loadSlots(selectedParkingId);
    }
  }, [selectedParkingId]);

  async function loadParkings() {
    setLoading(true);
    setError('');
    try {
      const data = await fetchParkings();
      setParkings(data);
      if (!selectedParkingId && data.length) {
        setSelectedParkingId(String(data[0].id));
      }
    } catch (err) {
      setError(err.message || 'Failed to load parkings');
    } finally {
      setLoading(false);
    }
  }

  async function loadSlots(parkingId) {
    setLoading(true);
    setError('');
    try {
      const data = await fetchSlots(parkingId);
      const normalized = data.map((s) => ({ ...s, parkingId: parkingId || s.parkingId }));
      setSlots(normalized);
    } catch (err) {
      setError(err.message || 'Failed to load slots');
    } finally {
      setLoading(false);
    }
  }

  async function handleReserve(slotId) {
    const slot = slots.find((s) => Number(s.id) === Number(slotId));
    if (!slot) return;
    setLoading(true);
    setMessage('');
    setError('');
    try {
      await reserveSlot(slot, user || 'anonymous');
      setMessage(`Reserved slot ${slot.id}`);
      await loadSlots(selectedParkingId);
    } catch (err) {
      setError(err.message || 'Failed to reserve slot');
    } finally {
      setLoading(false);
    }
  }

  async function handleRelease(slotId) {
    setLoading(true);
    setMessage('');
    setError('');
    try {
      await releaseSlot(slotId);
      setMessage(`Released slot ${slotId}`);
      await loadSlots(selectedParkingId);
    } catch (err) {
      setError(err.message || 'Failed to release slot');
    } finally {
      setLoading(false);
    }
  }

  async function handleAddParking(e) {
    e.preventDefault();
    if (!newParking.name.trim()) {
      setError('Parking name is required');
      return;
    }
    setLoading(true);
    setMessage('');
    setError('');
    try {
      const newId = await addParking({
        name: newParking.name.trim(),
        address: newParking.address.trim(),
        capacity: Number(newParking.capacity) || 0,
      });
      await loadParkings();
      if (newId) setSelectedParkingId(String(newId));
      setNewParking({ name: '', address: '', capacity: '' });
      setMessage('Parking added');
    } catch (err) {
      setError(err.message || 'Failed to add parking');
    } finally {
      setLoading(false);
    }
  }

  async function handleAddSlot(e) {
    e.preventDefault();
    if (!selectedParkingId) {
      setError('Select a parking first');
      return;
    }
    if (!newSlotLocation.trim()) {
      setError('Slot location is required');
      return;
    }
    setLoading(true);
    setMessage('');
    setError('');
    try {
      await addSlot(selectedParkingId, newSlotLocation.trim());
      setNewSlotLocation('');
      await loadSlots(selectedParkingId);
      setMessage('Slot added');
    } catch (err) {
      setError(err.message || 'Failed to add slot');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page">
      <header className="hero">
        <div>
          <p className="eyebrow">Smart Parking</p>
          <h1>Manage parkings, slots, and reservations</h1>
          <p className="subtitle">React front-end connected to parking-service (8081) and reservation-service (8082).</p>
        </div>
        <div className="badge">React + Vite</div>
      </header>

      <section className="panel">
        <div className="row">
          <label className="field">
            <span>Parking</span>
            <select
              value={selectedParkingId}
              onChange={(e) => setSelectedParkingId(e.target.value)}
            >
              {parkings.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nom} (#{p.id})
                </option>
              ))}
            </select>
          </label>

          <label className="field">
            <span>User / email</span>
            <input
              type="text"
              placeholder="alice@example.com"
              value={user}
              onChange={(e) => setUser(e.target.value)}
            />
          </label>

          <div className="actions">
            <button type="button" onClick={() => loadSlots(selectedParkingId)} disabled={!selectedParkingId || loading}>
              Refresh slots
            </button>
            <button type="button" className="ghost" onClick={loadParkings} disabled={loading}>
              Reload parkings
            </button>
          </div>
        </div>
      </section>

      <section className="two-col">
        <form className="panel" onSubmit={handleAddParking}>
          <h3>Add parking</h3>
          <label className="field">
            <span>Name</span>
            <input
              type="text"
              value={newParking.name}
              onChange={(e) => setNewParking((p) => ({ ...p, name: e.target.value }))}
              placeholder="Downtown Garage"
            />
          </label>
          <label className="field">
            <span>Address</span>
            <input
              type="text"
              value={newParking.address}
              onChange={(e) => setNewParking((p) => ({ ...p, address: e.target.value }))}
              placeholder="123 Main St"
            />
          </label>
          <label className="field">
            <span>Capacity</span>
            <input
              type="number"
              value={newParking.capacity}
              onChange={(e) => setNewParking((p) => ({ ...p, capacity: e.target.value }))}
              placeholder="200"
              min="0"
            />
          </label>
          <button type="submit" disabled={loading}>
            Add parking
          </button>
        </form>

        <form className="panel" onSubmit={handleAddSlot}>
          <h3>Add slot to selected parking</h3>
          <label className="field">
            <span>Slot location</span>
            <input
              type="text"
              value={newSlotLocation}
              onChange={(e) => setNewSlotLocation(e.target.value)}
              placeholder="C1"
            />
          </label>
          <button type="submit" disabled={!selectedParkingId || loading}>
            Add slot
          </button>
        </form>
      </section>

      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Slots</h3>
            {selectedParking && (
              <p className="muted">
                Showing slots for <strong>{selectedParking.nom}</strong> (#{selectedParking.id})
              </p>
            )}
          </div>
          {loading && <span className="pill">Loading...</span>}
        </div>

        {error && <div className="alert error">{error}</div>}
        {message && <div className="alert success">{message}</div>}

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Location</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {slots.length === 0 ? (
                <tr>
                  <td colSpan={4} className="muted">
                    No slots found for this parking.
                  </td>
                </tr>
              ) : (
                slots.map((slot) => (
                  <tr key={slot.id}>
                    <td>{slot.id}</td>
                    <td>{slot.location}</td>
                    <td>
                      <span className={`status ${slot.status === 'AVAILABLE' ? 'ok' : 'warn'}`}>
                        {slot.status}
                      </span>
                    </td>
                    <td className="row-actions">
                      <button
                        type="button"
                        onClick={() => handleReserve(slot.id)}
                        disabled={slot.status !== 'AVAILABLE' || loading}
                      >
                        Reserve
                      </button>
                      <button
                        type="button"
                        className="ghost"
                        onClick={() => handleRelease(slot.id)}
                        disabled={slot.status === 'AVAILABLE' || loading}
                      >
                        Release
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="note panel">
        <h4>Backend expectations</h4>
        <ul>
          <li>parking-service on <code>http://localhost:8081</code> exposing <code>/api</code>.</li>
          <li>reservation-service on <code>http://localhost:8082</code> exposing <code>/reservations</code>.</li>
          <li>Vite dev server proxies these paths; adjust <code>vite.config.js</code> if ports differ.</li>
        </ul>
      </section>
    </div>
  );
}

export default App;
