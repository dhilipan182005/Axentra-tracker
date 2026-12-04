const host = window.location.hostname;
const isLocal = host === 'localhost' || host === '127.0.0.1';
const isAppSail = host.includes('catalystappsail');

export const API_BASE_URL = isLocal
  ? 'http://localhost:8080/api'
  : isAppSail
    ? `${window.location.origin}/api`
    : 'https://axentra-50048521722.development.catalystappsail.in/api';

export const SUPPORT_EMAIL = 'support@axentra.io';
export const FRONTEND_BASE_URL = window.location.origin;

window.APP_CONFIG = Object.assign({}, window.APP_CONFIG, {
  API_BASE_URL,
  SUPPORT_EMAIL,
  FRONTEND_BASE_URL
});
