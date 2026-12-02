const BASE = "/api";

export const TOKEN_KEY = "renova_token";
export const USER_KEY = "renova_user";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setSession(token, utilisateur) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(utilisateur));
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function storedUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || "null");
  } catch {
    return null;
  }
}

function headers(hasBody) {
  const token = getToken();
  return {
    ...(hasBody ? { "Content-Type": "application/json" } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function toError(response) {
  let payload = null;
  try {
    payload = await response.json();
  } catch {
    /* reponse sans corps JSON */
  }
  const error = new Error(payload?.message || "Une erreur est survenue.");
  error.status = response.status;
  error.errors = payload?.errors || null;
  return error;
}

export async function api(path, { method = "GET", body } = {}) {
  const response = await fetch(BASE + path, {
    method,
    headers: headers(Boolean(body)),
    body: body ? JSON.stringify(body) : undefined,
  });

  if (response.status === 401) {
    clearSession();
    window.dispatchEvent(new Event("renova:unauthorized"));
  }
  if (!response.ok) {
    throw await toError(response);
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

export function query(params = {}) {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      search.set(key, value);
    }
  });
  const texte = search.toString();
  return texte ? `?${texte}` : "";
}

/** Recupere un fichier protege (PDF, CSV) en memoire, sans le telecharger. */
export async function fetchFile(path) {
  const response = await fetch(BASE + path, { headers: headers(false) });
  if (!response.ok) {
    throw await toError(response);
  }
  const blob = await response.blob();
  const disposition = response.headers.get("Content-Disposition") || "";
  const match = disposition.match(/filename="?([^";]+)"?/i);
  return { blob, nom: match ? match[1] : null };
}

export function saveBlob(blob, nom) {
  const url = URL.createObjectURL(blob);
  const lien = document.createElement("a");
  lien.href = url;
  lien.download = nom;
  document.body.appendChild(lien);
  lien.click();
  lien.remove();
  URL.revokeObjectURL(url);
}

export async function downloadFile(path, fallbackName) {
  const { blob, nom } = await fetchFile(path);
  saveBlob(blob, nom || fallbackName || "export");
}
