export async function api(path, options = {}) {
  const res = await fetch(`/v1/admin${path}`, {
    method: options.method || 'GET',
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    credentials: 'include',
    body: options.body ? JSON.stringify(options.body) : undefined,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data?.error?.message || `Request failed (${res.status})`);
  }
  return data;
}

export const formatINR = (paise = 0) => `₹${(Number(paise) / 100).toLocaleString('en-IN')}`;
