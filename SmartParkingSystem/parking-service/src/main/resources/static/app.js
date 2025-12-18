const $ = (sel) => document.querySelector(sel);
const api = {
  baseParking: '', // same origin
  baseReservation: 'http://localhost:8082',
};

async function fetchParkings() {
  const res = await fetch(`${api.baseParking}/api/parkings`);
  const data = await res.json();
  const items = data._embedded?.parkings ?? data.parkings ?? [];
  // Try to normalize: ensure id & nom exist
  return items.map(p => ({
    id: p.id ?? Number((p._links?.self?.href || '').split('/').pop()),
    nom: p.nom || p.name || `Parking ${p.id}`,
  })).filter(p => !!p.id);
}

async function fetchSlots(parkingId) {
  const res = await fetch(`${api.baseParking}/api/slots?parkingId=${encodeURIComponent(parkingId)}`);
  return await res.json();
}

async function reserve(slot, user) {
  const body = {
    slotId: slot.id,
    parkingId: slot.parkingId,
    user: user || 'anonymous',
    startTime: new Date().toISOString(),
    endTime: new Date(Date.now() + 60*60*1000).toISOString(),
  };
  const res = await fetch(`${api.baseReservation}/reservations`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    const txt = await res.text();
    throw new Error(`Reservation failed (${res.status}): ${txt}`);
  }
  return res.json();
}

async function release(slotId) {
  const res = await fetch(`${api.baseParking}/api/slots/${slotId}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status: 'AVAILABLE' }),
  });
  if (!res.ok && res.status !== 204) {
    const txt = await res.text();
    throw new Error(`Release failed (${res.status}): ${txt}`);
  }
}

async function addParking(name, address, capacity) {
  const res = await fetch(`${api.baseParking}/api/parkings`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ nom: name, adresse: address, capacite: capacity })
  });
  if (!res.ok) {
    const txt = await res.text();
    throw new Error(`Add parking failed (${res.status}): ${txt}`);
  }
  const loc = res.headers.get('Location') || res.headers.get('location');
  if (!loc) return null;
  const id = Number(loc.split('/').pop());
  return isNaN(id) ? null : id;
}

async function addSlot(parkingId, location) {
  const res = await fetch(`${api.baseParking}/api/parkingSlots`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ location, status: 'AVAILABLE', parking: `${window.location.origin}/api/parkings/${parkingId}` })
  });
  if (!res.ok) {
    const txt = await res.text();
    throw new Error(`Add slot failed (${res.status}): ${txt}`);
  }
}

function renderSlots(slots) {
  const tbody = document.querySelector('#slotsTable tbody');
  tbody.innerHTML = '';
  for (const s of slots) {
    const tr = document.createElement('tr');
    const badgeClass = s.status === 'AVAILABLE' ? 'ok' : 'warn';
    tr.innerHTML = `
      <td>${s.id}</td>
      <td>${s.location}</td>
      <td><span class="badge ${badgeClass}">${s.status}</span></td>
      <td>
        <button class="reserveBtn" ${s.status !== 'AVAILABLE' ? 'disabled' : ''} data-id="${s.id}">Reserve</button>
        <button class="secondary releaseBtn" ${s.status === 'AVAILABLE' ? 'disabled' : ''} data-id="${s.id}">Release</button>
      </td>
    `;
    tbody.appendChild(tr);
  }

  tbody.querySelectorAll('.reserveBtn').forEach(btn => btn.addEventListener('click', onReserve));
  tbody.querySelectorAll('.releaseBtn').forEach(btn => btn.addEventListener('click', onRelease));
}

async function loadSlots() {
  const pid = $('#parkingSelect').value;
  const slots = await fetchSlots(pid);
  renderSlots(slots);
}

async function onReserve(e) {
  const slotId = Number(e.currentTarget.dataset.id);
  const pid = Number($('#parkingSelect').value);
  const user = $('#userInput').value || 'anonymous';
  const rows = document.querySelectorAll('#slotsTable tbody tr');
  const slot = Array.from(rows).map(r=>({
    id: Number(r.children[0].textContent),
    location: r.children[1].textContent,
    status: r.children[2].textContent.trim(),
    parkingId: pid,
  })).find(s=>s.id===slotId) || { id: slotId, parkingId: pid };
  try {
    e.currentTarget.disabled = true;
    await reserve(slot, user);
  } catch (err) {
    alert(err.message);
  } finally {
    await loadSlots();
  }
}

async function onRelease(e) {
  const slotId = Number(e.currentTarget.dataset.id);
  try {
    e.currentTarget.disabled = true;
    await release(slotId);
  } catch (err) {
    alert(err.message);
  } finally {
    await loadSlots();
  }
}

async function onAddParking() {
  const name = $('#newParkingName').value.trim();
  const address = $('#newParkingAddress').value.trim();
  const capacity = parseInt($('#newParkingCapacity').value, 10) || 0;
  if (!name) { alert('Name is required'); return; }
  try {
    const newId = await addParking(name, address, capacity);
    const parks = await fetchParkings();
    const sel = $('#parkingSelect');
    sel.innerHTML = parks.map(p => `<option value="${p.id}">${p.nom} (#${p.id})</option>`).join('');
    if (newId) sel.value = String(newId);
    $('#newParkingName').value = '';
    $('#newParkingAddress').value = '';
    $('#newParkingCapacity').value = '';
    await loadSlots();
  } catch (err) {
    alert(err.message);
  }
}

async function onAddSlot() {
  const pid = Number($('#parkingSelect').value);
  const loc = $('#newSlotLocation').value.trim();
  if (!pid || !loc) { alert('Select parking and enter slot location'); return; }
  try {
    await addSlot(pid, loc);
    $('#newSlotLocation').value = '';
    await loadSlots();
  } catch (err) {
    alert(err.message);
  }
}

async function init() {
  const parks = await fetchParkings();
  const sel = $('#parkingSelect');
  sel.innerHTML = parks.map(p => `<option value="${p.id}">${p.nom} (#${p.id})</option>`).join('');
  $('#refreshBtn').addEventListener('click', loadSlots);
  sel.addEventListener('change', loadSlots);
  const addParkingBtn = $('#addParkingBtn');
  if (addParkingBtn) addParkingBtn.addEventListener('click', onAddParking);
  const addSlotBtn = $('#addSlotBtn');
  if (addSlotBtn) addSlotBtn.addEventListener('click', onAddSlot);
  await loadSlots();
}

init().catch(err => {
  console.error(err);
  alert('Failed to initialize UI: ' + err.message);
});
