/**
 * JJCET Attendance ERP — Global Frontend Configuration
 * Placeholders should be replaced with institutional contact details.
 */
export const SUPPORT_EMAIL = 'support@example.com';
export const FRONTEND_BASE_URL = window.location.origin;

if (typeof window !== 'undefined') {
    window.SUPPORT_EMAIL = SUPPORT_EMAIL;
}
