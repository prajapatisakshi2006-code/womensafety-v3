/**
 * SafeRoute Spring Boot Backend Integration Client
 * Connects the frontend to http://localhost:8080/api
 * Provides non-blocking dual-sync: keeps all direct Supabase and offline features working
 * while adding full Spring Boot REST API integration for college evaluation.
 */
(function () {
  const BACKEND_BASE = 'http://localhost:8080/api';

  const SafeBackend = {
    baseUrl: BACKEND_BASE,
    isOnline: false,

    // 1. Health & Status
    async checkHealth() {
      try {
        const res = await fetch(`${BACKEND_BASE}/health`, { method: 'GET', signal: AbortSignal.timeout(3000) });
        if (res.ok) {
          const json = await res.json();
          this.isOnline = json.success;
          return json;
        }
      } catch (e) {
        this.isOnline = false;
      }
      return { success: false, message: 'Spring Boot backend is not currently running on ' + BACKEND_BASE };
    },

    // 2. Emergency Contacts
    async getContacts(userId) {
      const url = userId ? `${BACKEND_BASE}/contacts?userId=${encodeURIComponent(userId)}` : `${BACKEND_BASE}/contacts`;
      const res = await fetch(url);
      return res.json();
    },

    async createContact(contact) {
      const res = await fetch(`${BACKEND_BASE}/contacts`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(contact)
      });
      return res.json();
    },

    async updateContact(id, contact) {
      const res = await fetch(`${BACKEND_BASE}/contacts/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(contact)
      });
      return res.json();
    },

    async deleteContact(id) {
      const res = await fetch(`${BACKEND_BASE}/contacts/${id}`, { method: 'DELETE' });
      return res.json();
    },

    // 3. SOS Alerts
    async triggerSos(lat, lng, userId) {
      const payload = { lat, lng };
      if (userId) payload.userId = userId;

      const res = await fetch(`${BACKEND_BASE}/sos/alerts`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      return res.json();
    },

    async getRecentAlerts(hours = 24) {
      const res = await fetch(`${BACKEND_BASE}/sos/alerts/recent?hours=${hours}`);
      return res.json();
    },

    // 4. Safe Spots & Nearby Havens (Haversine Distance)
    async getSafeSpots(type = null) {
      const url = type ? `${BACKEND_BASE}/safespots?type=${encodeURIComponent(type)}` : `${BACKEND_BASE}/safespots`;
      const res = await fetch(url);
      return res.json();
    },

    async getNearbySafeSpots(lat, lng, radiusKm = 15, type = null) {
      let url = `${BACKEND_BASE}/safespots/nearby?lat=${lat}&lng=${lng}&radiusKm=${radiusKm}`;
      if (type) url += `&type=${encodeURIComponent(type)}`;
      const res = await fetch(url);
      return res.json();
    },

    async createSafeSpot(spot) {
      const res = await fetch(`${BACKEND_BASE}/safespots`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(spot)
      });
      return res.json();
    }
  };

  window.SafeBackend = SafeBackend;

  // Background ping on page load to detect if Spring Boot is running
  setTimeout(() => {
    SafeBackend.checkHealth().then(status => {
      if (status.success) {
        console.log('✅ [SafeRoute] Spring Boot Backend Connected on', BACKEND_BASE);
      } else {
        console.info('ℹ️ [SafeRoute] Spring Boot Backend offline. Operating on Supabase direct / offline mode.');
      }
    });
  }, 1000);
})();
