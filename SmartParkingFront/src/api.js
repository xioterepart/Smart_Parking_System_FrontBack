const api = {
  baseParking: '', // same origin or proxied
  baseReservation: '', // same origin or proxied
};

async function handleJson(res) {
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Request failed (${res.status}): ${text}`);
  }
  return res.json();
}

export async function fetchParkings() {
  const res = await fetch(`${api.baseParking}/api/parkings`);
  const data = await handleJson(res);
  const items = data._embedded?.parkings ?? data.parkings ?? [];
  return items
    .map((p) => ({
      id: p.id ?? Number((p._links?.self?.href || '').split('/').pop()),
      nom: p.nom || p.name || `Parking ${p.id}`,
      adresse: p.adresse || p.address,
      capacite: p.capacite ?? p.capacity,
    }))
    .filter((p) => !!p.id);
}

export async function fetchSlots(parkingId) {
  const res = await fetch(`${api.baseParking}/api/slots?parkingId=${encodeURIComponent(parkingId)}`);
  return handleJson(res);
}

export async function reserveSlot(slot, user) {
  const body = {
    slotId: slot.id,
    parkingId: slot.parkingId,
    user: user || 'anonymous',
    startTime: new Date().toISOString(),
    endTime: new Date(Date.now() + 60 * 60 * 1000).toISOString(),
  };
  const res = await fetch(`${api.baseReservation}/reservations`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  return handleJson(res);
}

export async function releaseSlot(slotId) {
  const res = await fetch(`${api.baseParking}/api/slots/${slotId}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status: 'AVAILABLE' }),
  });
  if (!res.ok && res.status !== 204) {
    const text = await res.text();
    throw new Error(`Release failed (${res.status}): ${text}`);
  }
}

export async function addParking({ name, address, capacity }) {
  const res = await fetch(`${api.baseParking}/api/parkings`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ nom: name, adresse: address, capacite: capacity }),
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Add parking failed (${res.status}): ${text}`);
  }
  const loc = res.headers.get('Location') || res.headers.get('location');
  if (!loc) return null;
  const id = Number(loc.split('/').pop());
  return Number.isNaN(id) ? null : id;
}

export async function addSlot(parkingId, location) {
  const res = await fetch(`${api.baseParking}/api/parkingSlots`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      location,
      status: 'AVAILABLE',
      parking: `${window.location.origin}/api/parkings/${parkingId}`,
    }),
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Add slot failed (${res.status}): ${text}`);
  }
}
