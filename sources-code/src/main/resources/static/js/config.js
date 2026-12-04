export const API_BASE_URL = `${window.location.origin}/api`;
export const SUPPORT_EMAIL = 'support@axentra.io';
export const FRONTEND_BASE_URL = window.location.origin;

window.APP_CONFIG = Object.assign({}, window.APP_CONFIG, {
  API_BASE_URL,
  SUPPORT_EMAIL,
  FRONTEND_BASE_URL
});
