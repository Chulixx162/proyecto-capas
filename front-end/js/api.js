const SERVER_BASE = 'http://localhost:8080';
const API_BASE = `${SERVER_BASE}/api`;

class ApiError extends Error {
  constructor(message, status, details = []) {
    super(message);
    this.status = status;
    this.details = details;
  }
}

let responseObserver = null;

async function requestUrl(url, displayEndpoint, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  const config = {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  };

  let response;
  try {
    response = await fetch(url, config);
  } catch {
    if (typeof responseObserver === 'function') {
      responseObserver({
        method,
        endpoint: displayEndpoint,
        status: 0,
        statusText: 'Sin conexión',
        ok: false,
      });
    }
    throw new ApiError(
      'No se pudo conectar con el servidor backend (http://localhost:8080). Verifica que Spring Boot esté en ejecución.',
      0,
      []
    );
  }

  const data = await response.json().catch(() => ({}));

  if (typeof responseObserver === 'function') {
    responseObserver({
      method,
      endpoint: displayEndpoint,
      status: response.status,
      statusText: response.statusText,
      ok: response.ok,
    });
  }

  if (!response.ok) {
    throw new ApiError(
      data.error || `Error HTTP ${response.status}`,
      response.status,
      Array.isArray(data.details) ? data.details : []
    );
  }

  return data;
}

function apiRequest(endpoint, options = {}) {
  const cleanEndpoint = endpoint.replace(/^\/+/, '');
  return requestUrl(`${API_BASE}/${cleanEndpoint}`, `/api/${cleanEndpoint}`, options);
}

const Api = {
  onResponse: (fn) => {
    responseObserver = fn;
  },
  health: () => requestUrl(`${SERVER_BASE}/health`, '/health'),
  list: (resource) => apiRequest(resource),
  search: (resource, texto) =>
    apiRequest(`${resource}/buscar?texto=${encodeURIComponent(texto)}`),
  get: (resource, id) => apiRequest(`${resource}/${id}`),
  create: (resource, payload) =>
    apiRequest(resource, { method: 'POST', body: JSON.stringify(payload) }),
  update: (resource, id, payload) =>
    apiRequest(`${resource}/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patch: (resource, id, payload) =>
    apiRequest(`${resource}/${id}`, { method: 'PATCH', body: JSON.stringify(payload) }),
  remove: (resource, id) =>
    apiRequest(`${resource}/${id}`, { method: 'DELETE' }),
};
