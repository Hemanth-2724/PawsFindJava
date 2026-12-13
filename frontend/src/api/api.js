const API_BASE = '/api';

function getAuthHeader() {
  const token = localStorage.getItem('pawsfind_token');
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function request(endpoint, options = {}) {
  const url = `${API_BASE}${endpoint}`;
  const headers = {
    'Content-Type': 'application/json',
    ...getAuthHeader(),
    ...options.headers,
  };

  const config = {
    ...options,
    headers,
  };

  const response = await fetch(url, config);
  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    const errorMsg = data.message || data.error || `Request failed with status ${response.status}`;
    throw new Error(errorMsg);
  }

  return data;
}

export const api = {
  // Authentication
  auth: {
    login: (email, password) =>
      request('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      }),

    register: (userData) =>
      request('/auth/register', {
        method: 'POST',
        body: JSON.stringify(userData),
      }),

    getProfile: () =>
      request('/auth/me', {
        method: 'GET',
      }),

    updateProfile: (profileData) =>
      request('/auth/profile', {
        method: 'PUT',
        body: JSON.stringify(profileData),
      }),
  },

  // Pets
  pets: {
    getAll: (params = {}) => {
      const query = new URLSearchParams(params).toString();
      return request(`/pets${query ? `?${query}` : ''}`, { method: 'GET' });
    },

    getById: (id) =>
      request(`/pets/${id}`, { method: 'GET' }),

    getByShelter: (shelterId) =>
      request(`/pets/shelter/${shelterId}`, { method: 'GET' }),

    create: (petData) =>
      request('/pets', {
        method: 'POST',
        body: JSON.stringify(petData),
      }),

    update: (id, petData) =>
      request(`/pets/${id}`, {
        method: 'PUT',
        body: JSON.stringify(petData),
      }),

    delete: (id) =>
      request(`/pets/${id}`, {
        method: 'DELETE',
      }),
  },

  // Adoptions
  adoptions: {
    apply: (data) =>
      request('/adoptions', {
        method: 'POST',
        body: JSON.stringify(data),
      }),

    getByAdopter: (adopterId) =>
      request(`/adoptions/adopter/${adopterId}`, { method: 'GET' }),

    getByShelter: (shelterId) =>
      request(`/adoptions/shelter/${shelterId}`, { method: 'GET' }),

    updateStatus: (id, status) =>
      request(`/adoptions/${id}/status`, {
        method: 'PUT',
        body: JSON.stringify({ status }),
      }),

    cancel: (id) =>
      request(`/adoptions/${id}`, {
        method: 'DELETE',
      }),
  },

  // Image upload
  upload: {
    uploadImage: async (file) => {
      const formData = new FormData();
      formData.append('file', file);
      const token = localStorage.getItem('pawsfind_token');
      const response = await fetch(`${API_BASE}/upload`, {
        method: 'POST',
        headers: token ? { Authorization: `Bearer ${token}` } : {},
        body: formData,
      });
      const data = await response.json();
      if (!response.ok) {
        throw new Error(data.message || 'Image upload failed');
      }
      return data.url; // e.g., "/uploads/filename.jpg"
    },
  },
};

export default api;
