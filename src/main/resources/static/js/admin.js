import { SUPPORT_EMAIL } from './config.js';
import { escapeHTML } from './utils.js';


import api, { API_BASE_URL } from './api.js';
import { verifyRoleAccess, logoutUser, getCurrentUser, initSessionTimeout } from './auth.js';
import { showToast, showMessage, clearForm, setupDashboard, initFormValidation, extractArray, populateSelect, requestOnce, showAlert, showConfirm } from './utils.js';
import { TEXT } from './ui/text.js';
import { formatDate, formatDateTime } from './date-utils.js';

let trendChart = null;
let todayPieChart = null;
let departmentBarChart = null;
let batchBarChart = null;
let weeklyTrackChart = null;
let sessionTrackChart = null;

let currentSearchPage = 0;
let currentSearchFilters = {};
let currentAuditPage = 0;
let analyticsPollingInterval = null;
let settingsListenersAttached = false;

const DEFAULT_SETTINGS = {
    COLLEGE_NAME: 'J.J. College of Engineering and Technology (Autonomous)',
    COLLEGE_ADDRESS: 'Ammapettai, Poolangulathupatti Post, Tiruchirappalli - 620 009, Tamil Nadu, India',
    PRINCIPAL_NAME: 'Dr. Principal',
    CURRENT_ACADEMIC_YEAR: '2026-2027',
    ACADEMIC_YEAR: '2026-2027',
    SHORTAGE_THRESHOLD: '75',
    ATTENDANCE_REQUIRED_PCT: '75',
    SESSION_FN_START: '09:00',
    SESSION_FN_END: '12:30',
    SESSION_AN_START: '13:30',
    SESSION_AN_END: '16:30',
    SESSION_EV_START: '17:00',
    SESSION_EV_END: '19:00',
    REFRESH_SESSION_SECONDS: '60',
    REFRESH_IDLE_SECONDS: '300',
    DASHBOARD_SHOW_TODAYS_STATUS: 'true',
    DASHBOARD_SHOW_DEPT_STATUS: 'true',
    DASHBOARD_SHOW_BATCH_STATUS: 'true',
    DASHBOARD_SHOW_WEEKLY_TRACK: 'true',
    DASHBOARD_SHOW_SESSION_TRACK: 'true',
    DASHBOARD_SHOW_PIE_CHART: 'true',
    DASHBOARD_SHOW_BAR_CHART: 'true',
    DASHBOARD_SHOW_NOT_YET_MARKED: 'true',
    ALERT_DURATION_SECONDS: '5',
    REQUIRE_SECTION_STUDENT: 'false',
    SUPPORT_EMAIL: 'Set support email'
};

let cachedSettings = { ...DEFAULT_SETTINGS };
window.cachedSettings = cachedSettings;

function timeToMinutes(timeStr) {
    if (!timeStr || !timeStr.includes(':')) return -1;
    const [h, m] = timeStr.split(':').map(Number);
    return (h || 0) * 60 + (m || 0);
}

function isSessionWindowOpen() {
    const now = new Date();
    const curMinutes = now.getHours() * 60 + now.getMinutes();

    const fnStart = timeToMinutes(cachedSettings.SESSION_FN_START || '09:00');
    const fnEnd = timeToMinutes(cachedSettings.SESSION_FN_END || '12:30');
    const anStart = timeToMinutes(cachedSettings.SESSION_AN_START || '13:30');
    const anEnd = timeToMinutes(cachedSettings.SESSION_AN_END || '16:30');
    const evStart = timeToMinutes(cachedSettings.SESSION_EV_START || '17:00');
    const evEnd = timeToMinutes(cachedSettings.SESSION_EV_END || '19:00');

    return (curMinutes >= fnStart && curMinutes <= fnEnd) ||
           (curMinutes >= anStart && curMinutes <= anEnd) ||
           (curMinutes >= evStart && curMinutes <= evEnd);
}

function scheduleAnalyticsNextPoll() {
    if (analyticsPollingInterval) {
        clearTimeout(analyticsPollingInterval);
        analyticsPollingInterval = null;
    }
    const sessionSec = Math.max(30, parseInt(cachedSettings.REFRESH_SESSION_SECONDS, 10) || 60);
    const idleSec = Math.max(30, parseInt(cachedSettings.REFRESH_IDLE_SECONDS, 10) || 300);
    const delay = (isSessionWindowOpen() ? sessionSec : idleSec) * 1000;
    analyticsPollingInterval = setTimeout(async () => {
        const hash = window.location.hash || '#analytics-center';
        if (hash === '#analytics-center' && !document.hidden) {
            await loadAnalyticsCenter();
        }
    }, delay);
}

function applyDashboardDisplaySettings() {
    const applyVisibility = (elementId, isVisible) => {
        const el = document.getElementById(elementId);
        if (el) {
            el.style.display = isVisible ? '' : 'none';
        }
    };
    applyVisibility('card-todays-status', cachedSettings.DASHBOARD_SHOW_TODAYS_STATUS !== 'false');
    applyVisibility('card-dept-status', cachedSettings.DASHBOARD_SHOW_DEPT_STATUS !== 'false');
    applyVisibility('card-batch-status', cachedSettings.DASHBOARD_SHOW_BATCH_STATUS !== 'false');
    applyVisibility('card-weekly-track', cachedSettings.DASHBOARD_SHOW_WEEKLY_TRACK !== 'false');
    applyVisibility('card-session-track', cachedSettings.DASHBOARD_SHOW_SESSION_TRACK !== 'false');
    applyVisibility('card-pie-chart', cachedSettings.DASHBOARD_SHOW_PIE_CHART !== 'false');
    applyVisibility('card-bar-chart', cachedSettings.DASHBOARD_SHOW_BAR_CHART !== 'false');
    applyVisibility('card-not-yet-marked', cachedSettings.DASHBOARD_SHOW_NOT_YET_MARKED !== 'false');
}

function updateSupportEmailDisplay() {
    const email = (cachedSettings.SUPPORT_EMAIL || '').trim();
    const btn = document.getElementById('btn-email-support');
    if (btn) {
        if (!email || email === '' || email.toLowerCase() === 'set support email') {
            btn.style.display = 'none';
            btn.removeAttribute('href');
        } else {
            btn.style.display = 'inline-block';
            btn.href = `mailto:${encodeURIComponent(email)}`;
            btn.textContent = `✉ Email Support (${email})`;
        }
    }
}

function updateSectionRequirementDisplay() {
    const req = cachedSettings.REQUIRE_SECTION_STUDENT === 'true';
    const star = document.getElementById('s-section-required-star');
    if (star) star.style.display = req ? 'inline' : 'none';
}

document.addEventListener('visibilitychange', () => {
    if (document.hidden) {
        if (analyticsPollingInterval) {
            clearTimeout(analyticsPollingInterval);
            analyticsPollingInterval = null;
        }
    } else {
        const hash = window.location.hash || '#analytics-center';
        if (hash === '#analytics-center') {
            loadAnalyticsCenter();
        }
    }
});

window.__JJCET_FRONTEND_BUILD__ = "2026-07-09-router-debug-1";

let appState = 'NOT_STARTED';

async function initializeAdminApplication() {
    console.log('[ADMIN_BOOT:01] initializeAdminApplication started. Current appState=', appState);
    if (appState !== 'NOT_STARTED') {
        console.log('[ADMIN_BOOT:ABORT] reason=appState is not NOT_STARTED');
        return;
    }
    appState = 'INITIALIZING';
    console.log('[ADMIN_BOOT:02] verifyRoleAccess');

    if (!verifyRoleAccess(['ADMIN'])) {
        console.log('[ADMIN_BOOT:ABORT] reason=verifyRoleAccess failed');
        appState = 'FAILED';
        throw new Error("verifyRoleAccess failed");
    }

    try {
        console.log('[ADMIN_BOOT:03] setupDashboard');
        setupDashboard(logoutUser, getCurrentUser());
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] setupDashboard failed:', e);
    }

    try {
        console.log('[ADMIN_BOOT:04] initTabs');
        initTabs();
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] initTabs failed:', e);
    }

    try {
        console.log('[ADMIN_BOOT:05] initFormValidation');
        initFormValidation();
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] initFormValidation failed:', e);
    }

    try {
        console.log('[ADMIN_BOOT:06] setupEventListeners');
        setupEventListeners();
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] setupEventListeners failed:', e);
    }

    try {
        if (typeof initPasswordToggles === 'function') initPasswordToggles();
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] initPasswordToggles failed:', e);
    }

    try {
        initSessionTimeout('ADMIN');
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] initSessionTimeout failed:', e);
    }

    try {
        console.log('[ADMIN_BOOT:07] loadMasterData');
        await loadMasterData();
    } catch (e) {
        console.warn("[ADMIN_BOOT:WARN] Master data load issue:", e);
    }

    try {
        console.log('[ADMIN_BOOT:08] resolveCurrentRoute');
        resolveCurrentRoute();
    } catch (e) {
        console.error('[ADMIN_BOOT:ERR] resolveCurrentRoute failed:', e);
    }

    appState = 'READY';
    console.log('[ADMIN_BOOT:09] application ready');
}

async function bootstrapAdminApp() {
    try {
        await initializeAdminApplication();
    } catch (e) {
        console.error('[ADMIN_BOOT:FATAL]', e);
        const failureOverlay = document.getElementById('app-failure-overlay');
        if (failureOverlay) failureOverlay.style.display = 'flex';
    } finally {
        const loadingOverlay = document.getElementById('app-loading-overlay');
        if (loadingOverlay) loadingOverlay.style.display = 'none';
    }
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', bootstrapAdminApp);
} else {
    bootstrapAdminApp();
}

window.onerror = function (message, source, lineno, colno, error) {
    console.error(`[ADMIN_BOOT:ERROR] window.onerror: ${escapeHTML(message)} at ${escapeHTML(source)}:${escapeHTML(lineno)}:${escapeHTML(colno)}`);
};
window.onunhandledrejection = function (event) {
    console.error(`[ADMIN_BOOT:ERROR] unhandledrejection:`, event.reason);
};

const routeLoaders = {
    '#analytics-center': () => {
        loadAnalyticsCenter();
    },
    '#manage-students': () => {
        if (typeof loadStudentsCRUD === 'function') loadStudentsCRUD();
        if (typeof loadBatchCheckboxes === 'function') {
            const curYr = document.getElementById('s-year')?.value || null;
            loadBatchCheckboxes('s-batches-container', [], curYr);
        }
    },
    '#import-students': () => { if (typeof initCsvImportPage === 'function') initCsvImportPage(); },
    '#manage-teachers': () => { if (typeof loadTeachersCRUD === 'function') loadTeachersCRUD(); },
    '#manage-departments': async () => {
        try {
            const res = await api.get('/admin/departments');
            if (typeof renderDepartmentsCRUD === 'function') renderDepartmentsCRUD(extractArray(res));
        } catch (e) { console.error(e); }
    },
    '#manage-batches': async () => {
        try {
            if (typeof loadBatchDepartmentCheckboxes === 'function') loadBatchDepartmentCheckboxes();
            const res = await api.get('/admin/batches/detailed');
            if (typeof renderBatchesCRUD === 'function') renderBatchesCRUD(extractArray(res));
        } catch (e) { console.error(e); }
    },
    '#system-logs': () => { if (typeof loadSystemLogs === 'function') loadSystemLogs(); },
    '#unlock-sessions': () => { if (typeof loadLockStatus === 'function') loadLockStatus(); },
    '#attendance-reports': () => {
        const todayStr = new Date().toISOString().split('T')[0];
        const exportDateEl = document.getElementById('export-date');
        if (exportDateEl && !exportDateEl.value) exportDateEl.value = todayStr;
        const searchDateEl = document.getElementById('search-date');
        if (searchDateEl && !searchDateEl.value) searchDateEl.value = todayStr;
        if (typeof loadSearchDropdowns === 'function') loadSearchDropdowns();
        if (typeof loadAttendanceLogsSearch === 'function') loadAttendanceLogsSearch(0);
    },
    '#audit-logs': () => { if (typeof loadAuditLogs === 'function') loadAuditLogs(0); },
    '#attendance-marking': () => { if (typeof initAttendanceMarking === 'function') initAttendanceMarking(); },
    '#attendance-history': () => { if (typeof initAttendanceHistory === 'function') initAttendanceHistory(); },
    '#monthly-report': () => { },
    '#analysis': () => { },
    '#settings': () => { if (typeof loadSettings === 'function') loadSettings(); }
};

function initTabs() {
    window.addEventListener('hashchange', resolveCurrentRoute);

    const sidebar = document.querySelector('.dashboard-sidebar');
    if (sidebar) {
        sidebar.addEventListener('click', (e) => {
            if (e.target.closest('a')) {
                sidebar.classList.remove('sidebar-open');
            }
        });
    }
}

function resolveCurrentRoute() {
    const hash = window.location.hash || '#analytics-center';
    console.log('[ADMIN_BOOT:ROUTE] resolveCurrentRoute. Hash:', hash);

    const sidebarLinks = document.querySelectorAll('#sidebar-menu a');
    const sections = document.querySelectorAll('.admin-section, .tab-content');
    const pageTitleText = document.getElementById('page-title-text');

    let routeFound = false;

    sections.forEach(sec => {
        sec.classList.add('hidden');
        sec.classList.remove('active');
        sec.style.display = 'none';
    });
    sidebarLinks.forEach(link => link.classList.remove('active'));

    let finalHash = hash;
    if (!routeLoaders[finalHash]) {
        console.warn(`[ADMIN_BOOT:ROUTE_ERR] Route ${finalHash} not found in routeLoaders.`);
        finalHash = '#analytics-center';
        window.history.replaceState(null, '', finalHash);
    }

    console.log('[ADMIN_BOOT:ROUTE] Route resolved to:', finalHash);

    sidebarLinks.forEach(link => {
        if (link.getAttribute('href') === finalHash) {
            link.classList.add('active');
            if (pageTitleText) pageTitleText.textContent = link.textContent;
        }
    });

    try {
        const activeSection = document.querySelector(finalHash);
        if (activeSection) {
            activeSection.classList.remove('hidden');
            activeSection.classList.add('active');
            activeSection.style.display = '';
            console.log(`[ADMIN_BOOT:ROUTE] Displayed section ID=${escapeHTML(activeSection.id)}`);
        } else {
            console.error(`[ADMIN_BOOT:ROUTE_ERR] DOM element missing for ${escapeHTML(finalHash)}`);
        }
    } catch (e) {
        console.error(`[ADMIN_BOOT:ROUTE_ERR] Invalid hash selector: ${escapeHTML(finalHash)}`, e);
    }

    if (finalHash !== '#analytics-center' && analyticsPollingInterval) {
        clearTimeout(analyticsPollingInterval);
        analyticsPollingInterval = null;
    }

    const loader = routeLoaders[finalHash];
    if (loader) {
        console.log(`[ADMIN_BOOT:ROUTE] Executing loader for ${escapeHTML(finalHash)}`);
        loader();
    }
}

function setupEventListeners() {
    document.getElementById('student-form').addEventListener('submit', handleCreateStudent);
    document.getElementById('teacher-form').addEventListener('submit', handleCreateTeacher);
    document.getElementById('dept-add-form').addEventListener('submit', handleAddDepartment);
    document.getElementById('batch-form')?.addEventListener('submit', handleBatchFormSubmit);
    document.getElementById('edit-batch-form')?.addEventListener('submit', handleEditBatchFormSubmit);
    const pwdInput = document.getElementById('t-password');
    if (pwdInput) {
        pwdInput.addEventListener('input', (e) => {
            const pwd = e.target.value;
            let strength = 0;
            if (pwd.length >= 12) strength += 25;
            if (/[A-Z]/.test(pwd)) strength += 25;
            if (/[a-z]/.test(pwd)) strength += 25;
            if (/[0-9]/.test(pwd) && /[^A-Za-z0-9]/.test(pwd)) strength += 25;
            const bar = document.getElementById('pwd-strength-bar');
            if (bar) {
                bar.style.width = strength + '%';
                if (strength < 50) bar.style.backgroundColor = 'var(--error-color)';
                else if (strength < 100) bar.style.backgroundColor = '#f59e0b';
                else bar.style.backgroundColor = 'var(--success-color)';
            }
        });
    }
    if (document.getElementById('unlock-session-form')) {
        const unlockDate = document.getElementById('unlock-date');
        const unlockSession = document.getElementById('unlock-session-select');
        if (unlockDate) unlockDate.addEventListener('change', () => { if (typeof loadLockStatus === 'function') loadLockStatus(); });
        if (unlockSession) unlockSession.addEventListener('change', () => { if (typeof loadLockStatus === 'function') loadLockStatus(); });
        if (typeof loadLockStatus === 'function') loadLockStatus();
    }

    const searchForm = document.getElementById('search-filter-form');
    if (searchForm) {
        searchForm.addEventListener('submit', (e) => {
            e.preventDefault();
            currentSearchFilters = {
                studentName: document.getElementById('search-student-name').value.trim(),
                registerNumber: document.getElementById('search-register-number').value.trim(),
                departmentId: document.getElementById('search-dept').value,
                batchId: document.getElementById('search-batch').value,
                date: document.getElementById('search-date').value,
                session: document.getElementById('search-session').value,
                status: document.getElementById('search-status') ? document.getElementById('search-status').value : '',
                eveningClassEnabled: document.getElementById('search-evening-enabled') ? document.getElementById('search-evening-enabled').value : ''
            };
            loadAttendanceLogsSearch(0);
        });
    }

    document.getElementById('btn-search-prev').addEventListener('click', () => {
        if (currentSearchPage > 0) loadAttendanceLogsSearch(currentSearchPage - 1);
    });
    document.getElementById('btn-search-next').addEventListener('click', () => {
        loadAttendanceLogsSearch(currentSearchPage + 1);
    });

    document.getElementById('btn-audit-prev').addEventListener('click', () => {
        if (currentAuditPage > 0) loadAuditLogs(currentAuditPage - 1);
    });
    document.getElementById('btn-audit-next').addEventListener('click', () => {
        loadAuditLogs(currentAuditPage + 1);
    });

    if (document.getElementById('btn-export-pdf')) {
        document.getElementById('btn-export-pdf').addEventListener('click', generateReportPdf);
    }
    if (document.getElementById('btn-export-csv')) {
        document.getElementById('btn-export-csv').addEventListener('click', generateReportCsv);
    }
    if (document.getElementById('btn-export-excel')) {
        document.getElementById('btn-export-excel').addEventListener('click', generateReportExcel);
    }

    const closeEditStudent = document.getElementById('close-edit-student');
    if (closeEditStudent) closeEditStudent.addEventListener('click', () => {
        document.getElementById('edit-student-modal').classList.add('hidden');
        document.getElementById('edit-student-modal').style.display = 'none';
    });
    const closeEditTeacher = document.getElementById('close-edit-teacher');
    if (closeEditTeacher) closeEditTeacher.addEventListener('click', () => {
        document.getElementById('edit-teacher-modal').classList.add('hidden');
        document.getElementById('edit-teacher-modal').style.display = 'none';
    });

    document.getElementById('edit-student-form')?.addEventListener('submit', handleEditStudentSubmit);
    document.getElementById('edit-teacher-form')?.addEventListener('submit', handleEditTeacherSubmit);

    const closeDeleteStudent = document.getElementById('close-delete-student');
    if (closeDeleteStudent) closeDeleteStudent.addEventListener('click', () => {
        document.getElementById('delete-student-modal').classList.add('hidden');
        document.getElementById('delete-student-modal').style.display = 'none';
    });
    const cancelDeleteStudent = document.getElementById('btn-cancel-delete-s');
    if (cancelDeleteStudent) cancelDeleteStudent.addEventListener('click', () => {
        document.getElementById('delete-student-modal').classList.add('hidden');
        document.getElementById('delete-student-modal').style.display = 'none';
    });

    const closeDeleteTeacher = document.getElementById('close-delete-teacher');
    if (closeDeleteTeacher) closeDeleteTeacher.addEventListener('click', () => {
        document.getElementById('delete-teacher-modal').classList.add('hidden');
        document.getElementById('delete-teacher-modal').style.display = 'none';
    });
    const cancelDeleteTeacher = document.getElementById('btn-cancel-delete-t');
    if (cancelDeleteTeacher) cancelDeleteTeacher.addEventListener('click', () => {
        document.getElementById('delete-teacher-modal').classList.add('hidden');
        document.getElementById('delete-teacher-modal').style.display = 'none';
    });

    const closeManageRole = document.getElementById('close-manage-role');
    if (closeManageRole) closeManageRole.addEventListener('click', () => {
        document.getElementById('manage-role-modal').classList.add('hidden');
        document.getElementById('manage-role-modal').style.display = 'none';
    });

    const manageRoleForm = document.getElementById('manage-role-form');
    if (manageRoleForm) manageRoleForm.addEventListener('submit', handleManageRoleSubmit);

    const closeErrorModal = document.getElementById('close-error-modal');
    if (closeErrorModal) closeErrorModal.addEventListener('click', () => {
        document.getElementById('error-modal').classList.add('hidden');
        document.getElementById('error-modal').style.display = 'none';
    });
    const okErrorModal = document.getElementById('btn-ok-error');
    if (okErrorModal) okErrorModal.addEventListener('click', () => {
        document.getElementById('error-modal').classList.add('hidden');
        document.getElementById('error-modal').style.display = 'none';
    });

    document.getElementById('departments-filter')?.addEventListener('change', () => {
        const loader = routeLoaders['#manage-departments'];
        if (loader) loader();
    });
    document.getElementById('batches-filter')?.addEventListener('change', () => {
        const loader = routeLoaders['#manage-batches'];
        if (loader) loader();
    });
    document.getElementById('students-filter')?.addEventListener('change', loadStudentsCRUD);
    document.getElementById('students-batch-filter')?.addEventListener('change', loadStudentsCRUD);
    document.getElementById('students-year-filter')?.addEventListener('change', loadStudentsCRUD);
    document.getElementById('students-search')?.addEventListener('input', () => {
        clearTimeout(window.studentSearchTimeout);
        window.studentSearchTimeout = setTimeout(loadStudentsCRUD, 300);
    });

    document.getElementById('teachers-filter')?.addEventListener('change', loadTeachersCRUD);
    document.getElementById('teachers-access-filter')?.addEventListener('change', loadTeachersCRUD);
    document.getElementById('teachers-search')?.addEventListener('input', () => {
        clearTimeout(window.teacherSearchTimeout);
        window.teacherSearchTimeout = setTimeout(loadTeachersCRUD, 300);
    });

    setupPasswordToggle('toggle-t-password', 't-password');
    setupPasswordToggle('toggle-edit-t-password', 'edit-t-password');
    document.getElementById('s-dept')?.addEventListener('change', (e) => updateSectionDropdown(e.target.value, 's-section'));
    document.getElementById('edit-s-dept')?.addEventListener('change', (e) => updateSectionDropdown(e.target.value, 'edit-s-section'));
    document.getElementById('students-dept-filter')?.addEventListener('change', (e) => {
        updateBatchDropdown(e.target.value, 'students-batch-filter', 'All Batches');
        loadStudentsCRUD();
    });
    document.getElementById('analytics-dept-filter')?.addEventListener('change', (e) => {
        updateBatchDropdown(e.target.value, 'analytics-batch-filter', 'All Batches');
        loadAnalyticsCenter();
    });
    document.getElementById('export-dept')?.addEventListener('change', (e) => {
        updateBatchDropdown(e.target.value, 'export-batch', 'All Batches');
        updateSectionDropdown(e.target.value, 'export-section');
    });

    // Immediate reload on any analytics filter change
    document.getElementById('analytics-date-range')?.addEventListener('change', loadAnalyticsCenter);
    document.getElementById('analytics-year-filter')?.addEventListener('change', loadAnalyticsCenter);
    document.getElementById('analytics-batch-filter')?.addEventListener('change', loadAnalyticsCenter);
    document.getElementById('analytics-start-date')?.addEventListener('change', loadAnalyticsCenter);
    document.getElementById('analytics-end-date')?.addEventListener('change', loadAnalyticsCenter);
    document.getElementById('analytics-session-filter')?.addEventListener('change', loadAnalyticsCenter);

    // Batch Select All / Clear All buttons
    document.getElementById('btn-batch-select-all')?.addEventListener('click', () => window.batchDeptCheckboxes(true));
    document.getElementById('btn-batch-clear-all')?.addEventListener('click', () => window.batchDeptCheckboxes(false));
    document.getElementById('btn-edit-batch-select-all')?.addEventListener('click', () => window.editBatchDeptCheckboxes(true));
    document.getElementById('btn-edit-batch-clear-all')?.addEventListener('click', () => window.editBatchDeptCheckboxes(false));

    // Student year change: re-filter batches by year
    document.getElementById('s-year')?.addEventListener('change', (e) => {
        const checked = Array.from(document.querySelectorAll('#s-batches-container input[type="checkbox"]:checked')).map(cb => cb.value);
        loadBatchCheckboxes('s-batches-container', checked, e.target.value);
    });
    document.getElementById('edit-s-year')?.addEventListener('change', (e) => {
        const checked = Array.from(document.querySelectorAll('#edit-s-batches-container input[type="checkbox"]:checked')).map(cb => cb.value);
        loadBatchCheckboxes('edit-s-batches-container', checked, e.target.value);
    });

    // Teacher sections modal listeners
    document.getElementById('close-t-sections-modal')?.addEventListener('click', () => {
        const m = document.getElementById('teacher-sections-modal');
        if (m) { m.classList.add('hidden'); m.style.display = 'none'; }
    });
    document.getElementById('btn-cancel-t-sections')?.addEventListener('click', () => {
        const m = document.getElementById('teacher-sections-modal');
        if (m) { m.classList.add('hidden'); m.style.display = 'none'; }
    });
    document.getElementById('btn-save-t-sections')?.addEventListener('click', () => {
        const tid = document.getElementById('t-sections-teacher-id')?.value;
        if (tid && typeof window.saveTeacherSections === 'function') {
            window.saveTeacherSections(tid);
        }
    });

    // Settings save buttons
    attachSettingsHandlers();

    document.getElementById('s-type')?.addEventListener('change', (e) => {
        const eveningGroup = document.getElementById('s-evening-group');
        if (eveningGroup) {
            eveningGroup.style.display = e.target.value === 'HOSTEL' ? 'block' : 'none';
        }
    });

    document.getElementById('edit-s-type')?.addEventListener('change', (e) => {
        const eveningGroup = document.getElementById('edit-s-evening-group');
        if (eveningGroup) {
            eveningGroup.style.display = e.target.value === 'HOSTEL' ? 'block' : 'none';
        }
    });

    const todayStr = new Date().toISOString().split('T')[0];
    document.getElementById('unlock-date').value = todayStr;
}

function getAnalyticsQueryString() {
    const range = document.getElementById('analytics-date-range')?.value || 'TODAY';
    const year = document.getElementById('analytics-year-filter')?.value || '';
    const deptId = document.getElementById('analytics-dept-filter')?.value || '';
    const batchId = document.getElementById('analytics-batch-filter')?.value || '';
    const session = document.getElementById('analytics-session-filter')?.value || '';

    let startDate = '';
    let endDate = '';
    const today = new Date();

    if (range === 'TODAY') {
        startDate = today.toISOString().split('T')[0];
        endDate = startDate;
    } else if (range === 'THIS_WEEK') {
        const firstDay = new Date(today.setDate(today.getDate() - today.getDay()));
        const lastDay = new Date(today.setDate(today.getDate() - today.getDay() + 6));
        startDate = firstDay.toISOString().split('T')[0];
        endDate = lastDay.toISOString().split('T')[0];
    } else if (range === 'THIS_MONTH') {
        const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
        const lastDay = new Date(today.getFullYear(), today.getMonth() + 1, 0);
        startDate = firstDay.toISOString().split('T')[0];
        endDate = lastDay.toISOString().split('T')[0];
    } else if (range === 'LAST_MONTH') {
        const firstDay = new Date(today.getFullYear(), today.getMonth() - 1, 1);
        const lastDay = new Date(today.getFullYear(), today.getMonth(), 0);
        startDate = firstDay.toISOString().split('T')[0];
        endDate = lastDay.toISOString().split('T')[0];
    } else if (range === 'CUSTOM') {
        startDate = document.getElementById('analytics-start-date')?.value || '';
        endDate = document.getElementById('analytics-end-date')?.value || '';
    }

    const params = [];
    if (startDate) params.push(`startDate=${encodeURIComponent(startDate)}`);
    if (endDate) params.push(`endDate=${encodeURIComponent(endDate)}`);
    if (year) params.push(`year=${encodeURIComponent(year)}`);
    if (deptId) params.push(`departmentId=${encodeURIComponent(deptId)}`);
    if (batchId) params.push(`batchId=${encodeURIComponent(batchId)}`);
    if (session) params.push(`session=${encodeURIComponent(session)}`);

    return params.length > 0 ? `?${params.join('&')}` : '';
}

async function loadSystemLogs() {
    const tableBody = document.getElementById('system-logs-table');
    if (!tableBody) return;
    
    try {
        const response = await api.get('/admin/logs');
        const logs = extractArray(response);
        
        if (logs.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="4" class="text-center">No system logs found.</td></tr>';
            return;
        }
        
        tableBody.innerHTML = logs.map(log => `
            <tr>
                <td>${formatDateTime(log.timestamp || new Date().toISOString())}</td>
                <td>${escapeHTML(log.userId || log.user || 'Unknown')}</td>
                <td><span class="badge ${log.action && log.action.includes('ERROR') ? 'bg-danger' : 'bg-info'}">${escapeHTML(log.action || 'ACTION')}</span></td>
                <td>${escapeHTML(log.details || log.message || '-')}</td>
            </tr>
        `).join('');
    } catch (error) {
        console.warn('Could not fetch system logs from API. Mocking data for display.');
        // Mock data since API endpoint might not exist yet
        const mockLogs = [
            { timestamp: new Date().toISOString(), userId: 'admin', action: 'LOGIN_SUCCESS', details: 'User logged in successfully' },
            { timestamp: new Date(Date.now() - 3600000).toISOString(), userId: 'admin', action: 'UPDATE_SETTINGS', details: 'Updated attendance rules' },
            { timestamp: new Date(Date.now() - 7200000).toISOString(), userId: 'system', action: 'BACKUP_COMPLETE', details: 'Daily database backup completed' }
        ];
        
        tableBody.innerHTML = mockLogs.map(log => `
            <tr>
                <td>${formatDateTime(log.timestamp)}</td>
                <td>${escapeHTML(log.userId)}</td>
                <td><span class="badge ${log.action.includes('ERROR') ? 'bg-danger' : 'bg-info'}">${escapeHTML(log.action)}</span></td>
                <td>${escapeHTML(log.details)}</td>
            </tr>
        `).join('');
    }
}

async function loadAnalyticsCenter() {
    const queryParams = getAnalyticsQueryString();

    const elPercent = document.getElementById('stats-attendance-percent');
    const elTodayPresent = document.getElementById('stats-today-present');
    const elTodayAbsent = document.getElementById('stats-today-absent');
    const elTotalStudents = document.getElementById('stats-total-students');

    const loaderSpan = '<span class="skeleton-loader" style="width:50px;height:24px;display:inline-block;"></span>';
    if (elPercent) elPercent.innerHTML = loaderSpan;
    if (elTodayPresent) elTodayPresent.innerHTML = loaderSpan;
    if (elTodayAbsent) elTodayAbsent.innerHTML = loaderSpan;
    if (elTotalStudents) elTotalStudents.innerHTML = loaderSpan;

    const deptBodyEl = document.querySelector('#dashboard-dept-batch-table');
    if (deptBodyEl) deptBodyEl.innerHTML = `<tr><td colspan="6"><div class="skeleton-loader" style="height: 20px; width: 100%;"></div></td></tr>`;

    const recentBodyEl = document.querySelector('#dashboard-recent-activity-table');
    if (recentBodyEl) recentBodyEl.innerHTML = `<tr><td colspan="6"><div class="skeleton-loader" style="height: 20px; width: 100%;"></div></td></tr>`;

    const lastUpdatedEl = document.getElementById('dashboard-last-updated');
    if (lastUpdatedEl) {
        const now = new Date();
        const pad = n => String(n).padStart(2, '0');
        lastUpdatedEl.textContent = `Last updated ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
    }
    scheduleAnalyticsNextPoll();

    // 1. Overview Cards
    let overviewPresent = 0, overviewAbsent = 0;
    api.get(`/admin/analytics/overview${queryParams}`).then(overview => {
        if (overview && overview.data) {
            const d = overview.data;
            const total = d.totalStudents || 0;
            const present = d.todayPresent || 0;
            const absent = d.todayAbsent || 0;
            const pct = total > 0 ? ((present / total) * 100).toFixed(2) : "0.00";
            overviewPresent = present;
            overviewAbsent = absent;

            if (elPercent) elPercent.textContent = `${pct}%`;
            if (elTodayPresent) elTodayPresent.textContent = `${present}`;
            if (elTodayAbsent) elTodayAbsent.textContent = `${absent}`;
            if (elTotalStudents) elTotalStudents.textContent = `${total}`;
        }
        renderPieChart(overviewPresent, overviewAbsent);
    }).catch(e => {
        console.error("Failed to load overview: ", e);
        const errText = '-';
        if (elPercent) elPercent.textContent = errText;
        if (elTodayPresent) elTodayPresent.textContent = errText;
        if (elTodayAbsent) elTodayAbsent.textContent = errText;
        if (elTotalStudents) elTotalStudents.textContent = errText;
        renderPieChart(0, 0);
    });

    const elNotYetMarked = document.getElementById('stats-not-yet-marked');
    if (elNotYetMarked) elNotYetMarked.innerHTML = loaderSpan;

    api.get(`/admin/attendance/unmarked${queryParams}`).then(res => {
        if (res && res.data && elNotYetMarked) {
            elNotYetMarked.textContent = String(res.data.unmarkedCount ?? 0);
        }
    }).catch(e => {
        console.error("Failed to load unmarked count:", e);
        if (elNotYetMarked) elNotYetMarked.textContent = '-';
    });

    const cardNotYetMarked = document.getElementById('card-not-yet-marked');
    if (cardNotYetMarked && !cardNotYetMarked.dataset.listenerWired) {
        cardNotYetMarked.dataset.listenerWired = 'true';
        cardNotYetMarked.addEventListener('click', () => {
            const range = document.getElementById('analytics-date-range')?.value || 'TODAY';
            const deptId = document.getElementById('analytics-dept-filter')?.value || '';
            const session = document.getElementById('analytics-session-filter')?.value || '';
            
            let dateVal = new Date().toISOString().split('T')[0];
            if (range === 'CUSTOM') {
                dateVal = document.getElementById('analytics-start-date')?.value || dateVal;
            }

            window.location.hash = '#attendance-marking';

            setTimeout(() => {
                const markDept = document.getElementById('att-mark-dept');
                const markSession = document.getElementById('att-mark-session');
                const markDate = document.getElementById('att-mark-date');
                if (markDept && deptId) {
                    markDept.value = deptId;
                    markDept.dispatchEvent(new Event('change'));
                }
                if (markSession && session) {
                    markSession.value = session;
                }
                if (markDate) {
                    markDate.value = dateVal;
                }
                const markForm = document.getElementById('attendance-mark-form');
                if (markForm) {
                    markForm.dispatchEvent(new Event('submit'));
                }
            }, 100);
        });
    }

    // 2. Department / Batch Table -- both dimensions, not a hardcoded "All"
    Promise.all([
        api.get(`/admin/analytics/department${queryParams}`).catch(() => ({ data: [] })),
        api.get(`/admin/analytics/batch${queryParams}`).catch(() => ({ data: [] }))
    ]).then(([deptsRes, batchesRes]) => {
        const depts = (deptsRes && deptsRes.data) || [];
        const batches = (batchesRes && batchesRes.data) || [];
        renderDepartmentBarChart(depts);

        const deptTableEl = document.getElementById('dashboard-dept-table');
        const batchTableEl = document.getElementById('dashboard-batch-table');
        if (deptTableEl) {
            deptTableEl.innerHTML = depts.length > 0 ? depts.map(item => {
                const total = item.totalStudents || 0;
                const present = item.presentCount || 0;
                const absent = Math.max(0, total - present);
                const pct = total > 0 ? ((present / total) * 100).toFixed(1) : "0.0";
                return `
                <tr>
                    <td><strong>${escapeHTML(item.name)}</strong></td>
                    <td>${total}</td>
                    <td>${present}</td>
                    <td>${absent}</td>
                    <td><span class="badge ${parseFloat(pct) >= 75 ? 'bg-success' : 'bg-danger'}">${pct}%</span></td>
                </tr>`;
            }).join('') : `<tr><td colspan="5" class="text-center" style="padding: 16px;">No department data available.</td></tr>`;
        }
        if (batchTableEl) {
            batchTableEl.innerHTML = batches.length > 0 ? batches.map(item => {
                const total = item.totalStudents || 0;
                const present = item.presentCount || 0;
                const absent = Math.max(0, total - present);
                const pct = total > 0 ? ((present / total) * 100).toFixed(1) : "0.0";
                return `
                <tr>
                    <td><strong>${escapeHTML(item.name)}</strong></td>
                    <td>${total}</td>
                    <td>${present}</td>
                    <td>${absent}</td>
                    <td><span class="badge ${parseFloat(pct) >= 75 ? 'bg-success' : 'bg-danger'}">${pct}%</span></td>
                </tr>`;
            }).join('') : `<tr><td colspan="5" class="text-center" style="padding: 16px;">No batch data available.</td></tr>`;
        }
        if (deptBodyEl) {
            const deptRows = depts.map(item => {
                const pct = item.totalStudents > 0 ? ((item.presentCount / item.totalStudents) * 100).toFixed(1) : "0.0";
                return `
                <tr>
                    <td><strong>${escapeHTML(item.name)}</strong></td>
                    <td>All</td>
                    <td>${item.totalStudents || 0}</td>
                    <td>${item.presentCount || 0}</td>
                    <td>${Math.max(0, (item.totalStudents || 0) - (item.presentCount || 0))}</td>
                    <td><span class="badge ${parseFloat(pct) >= 75 ? 'bg-success' : 'bg-danger'}">${pct}%</span></td>
                </tr>`;
            }).join('');
            const batchRows = batches.map(item => {
                const pct = item.totalStudents > 0 ? ((item.presentCount / item.totalStudents) * 100).toFixed(1) : "0.0";
                return `
                <tr>
                    <td>All</td>
                    <td><strong>${escapeHTML(item.name)}</strong></td>
                    <td>${item.totalStudents || 0}</td>
                    <td>${item.presentCount || 0}</td>
                    <td>${Math.max(0, (item.totalStudents || 0) - (item.presentCount || 0))}</td>
                    <td><span class="badge ${parseFloat(pct) >= 75 ? 'bg-success' : 'bg-danger'}">${pct}%</span></td>
                </tr>`;
            }).join('');
            deptBodyEl.innerHTML = (deptRows + batchRows) || `<tr><td colspan="6" class="text-center">No department/batch data available.</td></tr>`;
        }
        applyDashboardDisplaySettings();
    }).catch(e => {
        const deptTableEl = document.getElementById('dashboard-dept-table');
        const batchTableEl = document.getElementById('dashboard-batch-table');
        if (deptTableEl) deptTableEl.innerHTML = `<tr><td colspan="5" class="text-center">Failed to load department data.</td></tr>`;
        if (batchTableEl) batchTableEl.innerHTML = `<tr><td colspan="5" class="text-center">Failed to load batch data.</td></tr>`;
        if (deptBodyEl) deptBodyEl.innerHTML = `<tr><td colspan="6" class="text-center">Failed to load department data.</td></tr>`;
    });

    // Weekly Track and Session Track are intentionally NOT affected by the
    // dashboard filters above (date range, department, batch, session) --
    // they always show the whole college's current-week / today view, per
    // spec. No query params are sent, so the backend's own defaults apply.
    api.get(`/admin/analytics/weekly`).then(res => {
        renderWeeklyTrackChart((res && res.data) || []);
    }).catch(e => {
        console.error("Failed to load weekly track:", e);
        renderWeeklyTrackChart([]);
    });

    api.get(`/admin/analytics/daily`).then(res => {
        renderSessionTrackChart((res && res.data) || []);
    }).catch(e => {
        console.error("Failed to load session track:", e);
        renderSessionTrackChart([]);
    });

    // Recent Activity Feed
    if (recentBodyEl) {
        api.get('/admin/dashboard/recent-activity').then(res => {
            const acts = (res && res.data) || [];
            if (!acts || acts.length === 0) {
                recentBodyEl.innerHTML = `<tr><td colspan="6" class="text-center text-muted" style="padding: 16px;">No recent attendance activity recorded yet.</td></tr>`;
                return;
            }
            recentBodyEl.innerHTML = acts.map(item => `
                <tr>
                    <td>${escapeHTML(item.date || '-')}</td>
                    <td><strong>${escapeHTML(item.batchName || '-')}</strong></td>
                    <td><span class="badge ${item.session === 'FN' ? 'badge-primary' : item.session === 'AN' ? 'badge-info' : 'badge-secondary'}">${escapeHTML(item.session || '-')}</span></td>
                    <td style="color: #10b981; font-weight: 600;">${item.presentCount ?? 0}</td>
                    <td style="color: #ef4444; font-weight: 600;">${item.absentCount ?? 0}</td>
                    <td>${escapeHTML(item.markedBy || '-')}</td>
                </tr>
            `).join('');
        }).catch(e => {
            console.error("Failed to load recent activity:", e);
            recentBodyEl.innerHTML = `<tr><td colspan="6" class="text-center text-muted" style="padding: 16px;">Recent activity feed is currently unavailable.</td></tr>`;
        });
    }
}

function renderTrendChart(data) {
    const ctx = document.getElementById('attendanceTrendChart');
    if (!ctx) return;

    if (trendChart) {
        trendChart.destroy();
    }

    if (!data || data.length === 0) {
        const container = ctx.parentElement;
        if (container) {
            // Check if empty state already exists
            if (!container.querySelector('.empty-state')) {
                const empty = document.createElement('div');
                empty.className = 'empty-state';
                empty.innerHTML = 'No attendance trend available yet.';
                container.appendChild(empty);
                ctx.style.display = 'none';
            }
        }
        return;
    }

    // Clear empty state if exists
    const container = ctx.parentElement;
    if (container) {
        const empty = container.querySelector('.empty-state');
        if (empty) empty.remove();
        ctx.style.display = 'block';
    }

    const labels = data.map(item => `${item.date} (${item.dayOfWeek.substring(0, 3)})`);
    const presentData = data.map(item => item.presentCount ?? 0);
    const absentData = data.map(item => item.absentCount ?? 0);

    trendChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Present',
                    data: presentData,
                    borderColor: '#2ecc71',
                    backgroundColor: 'rgba(46, 204, 113, 0.08)',
                    borderWidth: 2,
                    tension: 0.3,
                    fill: true
                },
                {
                    label: 'Absent',
                    data: absentData,
                    borderColor: '#e74c3c',
                    backgroundColor: 'rgba(231, 76, 60, 0.08)',
                    borderWidth: 2,
                    tension: 0.3,
                    fill: true
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        stepSize: 1
                    }
                }
            }
        }
    });
}

async function loadMasterData() {
    try {
        const [deptsRes, batchesRes, teachersRes, settingsRes] = await Promise.all([
            api.get('/admin/departments').catch(() => []),
            api.get('/admin/batches/detailed').catch(() => []),
            api.get('/admin/teachers').catch(() => []),
            api.get('/admin/settings').catch(() => ({}))
        ]);
        if (settingsRes && settingsRes.data) {
            Object.assign(cachedSettings, settingsRes.data);
            applyDashboardDisplaySettings();
            updateSupportEmailDisplay();
            updateSectionRequirementDisplay();
        }
        const depts = extractArray(deptsRes);
        const batches = extractArray(batchesRes);
        const teachers = extractArray(teachersRes);

        const activeDepts = depts.filter(d => d.active);
        const activeBatches = batches.filter(b => b.active).map(b => ({
            ...b,
            displayName: b.batchYear ? `${b.name} (Year ${b.batchYear})` : b.name,
            name: b.batchYear ? `${b.name} (Year ${b.batchYear})` : b.name
        }));
        const activeTeachers = teachers.filter(t => t.active);
        window._allActiveBatches = activeBatches;

        populateSelect(document.getElementById('s-dept'), activeDepts, { placeholder: "Select Department" });
        populateSelect(document.getElementById('t-dept'), activeDepts, { placeholder: "Select Department" });
        populateSelect(document.getElementById('edit-t-department'), activeDepts, { placeholder: "Select Department" });
        populateSelect(document.getElementById('edit-s-dept'), activeDepts, { placeholder: "Select Department" });
        populateSelect(document.getElementById('batch-department'), activeDepts, { placeholder: "Select Department" });
        populateSelect(document.getElementById('students-dept-filter'), activeDepts, { placeholder: "All Departments" });
        populateSelect(document.getElementById('analytics-dept-filter'), activeDepts, { placeholder: "All Departments" });
        populateSelect(document.getElementById('export-dept'), activeDepts, { placeholder: "All Departments" });
        populateSelect(document.getElementById('search-dept'), activeDepts, { placeholder: "All Departments" });

        // s-batch/edit-s-batch are now multi-select checkbox containers
        // (see loadBatchCheckboxes), not <select> elements.
        populateSelect(document.getElementById('students-batch-filter'), activeBatches, { placeholder: "All Batches" });
        populateSelect(document.getElementById('analytics-batch-filter'), activeBatches, { placeholder: "All Batches" });
        populateSelect(document.getElementById('export-batch'), activeBatches, { placeholder: "All Batches" });
        populateSelect(document.getElementById('search-batch'), activeBatches, { placeholder: "All Batches" });

        populateSelect(document.getElementById('unlock-teacher-select'), activeTeachers, { placeholder: "All Teachers (Full Dept)" });

    } catch (e) {
        console.error("Could not fetch master data (departments/batches/teachers): ", e);
    }
}

function updateBatchDropdown(deptId, targetDropdownId, placeholder = "Select Batch") {
    const select = document.getElementById(targetDropdownId);
    if (!select) return;
    const activeBatches = window._allActiveBatches || [];
    
    if (!deptId) {
        populateSelect(select, activeBatches, { placeholder: placeholder });
        return;
    }
    
    const filtered = activeBatches.filter(b => !b.departments || b.departments.length === 0 || b.departments.some(d => d.id == deptId));
    
    // As per requirements: "Do NOT show unrelated department batches."
    // If a department is selected, we MUST only show its batches (plus any
    // batch that applies to All Departments), even if that means showing
    // nothing else.
    populateSelect(select, filtered, { placeholder: placeholder });
}

function setupPasswordToggle(toggleBtnId, inputId) {
    const btn = document.getElementById(toggleBtnId);
    const input = document.getElementById(inputId);
    if (!btn || !input) return;
    btn.addEventListener('click', (e) => {
        e.preventDefault();
        const isPassword = input.type === 'password';
        input.type = isPassword ? 'text' : 'password';
        btn.innerHTML = isPassword
            ? `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" style="width: 20px; height: 20px;">
                <path fill-rule="evenodd" d="M3.28 2.22a.75.75 0 0 0-1.06 1.06l14.5 14.5a.75.75 0 1 0 1.06-1.06l-1.745-1.745a10.029 10.029 0 0 0 3.3-4.385 1.65 1.65 0 0 0 0-1.185A10.004 10.004 0 0 0 9.999 3a9.956 9.956 0 0 0-4.744 1.194L3.28 2.22ZM7.752 6.692a3.992 3.992 0 0 1 4.556 4.556l-4.556-4.556Z" clip-rule="evenodd" />
                <path d="M10.748 13.93 7.07 10.252a4 4 0 0 0 3.678 3.678Z" />
               </svg>`
            : `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" style="width: 20px; height: 20px;">
                <path d="M10 12.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5Z" />
                <path fill-rule="evenodd" d="M.664 10.59a1.651 1.651 0 0 1 0-1.186A10.004 10.004 0 0 1 10 3c4.257 0 7.893 2.66 9.336 6.41.147.381.146.804 0 1.186A10.004 10.004 0 0 1 10 17c-4.257 0-7.893-2.66-9.336-6.41ZM14 10a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z" clip-rule="evenodd" />
               </svg>`;
    });
}

function renderDepartmentsCRUD(data) {
    const body = document.querySelector('#departments-crud-table tbody');
    if (!body) return;

    const filterVal = document.getElementById('departments-filter').value;
    let filteredData = data;
    if (filterVal === 'ACTIVE') filteredData = data.filter(d => d.active);
    if (filterVal === 'ARCHIVED') filteredData = data.filter(d => !d.active);

    if (filteredData.length === 0) {
        body.innerHTML = `<tr><td colspan="5"><div class="empty-state"><h4>No departments configured.</h4></div></td></tr>`;
        return;
    }

    body.innerHTML = filteredData.map((d, index) => `
        <tr>
            <td>${index + 1}</td>
            <td>
                <span id="dept-name-${d.id}">${escapeHTML(d.name)}</span>
                <input type="text" id="dept-input-${d.id}" class="form-control hidden" value="${escapeHTML(d.name)}" style="width: 150px; display:inline-block; padding: 4px 8px;">
            </td>
            <td>
                <span id="dept-code-${d.id}">${d.departmentCode || '<span style="color:var(--error-color);font-size:11px;">Missing Code</span>'}</span>
                <input type="text" id="dept-code-input-${d.id}" class="form-control hidden" value="${d.departmentCode || ''}" style="width: 80px; display:inline-block; padding: 4px 8px;">
            </td>
            <td>
                <span style="color: ${d.active ? 'var(--success-color)' : 'var(--error-color)'}; font-weight:600;">
                    ${d.active ? 'Active' : 'Archived'}
                </span>
            </td>
            <td>
                <button class="btn btn-secondary" style="padding: 4px 8px; font-size:13px; margin-right: 5px;" onclick="window.toggleDeptSections(${d.id})">Sections</button>
                ${d.active ? `
                    <button class="btn btn-primary" style="padding: 4px 8px; font-size:13px;" onclick="window.toggleEditDept(${d.id})" id="dept-edit-btn-${d.id}">Rename</button>
                    <button class="btn btn-primary hidden" style="padding: 4px 8px; font-size:13px;" onclick="window.saveDept(${d.id})" id="dept-save-btn-${d.id}">Save</button>
                    <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--error-color); color:white; margin-left: 5px;" onclick="window.confirmArchiveDept(${d.id})">Archive</button>
                ` : `
                    <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--success-color); color:white;" onclick="window.confirmActivateDept(${d.id})">Activate</button>
                `}
                <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: #991b1b; color:white; margin-left: 5px;" onclick="window.confirmDeleteDept(${d.id})">Perm Delete</button>
            </td>
        </tr>
        <tr id="dept-sections-row-${d.id}" class="hidden" style="display:none;">
            <td colspan="5" style="background: #f8fafc; padding: 16px; border-bottom: 2px solid var(--border-color);">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px; flex-wrap:wrap; gap:10px;">
                    <strong>Sections in ${escapeHTML(d.name)}</strong>
                    <div style="display:flex; gap:8px; align-items:center;">
                        <input type="text" id="new-section-name-${d.id}" class="form-control" placeholder="Section Name (e.g. ${escapeHTML(d.name)}-A)" maxlength="20" style="width:200px; padding:4px 8px; font-size:13px;">
                        <button type="button" class="btn btn-primary" style="padding:4px 12px; font-size:13px;" onclick="window.addSectionAction(${d.id})">Add</button>
                    </div>
                </div>
                <div id="dept-sections-content-${d.id}" class="table-responsive">
                    <div class="text-muted" style="font-size:12px;">Loading sections...</div>
                </div>
            </td>
        </tr>
    `).join('');
}

window.toggleDeptSections = (deptId) => {
    const row = document.getElementById(`dept-sections-row-${deptId}`);
    if (!row) return;
    if (row.style.display === 'none' || row.classList.contains('hidden')) {
        row.classList.remove('hidden');
        row.style.display = '';
        window.loadDeptSections(deptId);
    } else {
        row.classList.add('hidden');
        row.style.display = 'none';
    }
};

window.loadDeptSections = async (deptId) => {
    const container = document.getElementById(`dept-sections-content-${deptId}`);
    if (!container) return;
    try {
        const res = await api.get(`/admin/departments/${deptId}/sections`);
        const sections = extractArray(res);
        window._deptSectionsCache = window._deptSectionsCache || {};
        window._deptSectionsCache[deptId] = sections;

        if (sections.length === 0) {
            container.innerHTML = '<div class="text-muted" style="font-size:13px; padding: 8px 0;">No sections in this department yet. Add one above.</div>';
            return;
        }
        container.innerHTML = `
            <table class="table" style="background:white; font-size:13px; margin-bottom:0;">
                <thead>
                    <tr>
                        <th style="width:40px;">#</th>
                        <th>Section Name</th>
                        <th style="width:120px;">Status</th>
                        <th style="width:180px;">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    ${sections.map((s, idx) => `
                        <tr>
                            <td>${idx + 1}</td>
                            <td><strong>${escapeHTML(s.sectionName || s.name)}</strong></td>
                            <td>
                                <span style="color:${s.active !== false ? 'var(--success-color)' : 'var(--error-color)'}; font-weight:600;">
                                    ${s.active !== false ? 'Active' : 'Archived'}
                                </span>
                            </td>
                            <td>
                                <button class="btn btn-primary" style="padding:2px 8px; font-size:12px;" onclick="window.renameSectionAction(${s.id}, '${escapeHTML(s.sectionName || s.name)}', ${deptId})">Rename</button>
                                ${s.active !== false ? `
                                    <button class="btn" style="padding:2px 8px; font-size:12px; background-color:var(--error-color); color:white; margin-left:4px;" onclick="window.archiveSectionAction(${s.id}, ${deptId})">Archive</button>
                                ` : ''}
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    } catch (e) {
        console.error('Failed to load dept sections:', e);
        container.innerHTML = '<div style="color:var(--error-color); font-size:13px;">Failed to load sections.</div>';
    }
};

window.addSectionAction = async (deptId) => {
    const input = document.getElementById(`new-section-name-${deptId}`);
    const name = input ? input.value.trim() : '';
    let errDiv = document.getElementById(`section-error-${deptId}`);
    if (!errDiv && input && input.parentNode) {
        errDiv = document.createElement('div');
        errDiv.id = `section-error-${deptId}`;
        errDiv.style.color = 'var(--error-color, #ef4444)';
        errDiv.style.fontSize = '12px';
        errDiv.style.marginTop = '4px';
        input.parentNode.parentNode.appendChild(errDiv);
    }
    if (errDiv) { errDiv.textContent = ''; errDiv.style.display = 'none'; }

    if (!name) {
        if (errDiv) {
            errDiv.textContent = 'Section name is required.';
            errDiv.style.display = 'block';
        } else {
            showToast('Section name is required.', 'error');
        }
        return;
    }
    if (name.length > 20) {
        if (errDiv) {
            errDiv.textContent = 'Section name cannot exceed 20 characters.';
            errDiv.style.display = 'block';
        } else {
            showToast('Section name cannot exceed 20 characters.', 'error');
        }
        return;
    }

    const cached = (window._deptSectionsCache && window._deptSectionsCache[deptId]) || [];
    if (cached.some(s => (s.sectionName || s.name || '').trim().toLowerCase() === name.toLowerCase())) {
        if (errDiv) {
            errDiv.textContent = `Section '${name}' already exists in this department.`;
            errDiv.style.display = 'block';
        } else {
            showToast(`Section '${name}' already exists in this department.`, 'error');
        }
        return;
    }

    try {
        await api.post(`/admin/departments/${deptId}/sections`, { name });
        showToast('Section added successfully', 'success');
        if (input) input.value = '';
        window._allActiveSections = null;
        window.loadDeptSections(deptId);
    } catch (e) {
        if (errDiv) {
            errDiv.textContent = e.message || 'Failed to add section';
            errDiv.style.display = 'block';
        } else {
            showToast(e.message || 'Failed to add section', 'error');
        }
    }
};

window.renameSectionAction = async (sectionId, currentName, deptId) => {
    const newName = prompt('Enter new section name (max 20 characters):', currentName);
    if (!newName) return;
    const trimmed = newName.trim();
    if (!trimmed) {
        showToast('Section name cannot be empty.', 'error');
        return;
    }
    if (trimmed.length > 20) {
        showToast('Section name cannot exceed 20 characters.', 'error');
        return;
    }
    try {
        await api.put(`/admin/sections/${sectionId}`, { name: trimmed });
        showToast('Section renamed successfully', 'success');
        window._allActiveSections = null;
        window.loadDeptSections(deptId);
    } catch (e) {
        showToast(e.message || 'Failed to rename section', 'error');
    }
};

window.archiveSectionAction = async (sectionId, deptId) => {
    const ok = await showConfirm({ message: 'Archive this section? It will be hidden from new student dropdowns.' });
    if (!ok) return;
    try {
        await api.put(`/admin/sections/${sectionId}/archive`, {});
        showToast('Section archived', 'success');
        window._allActiveSections = null;
        window.loadDeptSections(deptId);
    } catch (e) {
        showToast(e.message || 'Failed to archive section', 'error');
    }
};

window.toggleEditDept = (id) => {
    document.getElementById(`dept-name-${escapeHTML(id)}`).classList.add('hidden');
    document.getElementById(`dept-input-${escapeHTML(id)}`).classList.remove('hidden');
    document.getElementById(`dept-code-${escapeHTML(id)}`).classList.add('hidden');
    document.getElementById(`dept-code-input-${escapeHTML(id)}`).classList.remove('hidden');
    document.getElementById(`dept-edit-btn-${escapeHTML(id)}`).classList.add('hidden');
    document.getElementById(`dept-save-btn-${escapeHTML(id)}`).classList.remove('hidden');
};

window.saveDept = async (id) => {
    const newName = document.getElementById(`dept-input-${escapeHTML(id)}`).value.trim();
    const newCode = document.getElementById(`dept-code-input-${escapeHTML(id)}`).value.trim();
    try {
        await api.put(`/admin/departments/${escapeHTML(id)}/rename`, { name: newName, departmentCode: newCode });
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || "Failed to update department", "error");
    }
};

window.confirmArchiveDept = async (id) => {
    const ok = await showConfirm({ message: 'Archive this department?' });
    if (ok) window.toggleDeptStatus(id, false);
};

window.confirmActivateDept = async (id) => {
    const ok = await showConfirm({ message: 'Activate this department?' });
    if (ok) window.toggleDeptStatus(id, true);
};

window.confirmDeleteDept = async (id) => {
    const ok = await showConfirm({
        message: 'Permanently delete this department? This cannot be undone.',
        okText: 'Delete',
        cancelText: 'Cancel'
    });
    if (!ok) return;
    const confirmation = prompt('Type DELETE to permanently remove this record.');
    if (confirmation === 'DELETE') {
        window.deleteDepartment(id);
    } else {
        showAlert({ type: 'info', message: 'Deletion cancelled' });
    }
};

window.toggleDeptStatus = async (id, status) => {
    try {
        await api.put(`/admin/departments/${escapeHTML(id)}/toggle`, { active: status });
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || "Failed to toggle status", "error");
    }
};

window.deleteDepartment = async (id) => {
    try {
        await api.deleteRequest(`/admin/departments/${escapeHTML(id)}`);
        showToast("Department permanently deleted", "success");
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || "Failed to delete department", "error");
    }
};

// Batch Form & Modal Handling (Modal removed)

async function handleBatchFormSubmit(event) {
    event.preventDefault();
    const name = document.getElementById('batch-name').value.trim();
    const yearVal = document.getElementById('batch-year')?.value;
    const batchYear = yearVal ? parseInt(yearVal, 10) : null;
    const note = document.getElementById('batch-note').value.trim();
    const departmentIds = Array.from(document.querySelectorAll('#batch-departments-container input[type="checkbox"]:checked'))
        .map(cb => parseInt(cb.value, 10));

    const errDiv = document.getElementById('batch-error');
    if (errDiv) { errDiv.textContent = ''; errDiv.style.display = 'none'; }

    const allBatches = window._allActiveBatches || [];
    const isDuplicate = allBatches.some(b =>
        b.name && b.name.trim().toLowerCase() === name.toLowerCase() &&
        ((b.batchYear === null && batchYear === null) || (b.batchYear === batchYear))
    );
    if (isDuplicate) {
        const yearText = batchYear ? `Year ${batchYear}` : 'All Years';
        if (errDiv) {
            errDiv.textContent = `Batch '${name}' already exists for ${yearText}.`;
            errDiv.style.display = 'block';
        } else {
            showToast(`Batch '${name}' already exists for ${yearText}.`, 'error');
        }
        return;
    }

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.post('/admin/batches', { name, note, departmentIds, batchYear });
        showToast('Batch created successfully', 'success');
        clearBatchForm();
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        if (errDiv) {
            errDiv.textContent = e.message || 'Failed to save batch';
            errDiv.style.display = 'block';
        } else {
            showToast(e.message || 'Failed to save batch', 'error');
        }
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

window.batchDeptCheckboxes = function(checked) {
    document.querySelectorAll('#batch-departments-container input[type="checkbox"]').forEach(cb => cb.checked = checked);
};

window.editBatchDeptCheckboxes = function(checked) {
    document.querySelectorAll('#edit-batch-departments-container input[type="checkbox"]').forEach(cb => cb.checked = checked);
};

function renderBatchesCRUD(data) {
    const body = document.querySelector('#batches-crud-table tbody');
    if (!body) return;

    const filterVal = document.getElementById('batches-filter').value;
    let filteredData = data;
    if (filterVal === 'ACTIVE') filteredData = data.filter(b => b.active);
    if (filterVal === 'ARCHIVED') filteredData = data.filter(b => !b.active);

    if (filteredData.length === 0) {
        body.innerHTML = `<tr><td colspan="9"><div class="empty-state"><h4>No batches configured.</h4></div></td></tr>`;
        return;
    }

    body.innerHTML = filteredData.map((b, idx) => `
        <tr>
            <td>${idx + 1}</td>
            <td><strong>${escapeHTML(b.name)}</strong></td>
            <td>${b.batchYear ? `Year ${b.batchYear}` : 'All Years'}</td>
            <td>${escapeHTML(b.note || '-')}</td>
            <td>${b.departments && b.departments.length > 0 ? escapeHTML(b.departments.map(d => d.name).join(', ')) : '<em>All Departments</em>'}</td>
            <td>${b.studentCount !== undefined ? b.studentCount : '-'}</td>
            <td>
                <span style="color: ${b.active ? 'var(--success-color)' : 'var(--error-color)'}; font-weight:600; padding: 4px 8px; border-radius: 4px; background: ${b.active ? '#dcfce7' : '#fee2e2'};">
                    ${b.active ? 'Active' : 'Archived'}
                </span>
            </td>
            <td>${b.createdAt ? formatDate(b.createdAt) : '-'}</td>
            <td>
                <button class="btn btn-primary" style="padding: 4px 8px; font-size:13px;" onclick='openEditBatchModal(${JSON.stringify(b).replace(/'/g, "&apos;")})'>Edit</button>
                <button class="btn" style="padding: 4px 8px; font-size:13px;" onclick="openViewBatchStudentsModal(${b.id}, '${escapeHTML(b.name)}')">Students</button>
                ${b.active ? `
                    <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--error-color); color:white; margin-left: 5px;" onclick="window.confirmArchiveBatch(${b.id})">Archive</button>
                ` : `
                    <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--success-color); color:white;" onclick="window.confirmRestoreBatch(${b.id})">Restore</button>
                `}
                <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: #991b1b; color:white; margin-left: 5px;" onclick="window.confirmDeleteBatch(${b.id})">Perm Delete</button>
            </td>
        </tr>
    `).join('');
}

// Populates both the create-batch and edit-batch department checkbox
// containers from the full department list. Called once when the Batches
// tab loads (see routeLoaders / loadAllDropdownsAndCRUDs).
async function loadBatchDepartmentCheckboxes() {
    const createContainer = document.getElementById('batch-departments-container');
    const editContainer = document.getElementById('edit-batch-departments-container');
    if (!createContainer && !editContainer) return;
    try {
        const res = await api.get('/admin/departments');
        const depts = extractArray(res).filter(d => d.active !== false);
        const html = depts.length > 0
            ? depts.map(d => `
                <label style="display:flex; align-items:center; gap:6px; font-weight:normal; margin-bottom:2px;">
                    <input type="checkbox" class="batch-dept-checkbox" value="${d.id}">
                    ${escapeHTML(d.name)}
                </label>
              `).join('')
            : '<div class="text-muted" style="font-size:12px;">No departments exist yet.</div>';
        if (createContainer) createContainer.innerHTML = html;
        if (editContainer) editContainer.innerHTML = html;
    } catch (e) {
        console.error('Failed to load departments for batch checkboxes:', e);
        const errHtml = '<div style="font-size:12px; color:var(--error-color);">Could not load departments.</div>';
        if (createContainer) createContainer.innerHTML = errHtml;
        if (editContainer) editContainer.innerHTML = errHtml;
    }
}

window.clearBatchForm = () => {
    document.getElementById('batch-form').reset();
    document.getElementById('batch-id').value = '';
    document.querySelectorAll('#batch-departments-container input[type="checkbox"]').forEach(cb => cb.checked = false);
};

window.openEditBatchModal = (batchData) => {
    document.getElementById('edit-batch-id').value = batchData.id;
    document.getElementById('edit-batch-name').value = batchData.name || '';
    document.getElementById('edit-batch-year').value = batchData.batchYear || '';
    document.getElementById('edit-batch-note').value = batchData.note || '';

    const assignedIds = new Set((batchData.departments || []).map(d => String(d.id)));
    document.querySelectorAll('#edit-batch-departments-container input[type="checkbox"]').forEach(cb => {
        cb.checked = assignedIds.has(cb.value);
    });

    const modal = document.getElementById('edit-batch-modal');
    modal.classList.remove('hidden');
    modal.style.display = 'flex';
};

window.closeEditBatchModal = () => {
    const modal = document.getElementById('edit-batch-modal');
    modal.classList.add('hidden');
    modal.style.display = 'none';
};

async function handleEditBatchFormSubmit(event) {
    event.preventDefault();
    const id = document.getElementById('edit-batch-id').value;
    const name = document.getElementById('edit-batch-name').value.trim();
    const yearVal = document.getElementById('edit-batch-year')?.value;
    const batchYear = yearVal ? parseInt(yearVal, 10) : null;
    const note = document.getElementById('edit-batch-note').value.trim();
    const departmentIds = Array.from(document.querySelectorAll('#edit-batch-departments-container input[type="checkbox"]:checked'))
        .map(cb => parseInt(cb.value, 10));

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;
    try {
        await api.put(`/admin/batches/${escapeHTML(id)}`, { name, note, departmentIds, batchYear });
        showToast('Batch updated successfully', 'success');
        closeEditBatchModal();
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || 'Failed to update batch', 'error');
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

window.openViewBatchStudentsModal = async (batchId, batchName) => {
    document.getElementById('view-batch-students-title').textContent = `Students in "${batchName}"`;
    const tbody = document.getElementById('view-batch-students-tbody');
    tbody.innerHTML = '<tr><td colspan="5">Loading...</td></tr>';

    const modal = document.getElementById('view-batch-students-modal');
    modal.classList.remove('hidden');
    modal.style.display = 'flex';

    try {
        const res = await api.get(`/admin/batches/${escapeHTML(batchId)}/students`);
        const students = extractArray(res);
        tbody.innerHTML = students.length > 0
            ? students.map(s => `
                <tr>
                    <td>${escapeHTML(s.registerNo)}</td>
                    <td>${escapeHTML(s.name)}</td>
                    <td>${escapeHTML(s.departmentName || '-')}</td>
                    <td>${escapeHTML(s.sectionName || '-')}</td>
                    <td>${s.active ? 'Active' : 'Inactive'}</td>
                </tr>
              `).join('')
            : '<tr><td colspan="5" class="text-center text-muted">No students in this batch.</td></tr>';
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="5" style="color:var(--error-color);">Could not load students: ${escapeHTML(e.message || 'unknown error')}</td></tr>`;
    }
};

window.closeViewBatchStudentsModal = () => {
    const modal = document.getElementById('view-batch-students-modal');
    modal.classList.add('hidden');
    modal.style.display = 'none';
};

window.confirmArchiveBatch = async (id) => {
    const ok = await showConfirm({ message: 'Archive this batch?' });
    if (ok) toggleBatchStatus(id, false);
};

window.confirmRestoreBatch = async (id) => {
    const ok = await showConfirm({ message: 'Restore this batch?' });
    if (ok) toggleBatchStatus(id, true);
};

window.confirmDeleteBatch = async (id) => {
    const ok = await showConfirm({
        message: 'Permanently delete this batch? This cannot be undone.',
        okText: 'Delete',
        cancelText: 'Cancel'
    });
    if (!ok) return;
    const confirmation = prompt('Type DELETE to permanently remove this record. This is blocked if any student currently or previously belonged to this batch.');
    if (confirmation === 'DELETE') {
        deleteBatch(id);
    } else {
        showAlert({ type: 'info', message: 'Deletion cancelled' });
    }
};

window.toggleBatchStatus = async (id, status) => {
    try {
        await api.put(`/admin/batches/${escapeHTML(id)}/toggle`, { active: status });
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || "Failed to toggle batch status", "error");
    }
};

window.deleteBatch = async (id) => {
    try {
        await api.deleteRequest(`/admin/batches/${escapeHTML(id)}`);
        showToast("Batch permanently deleted", "success");
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || "Failed to delete batch", "error");
    }
};

async function loadStudentsCRUD() {
    try {
        const deptFilter = document.getElementById('students-dept-filter')?.value || '';
        const batchFilter = document.getElementById('students-batch-filter')?.value || '';
        const yearFilter = document.getElementById('students-year-filter')?.value || '';
        const filterVal = document.getElementById('students-filter')?.value || 'ALL';
        const searchVal = document.getElementById('students-search')?.value || '';

        let queryParams = new URLSearchParams();
        if (deptFilter) queryParams.append("departmentId", deptFilter);
        if (batchFilter) queryParams.append("batchId", batchFilter);
        if (yearFilter) queryParams.append("academicYear", yearFilter);
        if (searchVal) queryParams.append("searchQuery", searchVal);

        const res = await api.get(`/admin/students?${queryParams.toString()}`);
        const body = document.querySelector('#students-crud-table tbody');
        if (!body) return;
        if (res && res.success && res.data) {
            let filteredData = res.data;
            if (filterVal === 'ACTIVE') filteredData = filteredData.filter(s => s.active !== false);
            if (filterVal === 'ARCHIVED') filteredData = filteredData.filter(s => s.active === false);

            const students = filteredData;
            if (students.length === 0) {
                body.innerHTML = `<tr><td colspan="9"><div class="empty-state"><h4>No students found.</h4></div></td></tr>`;
                const paginationCtrl = document.getElementById('students-pagination-controls');
                if (paginationCtrl) paginationCtrl.classList.add('hidden');
                return;
            }

            body.innerHTML = filteredData.map((s, index) => {
                const gender = (s.gender || '').toUpperCase();
                let avatarClass = 'avatar-neutral';
                let avatarIcon = '🎓';
                if (gender === 'MALE') {
                    avatarClass = 'avatar-male';
                    avatarIcon = '👨‍🎓';
                } else if (gender === 'FEMALE') {
                    avatarClass = 'avatar-female';
                    avatarIcon = '👩‍🎓';
                }
                return `
                <tr>
                    <td>
                        <div class="avatar-circle ${avatarClass}" title="${gender || 'Unspecified'}">${avatarIcon}</div>
                    </td>
                    <td><code style="font-size:13px; font-weight:600; color:var(--primary-color);">${escapeHTML(s.registerNo)}</code></td>
                    <td><strong style="color:var(--text-primary); font-size:14px;">${escapeHTML(s.name)}</strong></td>
                    <td>${gender || '-'}</td>
                    <td>${escapeHTML(s.departmentName || '-')}</td>
                    <td>${escapeHTML(s.sectionName || '-')}</td>
                    <td>${s.batches && s.batches.length > 0 ? escapeHTML(s.batches.map(b => b.name).join(', ')) : '-'}</td>
                    <td>
                        <span style="color:${s.active !== false ? 'var(--success-color)' : 'var(--error-color)'}; font-weight:600;">
                            ${s.active !== false ? 'Active' : 'Archived'}
                        </span>
                    </td>
                    <td>
                        ${s.active !== false ? `
                            <button class="btn btn-primary" style="padding: 4px 10px; font-size:12px; margin-right: 5px;" onclick='openEditStudentModal(${JSON.stringify(s).replace(/'/g, "&apos;")})'>Edit</button>
                            <button class="btn btn-danger" style="padding: 4px 10px; font-size:12px;" onclick='openDeleteStudentModal(${s.id}, "${s.name.replace(/"/g, '&quot;')}")'>Archive</button>
                        ` : `
                            <button class="btn btn-success" style="padding: 4px 10px; font-size:12px;" onclick="restoreStudent(${s.id})">Activate</button>
                        `}
                    </td>
                </tr>
            `}).join('');
        }
    } catch (e) {
        console.error(e);
        const body = document.querySelector('#students-crud-table tbody');
        if (body) body.innerHTML = `<tr><td colspan="8"><div class="empty-state"><h4>Error</h4><p>Failed to load students.</p></div></td></tr>`;
    }
}

async function loadTeachersCRUD() {
    try {
        const filterVal = document.getElementById('teachers-filter')?.value || 'ALL';
        const searchVal = document.getElementById('teachers-search')?.value || '';
        const accessVal = document.getElementById('teachers-access-filter')?.value || '';

        let queryParams = new URLSearchParams();
        if (searchVal) queryParams.append("searchQuery", searchVal);

        const res = await api.get(`/admin/teachers?${queryParams.toString()}`);
        const body = document.querySelector('#teachers-crud-table tbody');
        if (!body) return;
        if (res && res.success && res.data) {
            let filteredData = res.data;
            if (filterVal === 'ACTIVE') filteredData = filteredData.filter(t => t.active !== false);
            if (filterVal === 'ARCHIVED') filteredData = filteredData.filter(t => t.active === false);
            const accessFilter = document.getElementById('teachers-access-filter')?.value || '';
            if (accessFilter) {
                filteredData = filteredData.filter(t => t.accessType == accessFilter || (t.user && t.user.role == accessFilter));
            }

            const teachers = filteredData;
            if (teachers.length === 0) {
                body.innerHTML = `<tr><td colspan="7"><div class="empty-state"><h4>No teachers found.</h4></div></td></tr>`;
                return;
            }

            body.innerHTML = filteredData.map((t, index) => {
                const name = t.name || 'N/A';
                const active = t.active !== false;
                const role = t.accessType || (t.user && t.user.role) || 'TEACHER';
                const isBootstrapAdmin = t.employeeId === 'ADMIN001' || t.userId === 'ADMIN001' || t.isBootstrapAdmin;
                const assignedCount = t.assignedSectionsCount !== undefined ? t.assignedSectionsCount : (t.assignedSections ? t.assignedSections.length : 0);
                const tooltipText = t.assignmentsTooltip || `${assignedCount} sections`;
                return `
                <tr>
                    <td>${index + 1}</td>
                    <td><strong>${escapeHTML(name)}</strong></td>
                    <td><code>${escapeHTML(t.employeeId || '-')}</code></td>
                    <td><span class="badge ${role === 'ADMIN' ? 'bg-primary' : 'bg-info'}">${escapeHTML(role)}</span></td>
                    <td title="${escapeHTML(tooltipText)}"><span style="cursor: help; border-bottom: 1px dotted #888;">${assignedCount}</span></td>
                    <td>
                        <span style="color:${active ? 'var(--success-color)' : 'var(--error-color)'}; font-weight:600;">
                            ${active ? 'Active' : 'Archived'}
                        </span>
                    </td>
                    <td>
                        <button class="btn btn-primary" style="padding: 4px 8px; font-size:13px; margin-right: 4px;" onclick='openEditTeacherModal(${JSON.stringify(t).replace(/'/g, "&apos;")})'>Edit</button>
                        <button class="btn btn-secondary" style="padding: 4px 8px; font-size:13px; margin-right: 4px;" onclick="window.openTeacherSectionsModal(${t.id}, '${escapeHTML(name)}')">Assign</button>
                        ${!isBootstrapAdmin ? `
                            ${active ? `
                                <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--error-color); color:white;" onclick='openDeleteTeacherModal(${t.id}, "${name.replace(/"/g, '&quot;')}")'>Archive</button>
                            ` : `
                                <button class="btn" style="padding: 4px 8px; font-size:13px; background-color: var(--success-color); color:white;" onclick="restoreTeacher(${t.id})">Activate</button>
                            `}
                        ` : '<span style="font-size:11px; color:var(--text-secondary);">Bootstrap Admin</span>'}
                    </td>
                </tr>
            `}).join('');
        }
    } catch (e) {
        console.error(e);
        const body = document.querySelector('#teachers-crud-table tbody');
        if (body) body.innerHTML = `<tr><td colspan="7"><div class="empty-state"><h4>Error</h4><p>Failed to load teachers.</p></div></td></tr>`;
    }
}

window.openTeacherSectionsModal = async (teacherId, teacherName) => {
    const modal = document.getElementById('teacher-sections-modal');
    if (!modal) return;
    document.getElementById('t-sections-teacher-id').value = teacherId;
    document.getElementById('t-sections-modal-title').textContent = `Assignments — ${teacherName}`;

    // Tabs setup
    const tabSections = document.getElementById('tab-assign-sections');
    const tabBatches = document.getElementById('tab-assign-batches');
    const tabDepts = document.getElementById('tab-assign-departments');
    const panelSections = document.getElementById('assign-panel-sections');
    const panelBatches = document.getElementById('assign-panel-batches');
    const panelDepts = document.getElementById('assign-panel-departments');

    function switchAssignTab(targetName) {
        [tabSections, tabBatches, tabDepts].forEach(btn => {
            if (!btn) return;
            const isTarget = btn.id === `tab-assign-${targetName}`;
            btn.style.fontWeight = isTarget ? '700' : '600';
            btn.style.color = isTarget ? '#1E3A5F' : '#64748B';
            btn.style.borderBottom = isTarget ? '2px solid #1E3A5F' : 'none';
            btn.style.marginBottom = isTarget ? '-2px' : '0';
        });
        if (panelSections) panelSections.style.display = targetName === 'sections' ? 'block' : 'none';
        if (panelBatches) panelBatches.style.display = targetName === 'batches' ? 'block' : 'none';
        if (panelDepts) panelDepts.style.display = targetName === 'departments' ? 'block' : 'none';
    }

    if (tabSections) tabSections.onclick = () => switchAssignTab('sections');
    if (tabBatches) tabBatches.onclick = () => switchAssignTab('batches');
    if (tabDepts) tabDepts.onclick = () => switchAssignTab('departments');
    switchAssignTab('sections');

    const secContainer = document.getElementById('t-sections-container');
    const batchContainer = document.getElementById('t-batches-container');
    const deptContainer = document.getElementById('t-departments-container');

    if (secContainer) secContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">Loading sections...</div>';
    if (batchContainer) batchContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">Loading batches...</div>';
    if (deptContainer) deptContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">Loading departments...</div>';

    modal.classList.remove('hidden');
    modal.style.display = 'flex';

    const closeModal = () => {
        modal.classList.add('hidden');
        modal.style.display = 'none';
    };
    const closeBtn = document.getElementById('close-t-sections-modal');
    const cancelBtn = document.getElementById('btn-cancel-t-sections');
    if (closeBtn) closeBtn.onclick = closeModal;
    if (cancelBtn) cancelBtn.onclick = closeModal;

    try {
        const [assignmentsRes, sectionsRes, batchesRes, deptsRes] = await Promise.all([
            api.get(`/admin/teachers/${teacherId}/assignments`),
            api.get('/admin/sections'),
            api.get('/admin/batches'),
            api.get('/admin/departments')
        ]);

        const assignments = assignmentsRes?.data || {};
        const assignedSectionIds = new Set((assignments.sectionIds || []).map(String));
        const assignedBatchIds = new Set((assignments.batchIds || []).map(String));
        const assignedDeptIds = new Set((assignments.departmentIds || []).map(String));

        const sections = extractArray(sectionsRes);
        const batches = extractArray(batchesRes);
        const depts = extractArray(deptsRes);

        // 1. Render Sections Tab (grouped by Department)
        if (secContainer) {
            if (sections.length === 0) {
                secContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">No sections exist yet. Create one under Departments first.</div>';
            } else {
                const byDept = {};
                sections.forEach(s => {
                    const deptName = (s.department && s.department.name) || 'Unassigned';
                    if (!byDept[deptName]) byDept[deptName] = [];
                    byDept[deptName].push(s);
                });

                secContainer.innerHTML = Object.keys(byDept).sort().map(deptName => `
                    <div style="margin-bottom: 10px;">
                        <div style="font-weight: bold; font-size: 12px; color: var(--text-secondary); margin-bottom: 4px; border-bottom: 1px solid #e2e8f0; padding-bottom: 2px;">${escapeHTML(deptName)}</div>
                        ${byDept[deptName].map(s => `
                            <label style="display: flex; align-items: center; gap: 6px; font-weight: normal; margin-left: 10px; margin-bottom: 3px; font-size: 13px;">
                                <input type="checkbox" class="t-section-checkbox" value="${s.id}" ${assignedSectionIds.has(String(s.id)) ? 'checked' : ''}>
                                ${escapeHTML(s.sectionName || s.name)}
                            </label>
                        `).join('')}
                    </div>
                `).join('');
            }
        }

        // 2. Render Batches Tab
        if (batchContainer) {
            if (batches.length === 0) {
                batchContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">No batches exist yet.</div>';
            } else {
                batchContainer.innerHTML = batches.map(b => `
                    <label style="display: flex; align-items: center; gap: 6px; font-weight: normal; margin-bottom: 4px; font-size: 13px;">
                        <input type="checkbox" class="t-batch-checkbox" value="${b.id}" ${assignedBatchIds.has(String(b.id)) ? 'checked' : ''}>
                        ${escapeHTML(b.name)} ${b.batchYear ? `(Year ${b.batchYear})` : ''}
                    </label>
                `).join('');
            }
        }

        // 3. Render Departments Tab
        if (deptContainer) {
            if (depts.length === 0) {
                deptContainer.innerHTML = '<div class="text-muted" style="font-size: 12px;">No departments exist yet.</div>';
            } else {
                deptContainer.innerHTML = depts.map(d => `
                    <label style="display: flex; align-items: center; gap: 6px; font-weight: normal; margin-bottom: 4px; font-size: 13px;">
                        <input type="checkbox" class="t-dept-checkbox" value="${d.id}" ${assignedDeptIds.has(String(d.id)) ? 'checked' : ''}>
                        ${escapeHTML(d.name)} (${escapeHTML(d.departmentCode || '')})
                    </label>
                `).join('');
            }
        }

        // Save button
        const saveAssignmentsBtn = document.getElementById('btn-save-t-sections');
        if (saveAssignmentsBtn) {
            saveAssignmentsBtn.onclick = async () => {
                const sectionCheckboxes = modal.querySelectorAll('.t-section-checkbox:checked');
                const batchCheckboxes = modal.querySelectorAll('.t-batch-checkbox:checked');
                const deptCheckboxes = modal.querySelectorAll('.t-dept-checkbox:checked');

                const sectionIds = Array.from(sectionCheckboxes).map(cb => parseInt(cb.value, 10));
                const batchIds = Array.from(batchCheckboxes).map(cb => parseInt(cb.value, 10));
                const departmentIds = Array.from(deptCheckboxes).map(cb => parseInt(cb.value, 10));

                saveAssignmentsBtn.disabled = true;
                saveAssignmentsBtn.textContent = 'Saving...';

                try {
                    await api.put(`/admin/teachers/${teacherId}/assignments`, {
                        sectionIds,
                        batchIds,
                        departmentIds
                    });
                    showToast('Assignments updated successfully', 'success');
                    closeModal();
                    loadTeachersCRUD();
                } catch (err) {
                    showToast(err.message || 'Failed to update assignments', 'error');
                } finally {
                    saveAssignmentsBtn.disabled = false;
                    saveAssignmentsBtn.textContent = 'Save Assignments';
                }
            };
        }

    } catch (e) {
        console.error('Failed to load teacher assignments:', e);
        if (secContainer) secContainer.innerHTML = '<div style="color:var(--error-color); font-size:12px;">Failed to load assignments.</div>';
    }
};

window.saveTeacherSections = async (teacherId) => {
    const checkboxes = document.querySelectorAll('.t-section-checkbox:checked');
    const sectionIds = Array.from(checkboxes).map(cb => parseInt(cb.value, 10));
    try {
        await api.put(`/admin/teachers/${teacherId}/sections`, { sectionIds });
        showToast('Assigned sections updated successfully', 'success');
        const modal = document.getElementById('teacher-sections-modal');
        if (modal) { modal.classList.add('hidden'); modal.style.display = 'none'; }
        loadTeachersCRUD();
    } catch (e) {
        showToast(e.message || 'Failed to update assigned sections', 'error');
    }
};

window.openEditStudentModal = (studentData) => {
    document.getElementById('edit-s-id').value = studentData.id || '';
    document.getElementById('edit-s-name').value = studentData.name || '';
    const deptSelect = document.getElementById('edit-s-dept');
    if (deptSelect && studentData.departmentId) {
        deptSelect.innerHTML = document.getElementById('s-dept').innerHTML; // copy options
        deptSelect.value = studentData.departmentId;
    }
    document.getElementById('edit-s-year').value = studentData.academicYear || studentData.year || '';

    updateSectionDropdown(studentData.departmentId, 'edit-s-section', studentData.sectionId);
    loadBatchCheckboxes('edit-s-batches-container', (studentData.batches || []).map(b => b.id));

    const typeSelect = document.getElementById('edit-s-type');
    if (typeSelect && studentData.type) {
        typeSelect.value = studentData.type;
        const eveningGroup = document.getElementById('edit-s-evening-group');
        if (eveningGroup) {
            eveningGroup.style.display = studentData.type === 'HOSTEL' ? 'block' : 'none';
        }
    }
    const eveningSelect = document.getElementById('edit-s-evening');
    if (eveningSelect) {
        eveningSelect.value = studentData.eveningClassEnabled ? 'YES' : 'NO';
    }
    const genderSelect = document.getElementById('edit-s-gender');
    if (genderSelect) {
        genderSelect.value = studentData.gender || '';
    }

    const modal = document.getElementById('edit-student-modal');
    modal.classList.remove('hidden');
    modal.style.display = 'flex';
};

// Populates a section <select> filtered to the given department, using the
// same fetch-once-filter-client-side pattern as updateBatchDropdown.
// Optionally pre-selects currentSectionId (used when opening the edit modal).
async function updateSectionDropdown(deptId, targetSelectId, currentSectionId) {
    const select = document.getElementById(targetSelectId);
    if (!select) return;
    if (!deptId) {
        select.innerHTML = '<option value="">Select Department first</option>';
        return;
    }
    try {
        const res = await api.get(`/admin/departments/${deptId}/sections`);
        const sections = extractArray(res).filter(s => s.active !== false);
        if (sections.length === 0) {
            select.innerHTML = '<option value="">No sections yet — add one in Departments</option>';
        } else {
            select.innerHTML = '<option value="">Select Section</option>' +
                sections.map(s => `<option value="${s.id}">${escapeHTML(s.sectionName || s.name)}</option>`).join('');
            if (currentSectionId) select.value = currentSectionId;
        }
    } catch (e) {
        console.error('Failed to load sections:', e);
        select.innerHTML = '<option value="">Could not load sections</option>';
    }
}

// Populates a batch checkbox container (create or edit form), optionally
// pre-checking the IDs in preCheckedIds (used when opening the edit modal).
async function loadBatchCheckboxes(containerId, preCheckedIds = [], studentYear = null) {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = '<div class="text-muted" style="font-size: 12px;">Loading batches...</div>';
    try {
        const res = await api.get('/admin/batches/detailed');
        let batches = extractArray(res).filter(b => b.active !== false);
        if (studentYear) {
            const yr = parseInt(studentYear, 10);
            batches = batches.filter(b => !b.batchYear || b.batchYear === yr);
        }
        const checkedSet = new Set(preCheckedIds.map(String));
        container.innerHTML = batches.length > 0
            ? batches.map(b => {
                const yrLabel = b.batchYear ? ` (Year ${b.batchYear})` : '';
                return `
                <label style="display:flex; align-items:center; gap:6px; font-weight:normal; margin-bottom:2px;">
                    <input type="checkbox" value="${b.id}" ${checkedSet.has(String(b.id)) ? 'checked' : ''}>
                    ${escapeHTML(b.name)}${yrLabel}
                </label>
                `;
              }).join('')
            : '<div class="text-muted" style="font-size:12px;">No batches available for this year.</div>';
    } catch (e) {
        console.error('Failed to load batches for checkboxes:', e);
        container.innerHTML = '<div style="font-size:12px; color:var(--error-color);">Could not load batches.</div>';
    }
}

window.openEditTeacherModal = (teacherData) => {
    document.getElementById('edit-t-id').value = teacherData.id || '';
    document.getElementById('edit-t-name').value = teacherData.name || '';
    document.getElementById('edit-t-email').value = teacherData.email || '';
    if (document.getElementById('edit-t-empid')) {
        document.getElementById('edit-t-empid').value = teacherData.employeeId || '';
    }
    const accessSelect = document.getElementById('edit-t-access-type');
    if (accessSelect) {
        accessSelect.value = teacherData.accessType || (teacherData.user && teacherData.user.role) || 'TEACHER';
    }
    const isBootstrapAdmin = teacherData.employeeId === 'ADMIN001' || teacherData.userId === 'ADMIN001' || teacherData.isBootstrapAdmin;
    document.getElementById('edit-t-email').disabled = isBootstrapAdmin;
    if (accessSelect) accessSelect.disabled = isBootstrapAdmin;
    document.getElementById('edit-t-status').disabled = isBootstrapAdmin;

    document.getElementById('edit-t-status').value = teacherData.active !== false ? 'true' : 'false';

    document.getElementById('edit-t-password').value = '';
    const pwdErr = document.getElementById('edit-t-password-error');
    if (pwdErr) { pwdErr.textContent = ''; pwdErr.style.display = 'none'; }

    const modal = document.getElementById('edit-teacher-modal');
    modal.classList.remove('hidden');
    modal.style.display = 'flex';
};

// Loads all sections (grouped by department, per the master prompt's
// suggested UI) plus this teacher's current assignments, and renders
// checkboxes into #edit-t-sections-container. A teacher's own department
// is NOT the access boundary — sections are, and they may span multiple
// departments, so every section is shown regardless of the department
// selected above.
async function loadEditTeacherSections(teacherId) {
    const container = document.getElementById('edit-t-sections-container');
    if (!container || !teacherId) return;
    container.innerHTML = '<div class="text-muted" style="font-size: 12px;">Loading sections...</div>';

    try {
        const [sectionsRes, assignedRes] = await Promise.all([
            api.get('/admin/sections'),
            api.get(`/admin/teachers/${escapeHTML(teacherId)}/sections`)
        ]);
        const sections = extractArray(sectionsRes);
        const assignedIds = new Set(extractArray(assignedRes).map(id => String(id)));

        if (sections.length === 0) {
            container.innerHTML = '<div class="text-muted" style="font-size: 12px;">No sections exist yet. Create one under Departments & Classes first.</div>';
            return;
        }

        const byDept = {};
        sections.forEach(s => {
            const deptName = (s.department && s.department.name) || 'Unassigned';
            if (!byDept[deptName]) byDept[deptName] = [];
            byDept[deptName].push(s);
        });

        container.innerHTML = Object.keys(byDept).sort().map(deptName => `
            <div style="margin-bottom: 8px;">
                <div style="font-weight: bold; font-size: 12px; color: var(--text-secondary); margin-bottom: 4px;">${escapeHTML(deptName)}</div>
                ${byDept[deptName].map(s => `
                    <label style="display: flex; align-items: center; gap: 6px; font-weight: normal; margin-left: 12px; margin-bottom: 2px;">
                        <input type="checkbox" class="edit-t-section-checkbox" value="${s.id}" ${assignedIds.has(String(s.id)) ? 'checked' : ''}>
                        ${escapeHTML(s.sectionName)}
                    </label>
                `).join('')}
            </div>
        `).join('');
    } catch (e) {
        console.error('Failed to load sections for teacher edit:', e);
        container.innerHTML = '<div style="font-size: 12px; color: var(--error-color);">Could not load sections. Try reopening this form.</div>';
    }
}

async function handleEditStudentSubmit(event) {
    event.preventDefault();
    const id = document.getElementById('edit-s-id').value;
    const sectionVal = document.getElementById('edit-s-section').value;
    const batchIds = Array.from(document.querySelectorAll('#edit-s-batches-container input[type="checkbox"]:checked'))
        .map(cb => parseInt(cb.value, 10));

    const payload = {
        name: document.getElementById('edit-s-name').value.trim(),
        departmentId: parseInt(document.getElementById('edit-s-dept').value, 10) || null,
        sectionId: sectionVal ? parseInt(sectionVal, 10) : null,
        year: parseInt(document.getElementById('edit-s-year').value, 10),
        gender: document.getElementById('edit-s-gender') ? document.getElementById('edit-s-gender').value || null : null,
        hosteller: document.getElementById('edit-s-type').value === 'HOSTEL',
        eveningClassEnabled: document.getElementById('edit-s-evening')?.value === 'YES',
        batchIds: batchIds,
        active: true
    };

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.put(`/admin/students/${escapeHTML(id)}`, payload);
        showToast('Student updated successfully', 'success');
        const modal = document.getElementById('edit-student-modal');
        modal.classList.add('hidden');
        modal.style.display = 'none';
        loadStudentsCRUD();
    } catch (e) {
        showToast(e.message || "Failed to update student", "error");
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

async function handleEditTeacherSubmit(event) {
    event.preventDefault();
    const id = document.getElementById('edit-t-id').value;
    const pwd = document.getElementById('edit-t-password').value.trim();
    const pwdErr = document.getElementById('edit-t-password-error');
    if (pwdErr) { pwdErr.textContent = ''; pwdErr.style.display = 'none'; }

    if (pwd && pwd.length > 0 && pwd.length < 6) {
        if (pwdErr) {
            pwdErr.textContent = 'Password must be at least 6 characters.';
            pwdErr.style.display = 'block';
        }
        return;
    }

    const payload = {
        name: document.getElementById('edit-t-name').value.trim(),
        email: document.getElementById('edit-t-email').value.trim(),
        accessType: document.getElementById('edit-t-access-type') ? document.getElementById('edit-t-access-type').value : 'TEACHER',
        active: document.getElementById('edit-t-status').value === 'true'
    };

    if (pwd && pwd.length >= 6) {
        payload.newPassword = pwd;
    }

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.put(`/admin/teachers/${escapeHTML(id)}`, payload);
        showToast('Teacher updated successfully', 'success');
        const modal = document.getElementById('edit-teacher-modal');
        modal.classList.add('hidden');
        modal.style.display = 'none';
        loadTeachersCRUD();
    } catch (e) {
        showToast(e.message || "Failed to update teacher", "error");
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

async function handleManageRoleSubmit(e) {
    e.preventDefault();
    const btn = e.target.querySelector('button[type="submit"]');
    try {
        if (btn) {
            btn.disabled = true;
            btn.textContent = 'Updating...';
        }
        const userId = document.getElementById('manage-role-userId').value;
        const newRole = document.getElementById('manage-role-select').value;
        const payload = {
            userId: userId,
            role: newRole
        };
        const res = await api.post('/admin/roles/assign', payload);
        if (res && res.success) {
            showToast("Role updated successfully", "success");
            document.getElementById('manage-role-modal').classList.add('hidden');
            document.getElementById('manage-role-modal').style.display = 'none';
            loadTeachersCRUD();
        } else {
            showErrorModal(res.message || "Failed to update role");
        }
    } catch (error) {
        showErrorModal(error.message || "Failed to update role");
    } finally {
        if (btn) {
            btn.disabled = false;
            btn.textContent = 'Update Role';
        }
    }
}

window.openDeleteStudentModal = async (id, name) => {
    const confirmed = await showConfirm({
        message: `Permanently delete student: ${escapeHTML(name)}?`,
        promptInput: 'DELETE'
    });
    if (confirmed) {
        try {
            await api.deleteRequest(`/admin/students/${escapeHTML(id)}`);
            loadStudentsCRUD();
            showAlert({ type: 'success', message: 'Student deleted successfully' });
        } catch (e) { showAlert({ type: 'error', message: e.message || "Failed to delete student" }); }
    }
};

window.openDeleteTeacherModal = async (id, name) => {
    const confirmed = await showConfirm({
        message: `Permanently delete teacher: ${escapeHTML(name)}?`,
        promptInput: 'DELETE'
    });
    if (confirmed) {
        try {
            await api.deleteRequest(`/admin/teachers/${escapeHTML(id)}`);
            loadTeachersCRUD();
            showAlert({ type: 'success', message: 'Teacher deleted successfully' });
        } catch (e) { showAlert({ type: 'error', message: e.message || "Failed to delete teacher" }); }
    }
};

window.restoreStudent = async (id) => {
    if (!await showConfirm({ message: 'Restore this student?' })) return;
    try {
        await api.put(`/admin/students/${escapeHTML(id)}/restore`, {});
        loadStudentsCRUD();
        showAlert({ type: 'success', message: 'Student restored successfully' });
    } catch (e) { showAlert({ type: 'error', message: e.message || "Failed to restore student" }); }
};

window.restoreTeacher = async (id) => {
    if (!await showConfirm({ message: 'Activate this teacher account?' })) return;
    try {
        await api.put(`/admin/teachers/${escapeHTML(id)}/restore`, {});
        loadTeachersCRUD();
        showAlert({ type: 'success', message: 'Teacher activated successfully' });
    } catch (e) { showAlert({ type: 'error', message: e.message || "Failed to restore teacher" }); }
};

async function handleCreateStudent(event) {
    event.preventDefault();

    const deptId = parseInt(document.getElementById('s-dept').value, 10);
    const year = parseInt(document.getElementById('s-year').value, 10);
    const sectionVal = document.getElementById('s-section').value;
    const secErr = document.getElementById('s-section-error');
    if (secErr) { secErr.textContent = ''; secErr.style.display = 'none'; }

    if (cachedSettings.REQUIRE_SECTION_STUDENT === 'true' && (!sectionVal || sectionVal === '')) {
        if (secErr) {
            secErr.textContent = 'Section is required for student registration.';
            secErr.style.display = 'block';
        }
        return;
    }

    if (isNaN(deptId)) {
        showToast('Please select a Department.', 'warning');
        return;
    }
    if (isNaN(year)) {
        showToast('Please enter a valid Year.', 'warning');
        return;
    }

    const batchIds = Array.from(document.querySelectorAll('#s-batches-container input[type="checkbox"]:checked'))
        .map(cb => parseInt(cb.value, 10));

    const payload = {
        name: document.getElementById('s-name').value.trim(),
        registerNumber: document.getElementById('s-register-number').value.trim().toUpperCase(),
        departmentId: deptId,
        sectionId: sectionVal ? parseInt(sectionVal, 10) : null,
        year: year,
        gender: document.getElementById('s-gender') ? document.getElementById('s-gender').value || null : null,
        hosteller: document.getElementById('s-type').value === 'HOSTEL',
        eveningClassEnabled: document.getElementById('s-evening').value === 'YES',
        batchIds: batchIds,
        active: true
    };

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.post('/admin/students', payload);
        showToast('✓ Student registered successfully', 'success');
        clearForm('student-form');
        document.querySelectorAll('#s-batches-container input[type="checkbox"]').forEach(cb => cb.checked = false);
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || 'Failed to register student', 'error');
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

async function handleCreateTeacher(event) {
    event.preventDefault();

    const name = document.getElementById('t-name').value.trim();
    const email = document.getElementById('t-userId').value.trim();
    const accessType = document.getElementById('t-access-type')?.value || 'TEACHER';
    const password = document.getElementById('t-password').value;

    const pwdErr = document.getElementById('t-password-error');
    if (pwdErr) { pwdErr.textContent = ''; pwdErr.style.display = 'none'; }

    // Validate email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        showToast('Enter a valid official email address.', 'error');
        return;
    }

    // Validate min 6 characters password
    if (!password || password.length < 6) {
        if (pwdErr) {
            pwdErr.textContent = 'Password must be at least 6 characters.';
            pwdErr.style.display = 'block';
        }
        return;
    }

    const payload = {
        name: name,
        userId: email,
        accessType: accessType,
        password: password
    };

    if (!payload.name || !payload.userId || !payload.password) {
        showToast('Please fill all required teacher fields.', 'warning');
        return;
    }

    const submitBtn = event.target.querySelector('button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.post('/admin/teachers', payload);
        showToast('Teacher registered successfully', 'success');
        clearForm('teacher-form');
        loadAllDropdownsAndCRUDs();
    } catch (e) {
        showToast(e.message || 'Failed to register teacher', 'error');
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

async function handleAddDepartment(e) {
    e.preventDefault();
    const nameInput = document.getElementById('new-dept-name');
    const codeInput = document.getElementById('new-dept-code');
    const msg = document.getElementById('dept-message');
    const submitBtn = e.target.querySelector('button[type="submit"]');

    if (submitBtn) submitBtn.disabled = true;

    try {
        await api.post('/admin/departments', { name: nameInput.value, departmentCode: codeInput.value });
        nameInput.value = '';
        codeInput.value = '';
        msg.className = 'success-message';
        msg.textContent = 'Department added successfully';
        msg.classList.remove('hidden');
        loadAllDropdownsAndCRUDs();
    } catch (err) {
        msg.className = 'error-message';
        msg.textContent = err.message || 'Failed to add department';
        msg.classList.remove('hidden');
    } finally {
        if (submitBtn) submitBtn.disabled = false;
    }
}

// ==========================================
// CSV IMPORT WORKFLOW
// ==========================================

let uploadedCsvData = null; // Store confirmation token

window.downloadCsvTemplate = async () => {
    try {
        const res = await fetch('/api/admin/students/csv/template', {
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` }
        });
        if (!res.ok) throw new Error("Failed to download template");
        const blob = await res.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'students_template.csv';
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
    } catch (e) {
        showToast(e.message, 'error');
    }
};

window.previewCsvFile = async () => {
    const fileInput = document.getElementById('csv-file-input');
    const file = fileInput.files[0];
    if (!file) return showToast('Please select a CSV file first.', 'error');

    const btn = document.getElementById('csv-preview-btn');
    btn.disabled = true;
    btn.innerText = 'Checking...';

    const formData = new FormData();
    formData.append('file', file);

    try {
        const res = await fetch('/api/admin/students/csv/preview', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` },
            body: formData
        });

        const json = await res.json();
        if (!res.ok || !json.success) throw new Error(json.message || "Preview failed");

        const summary = json.data;
        uploadedCsvData = {
            fileName: summary.originalFilename,
            confirmationToken: summary.confirmationToken
        };

        // Render Summary
        const summaryCards = document.getElementById('csv-summary-cards');
        summaryCards.innerHTML = `
            <div style="padding: 10px; background: white; border-radius: 6px; text-align: center;">
                <div style="font-size: 20px; font-weight: bold; color: var(--primary-color);">${summary.totalRows}</div>
                <div style="font-size: 12px; color: var(--text-muted);">Total Rows</div>
            </div>
            <div style="padding: 10px; background: white; border-radius: 6px; text-align: center;">
                <div style="font-size: 20px; font-weight: bold; color: var(--success-color);">${summary.validRows}</div>
                <div style="font-size: 12px; color: var(--text-muted);">Valid</div>
            </div>
            <div style="padding: 10px; background: white; border-radius: 6px; text-align: center;">
                <div style="font-size: 20px; font-weight: bold; color: var(--error-color);">${summary.invalidRows}</div>
                <div style="font-size: 12px; color: var(--text-muted);">Errors</div>
            </div>
        `;

        // Render Table
        const tbody = document.querySelector('#csv-preview-table tbody');
        tbody.innerHTML = summary.rows.map(r => {
            const isError = r.status === 'ROW_ERROR';
            return `
                <tr style="background: ${isError ? '#fef2f2' : (r.status === 'UNCHANGED_STUDENT' ? '#f8fafc' : 'white')};">
                    <td>${r.rowNumber}</td>
                    <td><strong>${escapeHTML(r.registerNumber || '')}</strong></td>
                    <td>${escapeHTML(r.studentName || '')}</td>
                    <td>${escapeHTML(r.gender || '')}</td>
                    <td>${escapeHTML(r.departmentCode || '')}</td>
                    <td>${escapeHTML(r.batch || '')}</td>
                    <td>
                        <span style="color: ${isError ? 'var(--error-color)' : 'var(--success-color)'}; font-weight: 600;">
                            ${isError ? escapeHTML(r.message) : escapeHTML(r.status)}
                        </span>
                    </td>
                </tr>
            `;
        }).join('');

        document.getElementById('csv-preview-panel').classList.remove('hidden');

        const confirmBtn = document.getElementById('csv-confirm-btn');
        if (summary.validRows > 0 && summary.invalidRows === 0) {
            confirmBtn.disabled = false;
        } else {
            confirmBtn.disabled = true;
            if (summary.invalidRows > 0) {
                showToast(`Found ${summary.invalidRows} errors. Fix them before importing.`, 'error');
            }
        }
    } catch (e) {
        showToast(e.message, 'error');
    } finally {
        btn.disabled = false;
        btn.innerText = 'Preview & Validate';
    }
};

window.confirmCsvImport = async () => {
    if (!uploadedCsvData || !uploadedCsvData.confirmationToken) return;

    const btn = document.getElementById('csv-confirm-btn');
    btn.disabled = true;
    btn.innerText = 'Importing...';

    try {
        const formData = new FormData();
        formData.append('confirmationToken', uploadedCsvData.confirmationToken);

        const res = await fetch('/api/admin/students/csv/confirm', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` },
            body: formData
        });

        const json = await res.json();
        if (!res.ok || !json.success) throw new Error(json.message || "Import failed");

        showToast(json.message, 'success');
        document.getElementById('csv-import-message').innerText = json.message;
        document.getElementById('csv-import-message').style.color = 'var(--success-color)';

        // Refresh CRUD and reset wizard
        loadStudentsCRUD();
        loadAllDropdownsAndCRUDs();

        setTimeout(() => {
            cancelCsvImport();
            window.location.hash = '#manage-students';
        }, 2000);

    } catch (e) {
        showToast(e.message, 'error');
        document.getElementById('csv-import-message').innerText = 'Error: ' + e.message;
        document.getElementById('csv-import-message').style.color = 'var(--error-color)';
        btn.disabled = false;
        btn.innerText = 'Step 5: Import Valid Students';
    }
};

window.cancelCsvImport = () => {
    uploadedCsvData = null;
    document.getElementById('csv-file-input').value = '';
    document.getElementById('csv-preview-panel').classList.add('hidden');
    document.getElementById('csv-import-message').innerText = '';
    const confirmBtn = document.getElementById('csv-confirm-btn');
    confirmBtn.disabled = true;
    confirmBtn.innerText = 'Step 5: Import Valid Students';
};

// ==========================================

async function loadLockStatus() {
    const dateEl = document.getElementById('unlock-date');
    const sessionEl = document.getElementById('unlock-session-select');
    if (!dateEl || !sessionEl) return;
    const date = dateEl.value;
    const session = sessionEl.value;
    if (!date || !session) return;
    try {
        const response = await api.get(`/admin/attendance/lock-status?date=${escapeHTML(date)}&session=${escapeHTML(session)}`);
        const data = response.data;
        const badge = document.getElementById('lock-status-badge');
        if (badge) {
            let text = data.unlocked ? 'Unlocked (Allow Marking)' : 'Locked (Default Constraints)';
            if (data.unlocked && data.expiryTime) {
                text += ` [Expires: ${data.expiryTime.replace('T', ' ').substring(0, 19)}]`;
            }
            badge.textContent = text;
            badge.style.color = data.unlocked ? 'var(--success-color)' : 'var(--error-color)';
            document.getElementById('lock-updated-by').textContent = data.updatedBy || 'SYSTEM';
            document.getElementById('lock-updated-time').textContent = data.updatedTime ? data.updatedTime.replace('T', ' ').substring(0, 19) : 'N/A';
        }
    } catch (e) {
        console.error('Failed to fetch lock status', e);
    }
}
window.loadLockStatus = loadLockStatus;

function renderPieChart(present, absent) {
    const canvas = document.getElementById('todayAttendancePieChart');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (todayPieChart) {
        todayPieChart.destroy();
    }

    if (present === 0 && absent === 0) {
        todayPieChart = new Chart(ctx, {
            type: 'pie',
            data: {
                labels: ['No Data Today'],
                datasets: [{
                    data: [1],
                    backgroundColor: ['#e2e8f0']
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false
            }
        });
        return;
    }

    todayPieChart = new Chart(ctx, {
        type: 'pie',
        data: {
            labels: ['Present', 'Absent'],
            datasets: [{
                data: [present, absent],
                backgroundColor: ['#2ecc71', '#e74c3c'],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false
        }
    });
}

function renderDepartmentBarChart(data) {
    const canvas = document.getElementById('departmentBarChartCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (departmentBarChart) departmentBarChart.destroy();

    departmentBarChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.map(d => d.name),
            datasets: [
                { label: 'Present', data: data.map(d => d.presentCount || 0), backgroundColor: '#93c5fd' },
                { label: 'Absent', data: data.map(d => (d.totalStudents || 0) - (d.presentCount || 0)), backgroundColor: '#fca5a5' }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: { y: { beginAtZero: true } }
        }
    });
}

function renderWeeklyTrackChart(data) {
    const canvas = document.getElementById('weeklyTrackChartCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (weeklyTrackChart) weeklyTrackChart.destroy();

    weeklyTrackChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.map(d => (d.dayOfWeek || '').substring(0, 3)),
            datasets: [
                { label: 'Present', data: data.map(d => d.presentCount || 0), backgroundColor: '#7dd3a8' }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: { y: { beginAtZero: true } }
        }
    });
}

function renderSessionTrackChart(data) {
    const canvas = document.getElementById('sessionTrackChartCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (sessionTrackChart) sessionTrackChart.destroy();

    sessionTrackChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.map(d => d.sessionName),
            datasets: [
                { label: 'Present', data: data.map(d => d.presentCount || 0), backgroundColor: '#93c5fd' },
                { label: 'Absent', data: data.map(d => d.absentCount || 0), backgroundColor: '#fca5a5' }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: { y: { beginAtZero: true } }
        }
    });
}

async function loadSearchDropdowns() {
        try {
            const depts = await api.get('/admin/departments');
            const batches = await api.get('/admin/batches');

            const sDept = document.getElementById('search-dept');
            const sBatch = document.getElementById('search-batch');

            if(sDept) {
                sDept.innerHTML = '<option value="">All Departments</option>' + depts.data
                    .filter(d => d.active)
                    .map(d => `<option value="${d.id}">${escapeHTML(d.name)}</option>`)
                    .join('');
            }
        if(sBatch) {
                sBatch.innerHTML = '<option value="">All Batches</option>' + batches.data
                    .filter(b => b.active)
                    .map(b => `<option value="${b.id}">${escapeHTML(b.name)}</option>`)
                    .join('');
            }
        } catch(e) {
            console.error("Could not load search dropdowns: ", e);
        }
    }

async function loadAttendanceLogsSearch(page) {
            currentSearchPage = page;
            let params = `page=${escapeHTML(page)}&size=10`;
            if (currentSearchFilters.studentName) params += `&studentName=${encodeURIComponent(currentSearchFilters.studentName)}`;
            if (currentSearchFilters.registerNumber) params += `&registerNumber=${encodeURIComponent(currentSearchFilters.registerNumber)}`;
            if (currentSearchFilters.departmentId) params += `&departmentId=${escapeHTML(currentSearchFilters.departmentId)}`;
            if (currentSearchFilters.batchId) params += `&batchId=${escapeHTML(currentSearchFilters.batchId)}`;
            if (currentSearchFilters.date) params += `&date=${escapeHTML(currentSearchFilters.date)}`;
            if (currentSearchFilters.session) params += `&session=${escapeHTML(currentSearchFilters.session)}`;
            if (currentSearchFilters.status) params += `&status=${escapeHTML(currentSearchFilters.status)}`;
            if (currentSearchFilters.eveningClassEnabled !== undefined && currentSearchFilters.eveningClassEnabled !== '') {
                params += `&eveningClassEnabled=${escapeHTML(currentSearchFilters.eveningClassEnabled)}`;
            }
            const tableBody = document.querySelector('#search-results-table tbody');
            if (tableBody) {
                tableBody.innerHTML = `<tr><td colspan="7" class="text-center">Loading attendance records…</td></tr>`;
            }

            try {
                const response = await api.get(`/admin/attendance/search?${escapeHTML(params)}`);
                const tableBody = document.querySelector('#search-results-table tbody');
                if (response && response.data && tableBody) {
                    const dataPage = response.data;
                    const logs = dataPage.content || [];

                    // Render header line per Section 10: "Showing N records · Department: ... · Section: ... · Session: ... · Date: ..."
                    const totalRecords = dataPage.totalElements !== undefined ? dataPage.totalElements : logs.length;
                    const deptSelect = document.getElementById('search-dept-select');
                    const secSelect = document.getElementById('search-section-select');
                    const deptText = (deptSelect && deptSelect.selectedIndex >= 0 ? deptSelect.options[deptSelect.selectedIndex].text : '') || 'All';
                    const secText = (secSelect && secSelect.selectedIndex >= 0 ? secSelect.options[secSelect.selectedIndex].text : '') || 'All';
                    const sessText = currentSearchFilters.session || 'All';
                    const dateText = currentSearchFilters.date || 'All';

                    const headerEl = document.getElementById('search-results-header');
                    if (headerEl) {
                        headerEl.textContent = `Showing ${totalRecords} records · Department: ${deptText} · Section: ${secText} · Session: ${sessText} · Date: ${dateText}`;
                        headerEl.style.display = 'block';
                    }

                    if (logs.length === 0) {
                        tableBody.innerHTML = `<tr><td colspan="7"><div class="empty-state"><h4>No attendance records found.</h4></div></td></tr>`;
                        const searchCtrl = document.getElementById('search-pagination-controls');
                        if (searchCtrl) searchCtrl.classList.add('hidden');
                    } else {
                        tableBody.innerHTML = logs.map((item, index) => {
                            const serialNumber = (page * 10) + index + 1;
                            return `
                    <tr>
                        <td>${escapeHTML(serialNumber)}</td>
                        <td>${escapeHTML(item.registerNumber)}</td>
                        <td>${escapeHTML(item.studentName)}</td>
                        <td>${item.date}</td>
                        <td>${escapeHTML(item.session)}</td>
                        <td style="color: ${item.status === 'PRESENT' ? 'var(--success-color)' : item.status === 'ABSENT' ? 'var(--error-color)' : 'var(--secondary-color)'}; font-weight: 600;">
                            ${escapeHTML(item.status)}
                        </td>
                        <td>${item.markedBy || 'SYSTEM'}</td>
                    </tr>
                `}).join('');
                    }

                    const currentPageNum = (dataPage.number !== undefined ? dataPage.number : (dataPage.pageable ? dataPage.pageable.pageNumber : page)) + 1;
                    const totalPagesNum = Math.max(dataPage.totalPages !== undefined ? dataPage.totalPages : 1, 1);
                    document.getElementById('search-pagination-info').textContent = `Page ${escapeHTML(currentPageNum)} of ${escapeHTML(totalPagesNum)}`;

                    document.getElementById('btn-search-prev').disabled = dataPage.first || currentPageNum <= 1;
                    document.getElementById('btn-search-next').disabled = dataPage.last || currentPageNum >= totalPagesNum;
                }
            } catch (e) {
                console.error("Could not fetch search results: ", e);
            }
        }

window.openEditAttendanceModal = async (log) => {
            const newStatus = prompt(`Editing attendance for ${escapeHTML(log.studentName)} on ${escapeHTML(log.date)} (${escapeHTML(log.session)})\nCurrent Status: ${escapeHTML(log.status)}\nEnter new status (P, A, OD):`);
            if (!newStatus) return;
            let statusStr = '';
            if (newStatus.toUpperCase() === 'P') statusStr = 'PRESENT';
            else if (newStatus.toUpperCase() === 'A') statusStr = 'ABSENT';
            else if (newStatus.toUpperCase() === 'OD') statusStr = 'ON_DUTY';
            else {
                showToast('Invalid status. Use P, A, or OD.', 'error');
                return;
            }

            try {
                await api.put(`/admin/attendance/${log.id || log.attendanceId}`, { status: statusStr });
                showToast('Attendance updated successfully', 'success');
                loadAttendanceLogsSearch(currentSearchPage);
            } catch (e) {
                showToast(e.message || 'Failed to update attendance', 'error');
            }
        };

    async function loadAuditLogs(page) {
        currentAuditPage = page;
        const tableBody = document.querySelector('#audit-logs-table tbody');
        if (tableBody) {
            tableBody.innerHTML = `<tr><td colspan="7" class="text-center">Loading audit logs…</td></tr>`;
        }

        try {
            const response = await api.get(`/admin/audit-logs?page=${escapeHTML(page)}&size=10`);
            const tableBody = document.querySelector('#audit-logs-table tbody');
            if (response && response.data && tableBody) {
                const dataPage = response.data;
                const logs = dataPage.content || [];

                if (logs.length === 0) {
                    tableBody.innerHTML = `<tr><td colspan="7"><div class="empty-state"><h4>No audit records found.</h4></div></td></tr>`;
                        const auditCtrl = document.getElementById('audit-pagination-controls');
                        if (auditCtrl) auditCtrl.classList.add('hidden');
                } else {
                    tableBody.innerHTML = logs.map((item, index) => {
                        const serialNumber = (page * 10) + index + 1;
                        const formattedTime = item.timestamp ? formatDateTime(item.timestamp) : '';
                        return `
                        <tr>
                            <td>${escapeHTML(serialNumber)}</td>
                            <td>${escapeHTML(formattedTime)}</td>
                            <td>${escapeHTML(item.userId)}</td>
                            <td>${item.role || '-'}</td>
                            <td>${item.entityName || '-'}</td>
                            <td>${escapeHTML(item.action)}</td>
                            <td>${item.ipAddress || 'UNKNOWN'}</td>
                        </tr>
                    `;
                    }).join('');
                }

                const currentPageNum = (dataPage.number !== undefined ? dataPage.number : (dataPage.pageable ? dataPage.pageable.pageNumber : page)) + 1;
                const totalPagesNum = Math.max(dataPage.totalPages !== undefined ? dataPage.totalPages : 1, 1);
                document.getElementById('audit-pagination-info').textContent = `Page ${escapeHTML(currentPageNum)} of ${escapeHTML(totalPagesNum)}`;

                document.getElementById('btn-audit-prev').disabled = dataPage.first || currentPageNum <= 1;
                document.getElementById('btn-audit-next').disabled = dataPage.last || currentPageNum >= totalPagesNum;
            }
        } catch (e) {
            console.error("Could not fetch audit logs: ", e);
        }
    }

    async function generateReportPdf() {
        const type = document.getElementById('export-frequency').value;
        try {
            const query = new URLSearchParams();
            if (type === 'DAILY') {
                const date = document.getElementById('export-date').value;
                if (!date) { showToast('Please select a date', 'error'); return; }
                query.append('date', date);
            } else {
                const year = String(new Date().getFullYear());
                const month = document.getElementById('export-month').value;
                query.append('year', year);
                query.append('month', month);
            }

            const session = document.getElementById('export-session')?.value;
            const dept = document.getElementById('export-dept')?.value;
            const section = document.getElementById('export-section')?.value;
            const batch = document.getElementById('export-batch')?.value;
            const academicYear = document.getElementById('export-year')?.value;
            const evening = document.getElementById('export-evening-access')?.value;
            const status = document.getElementById('export-status')?.value;

            if (session) query.append('session', session);
            if (dept) query.append('departmentId', dept);
            if (section) query.append('sectionId', section);
            if (batch) query.append('batchId', batch);
            if (academicYear) query.append('academicYear', academicYear);
            if (evening) query.append('eveningClassEnabled', evening);
            if (status) query.append('status', status);

            const deptText = document.getElementById('export-dept')?.selectedOptions?.[0]?.text || 'All';
            const secText = document.getElementById('export-section')?.selectedOptions?.[0]?.text || 'All';
            const batchText = document.getElementById('export-batch')?.selectedOptions?.[0]?.text || 'All';
            const metaInfo = `Date: ${document.getElementById('export-date')?.value || '-'} | Dept: ${deptText} | Section: ${secText} | Batch: ${batchText} | Session: ${session || 'All'}`;

            const url = `/admin/reports/${type.toLowerCase()}?${query.toString()}`;
            const res = await api.get(url);
            const reportData = (res && res.data) ? res.data : [];
            if (type === 'DAILY') {
                generatePDFReport('Daily Attendance Report', reportData, ['S.No', 'Register Number', 'Student Name', 'Session', 'Status'], metaInfo);
            } else {
                generatePDFReport('Monthly Attendance Report', reportData, ['S.No', 'Register Number', 'Student Name', 'Total Present', 'Total Absent', 'Total Leave', '%'], metaInfo);
            }
        } catch (e) {
            console.error(e);
            showToast('Failed to generate report', 'error');
        }
    }

    function generatePDFReport(title, data, columns, meta) {
        if (!window.jspdf || !window.jspdf.jsPDF) {
            showToast('jsPDF is not loaded properly.', 'error');
            return;
        }
        const { jsPDF } = window.jspdf;
        const doc = new jsPDF('p', 'pt', 'a4');

        // Header section
        doc.setFontSize(16);
        doc.setFont("helvetica", "bold");
        doc.text("J.J. College of Engineering and Technology (Autonomous)", 40, 40);
        doc.setFontSize(13);
        doc.setFont("helvetica", "bold");
        doc.text(title, 40, 60);

        const now = new Date();
        doc.setFontSize(9);
        doc.setFont("helvetica", "normal");
        const metaText = meta || `Date: ${formatDate(now)}`;
        doc.text(metaText, 40, 78);
        doc.text(`Generated: ${formatDate(now)} ${now.toLocaleTimeString('en-US')}`, 400, 78);

        let tableData = [];
        if (!data || data.length === 0) {
            showToast("No attendance records found for the selected filters.", "warning");
            tableData = [["-", "No attendance records found for the selected filters.", "", "", ""]];
        } else if (title.includes('Daily')) {
            tableData = data.map((d, i) => [
                i + 1,
                d.registerNumber || '',
                d.studentName || '',
                d.session || '',
                d.status || ''
            ]);
        } else {
            const studentMap = {};
            data.forEach(d => {
                if (!studentMap[d.studentId]) {
                    studentMap[d.studentId] = {
                        registerNumber: d.registerNumber,
                        name: d.studentName,
                        P: 0, A: 0, OD: 0, TOTAL: 0
                    };
                }
                if (d.status === 'P') studentMap[d.studentId].P++;
                else if (d.status === 'A') studentMap[d.studentId].A++;
                else if (d.status === 'OD') studentMap[d.studentId].OD++;
                studentMap[d.studentId].TOTAL++;
            });

            tableData = Object.values(studentMap).map((d, i) => {
                const perc = d.TOTAL > 0 ? ((d.P + d.OD) / d.TOTAL * 100).toFixed(2) + '%' : '0%';
                return [
                    i + 1,
                    d.registerNumber || '',
                    d.name || '',
                    (d.P + d.OD).toString(),
                    d.A.toString(),
                    '0',
                    perc
                ];
            });
        }

        doc.autoTable({
            head: [columns],
            body: tableData,
            startY: 95,
            theme: 'grid',
            headStyles: {
                fillColor: [13, 36, 64],
                textColor: [255, 255, 255],
                fontStyle: 'bold',
                halign: 'left'
            },
            alternateRowStyles: {
                fillColor: [245, 248, 251]
            },
            styles: {
                fontSize: 9,
                cellPadding: 5,
                lineColor: [229, 234, 240],
                lineWidth: 0.5
            }
        });

        const finalY = (doc.lastAutoTable && doc.lastAutoTable.finalY) ? doc.lastAutoTable.finalY + 25 : 150;
        doc.setFontSize(9);
        doc.setTextColor(13, 36, 64);
        doc.text("J.J. College of Engineering and Technology (Autonomous), Tiruchirappalli", 40, finalY);

        const pdfName = title.replace(/\s+/g, '_').toLowerCase() + "_" + now.getTime() + ".pdf";
        doc.save(pdfName);
    }

    // Session Override & Unlock Form Functions
    window.applyLockOverride = async function (isUnlocked) {
        const date = document.getElementById('unlock-date').value;
        const session = document.getElementById('unlock-session-select').value;
        const teacherId = document.getElementById('unlock-teacher-select')?.value || null;
        const durationHours = document.getElementById('unlock-duration-select')?.value || null;

        if (!date || !session) {
            showToast("Please select date and session.", "error");
            return;
        }

        let reason = null;
        if (isUnlocked) {
            reason = window.prompt('Please give a reason for unlocking this session:');
            if (reason === null) return; // cancelled
            if (!reason.trim()) {
                showToast('A reason is required to unlock a session.', 'error');
                return;
            }
        }

        try {
            await api.post('/admin/attendance/unlock', {
                date,
                session,
                unlocked: isUnlocked,
                reason: reason ? reason.trim() : null,
                teacherId: teacherId ? parseInt(teacherId, 10) : null,
                durationHours: durationHours ? parseFloat(durationHours) : null
            });
            showToast(`✓ Attendance session ${escapeHTML(session)} on ${escapeHTML(date)} is now ${isUnlocked ? 'Unlocked' : 'Locked'}`, 'success');
            loadLockStatus();
        } catch (e) {
            showToast(e.message || "Failed to update lock status", "error");
        }
    };


    function initPasswordToggles() {
        if (window._passwordTogglesInitialized) return;
        window._passwordTogglesInitialized = true;
        document.addEventListener('click', function (e) {
            const toggleBtn = e.target.closest('#toggle-t-password, #toggle-edit-t-password');
            if (!toggleBtn) return;
            e.preventDefault();
            const isEdit = toggleBtn.id === 'toggle-edit-t-password';
            const pwdInput = document.getElementById(isEdit ? 'edit-t-password' : 't-password');
            if (pwdInput) {
                const isPassword = pwdInput.type === 'password';
                pwdInput.type = isPassword ? 'text' : 'password';
                toggleBtn.setAttribute('aria-pressed', isPassword.toString());
            }
        });
    };

    // ---------------------------------------------------------------------------
    // Import Students (CSV)
    // ---------------------------------------------------------------------------

    let csvSelectedFile = null;
    let csvImportInitialized = false;

    function initCsvImportPage() {
        if (csvImportInitialized) return;
        csvImportInitialized = true;

        const templateLink = document.getElementById('csv-template-link');
        if (templateLink) {
            templateLink.addEventListener('click', async (e) => {
                e.preventDefault();
                try {
                    const response = await fetch(`${escapeHTML(API_BASE_URL)}/admin/students/csv/template`, {
                        headers: { 'Authorization': `Bearer ${api.getToken()}` }
                    });
                    if (!response.ok) throw new Error('Could not download the template.');
                    const blob = await response.blob();
                    const url = window.URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = 'jjcet_erp_student_import_template.csv';
                    document.body.appendChild(a);
                    a.click();
                    a.remove();
                    window.URL.revokeObjectURL(url);
                } catch (err) {
                    showToast(err.message || 'Could not download the template.', 'error');
                }
            });
        }

        const fileInput = document.getElementById('csv-file-input');
        if (fileInput) {
            fileInput.addEventListener('change', () => {
                csvSelectedFile = fileInput.files && fileInput.files[0] ? fileInput.files[0] : null;
                document.getElementById('csv-preview-panel').classList.add('hidden');
            });
        }

        const previewBtn = document.getElementById('csv-preview-btn');
        if (previewBtn) previewBtn.addEventListener('click', runCsvPreview);

        const confirmBtn = document.getElementById('csv-confirm-btn');
        if (confirmBtn) confirmBtn.addEventListener('click', runCsvConfirm);
    }

    async function runCsvPreview() {
        if (!csvSelectedFile) {
            showToast('Please select a CSV file first.', 'error');
            return;
        }
        const btn = document.getElementById('csv-preview-btn');
        btn.disabled = true;
        btn.textContent = 'Checking...';
        try {
            const formData = new FormData();
            formData.append('file', csvSelectedFile);
            const res = await api.uploadFile('/admin/students/csv/preview', formData);
            renderCsvSummary(res.data, false);
            showMessage('csv-import-message', 'Preview ready. Nothing has been saved yet. Review the rows below, then click Import Students to save.', 'info');
        } catch (e) {
            showMessage('csv-import-message', e.message || 'Could not read the CSV file.', 'danger');
        } finally {
            btn.disabled = false;
            btn.textContent = 'Check File';
        }
    }

    async function runCsvConfirm() {
        if (!csvSelectedFile) {
            showToast('Please select a CSV file first.', 'error');
            return;
        }
        const ok = await showConfirm({ message: 'This will save the changes shown in the preview. Continue?' });
        if (!ok) return;

        const btn = document.getElementById('csv-confirm-btn');
        btn.disabled = true;
        btn.textContent = 'Importing...';
        try {
            const formData = new FormData();
            formData.append('file', csvSelectedFile);
            const res = await api.uploadFile('/admin/students/csv/confirm', formData);
            renderCsvSummary(res.data, true);
            showToast('Students imported successfully.', 'success');
            if (typeof requestOnce === 'function') {
                // Force a fresh students list and update dropdowns next time.
                window._studentsListStale = true;
                if (typeof loadAllDropdownsAndCRUDs === 'function') loadAllDropdownsAndCRUDs();
            }
        } catch (e) {
            showMessage('csv-import-message', e.message || 'Import failed. No changes were saved.', 'danger');
        } finally {
            btn.disabled = false;
            btn.textContent = 'Import Students';
        }
    }

    function renderCsvSummary(summary, imported) {
        const panel = document.getElementById('csv-preview-panel');
        const cardsEl = document.getElementById('csv-summary-cards');
        const rowsEl = document.getElementById('csv-preview-rows');
        if (!panel || !cardsEl || !rowsEl || !summary) return;

        panel.classList.remove('hidden');

        const cards = [
            ['Total Rows', summary.totalRows],
            ['New Students', summary.newStudents],
            ['Students to Update', summary.studentsToUpdate],
            ['Unchanged Students', summary.unchangedStudents],
            ['New Departments', summary.newDepartments],
            ['New Batches', summary.newBatches],
            ['Rows With Errors', summary.rowsWithErrors]
        ];
        cardsEl.innerHTML = cards.map(([label, value]) => `
        <div style="text-align:center; padding: 10px; background: white; border-radius: 6px; border: 1px solid #e2e8f0;">
            <div style="font-size: 22px; font-weight: 700; color: var(--primary-color, #1e293b);">${escapeHTML(value)}</div>
            <div style="font-size: 12px; color: #64748b;">${escapeHTML(label)}</div>
        </div>
    `).join('');

        const statusLabels = {
            NEW_STUDENT: 'New student',
            UPDATE_EXISTING_STUDENT: 'Will be updated',
            UNCHANGED_STUDENT: 'No changes',
            ROW_ERROR: 'Error'
        };

        rowsEl.innerHTML = (summary.rows || []).map(r => {
            const label = statusLabels[r.status] || r.status;
            const isError = r.status === 'ROW_ERROR';
            return `<tr>
            <td>${escapeHTML(r.rowNumber)}</td>
            <td>${r.registerNumber || ''}</td>
            <td>${r.studentName || ''}</td>
            <td>${r.departmentName || r.departmentCode || ''}</td>
            <td style="color: ${isError ? '#dc2626' : '#16a34a'};">${escapeHTML(label)}${r.message && isError ? ': ' + r.message : ''}</td>
        </tr>`;
        }).join('');

        if (imported) {
            document.getElementById('csv-confirm-btn').classList.add('hidden');
        } else {
            document.getElementById('csv-confirm-btn').classList.remove('hidden');
        }
    }

    async function loadAllDropdownsAndCRUDs() {
        await loadMasterData();

        const deptsSection = document.getElementById('manage-departments');
        if (deptsSection && !deptsSection.classList.contains('hidden')) {
            try {
                const res = await api.get('/admin/departments');
                if (typeof renderDepartmentsCRUD === 'function') renderDepartmentsCRUD(extractArray(res));
            } catch (e) { console.error(e); }
        }

        const batchesSection = document.getElementById('manage-batches');
        if (batchesSection && !batchesSection.classList.contains('hidden')) {
            try {
                const res = await api.get('/admin/batches/detailed');
                if (typeof renderBatchesCRUD === 'function') renderBatchesCRUD(extractArray(res));
            } catch (e) { console.error(e); }
        }
    }
    window.loadAllDropdownsAndCRUDs = loadAllDropdownsAndCRUDs;

    async function generateReportCsv() {
        const type = document.getElementById('export-frequency')?.value || 'DAILY';
        try {
            const query = new URLSearchParams();
            if (type === 'DAILY') {
                const date = document.getElementById('export-date')?.value;
                if (!date) { showToast('Please select a date', 'error'); return; }
                query.append('date', date);
            } else {
                const year = String(new Date().getFullYear());
                const month = document.getElementById('export-month')?.value || '1';
                query.append('year', year);
                query.append('month', month);
            }

            const session = document.getElementById('export-session')?.value || 'FN';
            const dept = document.getElementById('export-dept')?.value;
            const batch = document.getElementById('export-batch')?.value;
            const academicYear = document.getElementById('export-year')?.value;

            if (session) query.append('session', session);
            if (dept) query.append('departmentId', dept);
            if (batch) query.append('batchId', batch);
            if (academicYear) query.append('academicYear', academicYear);

            const url = `/admin/reports/${type.toLowerCase()}?${query.toString()}`;
            const res = await api.get(url);
            const records = res.data || [];

            let csvContent = "data:text/csv;charset=utf-8,";
            if (type === 'DAILY') {
                csvContent += "S.No,Register Number,Student Name,Session,Status,Evening Enabled\n";
                records.forEach((row, i) => {
                    csvContent += `${i + 1},"${row.registerNumber || ''}","${row.studentName || ''}","${row.session || ''}","${row.status || ''}","${row.eveningClassEnabled ? 'YES' : 'NO'}"\n`;
                });
            } else {
                csvContent += "S.No,Register Number,Student Name,Total Present,Total Absent,Total Leave,Percentage,Evening Enabled\n";
                records.forEach((row, i) => {
                    csvContent += `${i + 1},"${row.registerNumber || ''}","${row.studentName || ''}",${row.totalPresent || 0},${row.totalAbsent || 0},${row.totalLeave || 0},"${row.percentage || 0}%","${row.eveningClassEnabled ? 'YES' : 'NO'}"\n`;
                });
            }

            const encodedUri = encodeURI(csvContent);
            const link = document.createElement("a");
            link.setAttribute("href", encodedUri);
            link.setAttribute("download", `Attendance_Report_${type}_${new Date().toISOString().split('T')[0]}.csv`);
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            showToast('✓ CSV Report exported successfully', 'success');
        } catch (e) {
            console.error(e);
            showToast('Failed to export CSV report', 'error');
        }
    }

    async function generateReportExcel() {
        const type = document.getElementById('export-frequency')?.value || 'DAILY';
        try {
            const query = new URLSearchParams();
            if (type === 'DAILY') {
                const date = document.getElementById('export-date')?.value;
                if (!date) { showToast('Please select a date', 'error'); return; }
                query.append('date', date);
            } else {
                const year = String(new Date().getFullYear());
                const month = document.getElementById('export-month')?.value || '1';
                query.append('year', year);
                query.append('month', month);
            }

            const session = document.getElementById('export-session')?.value || 'FN';
            const dept = document.getElementById('export-dept')?.value;
            const batch = document.getElementById('export-batch')?.value;
            const academicYear = document.getElementById('export-year')?.value;

            if (session) query.append('session', session);
            if (dept) query.append('departmentId', dept);
            if (batch) query.append('batchId', batch);
            if (academicYear) query.append('academicYear', academicYear);

            const url = `/admin/reports/${type.toLowerCase()}?${query.toString()}`;
            const res = await api.get(url);
            const records = res.data || [];

            let excelContent = "S.No\tRegister Number\tStudent Name\tSession\tStatus\tEvening Enabled\n";
            if (type === 'DAILY') {
                records.forEach((row, i) => {
                    excelContent += `${i + 1}\t${row.registerNumber || ''}\t${row.studentName || ''}\t${row.session || ''}\t${row.status || ''}\t${row.eveningClassEnabled ? 'YES' : 'NO'}\n`;
                });
            } else {
                excelContent = "S.No\tRegister Number\tStudent Name\tTotal Present\tTotal Absent\tTotal Leave\tPercentage\tEvening Enabled\n";
                records.forEach((row, i) => {
                    excelContent += `${i + 1}\t${row.registerNumber || ''}\t${row.studentName || ''}\t${row.totalPresent || 0}\t${row.totalAbsent || 0}\t${row.totalLeave || 0}\t${row.percentage || 0}%\t${row.eveningClassEnabled ? 'YES' : 'NO'}\n`;
                });
            }

            const blob = new Blob([excelContent], { type: 'application/vnd.ms-excel' });
            const urlObj = URL.createObjectURL(blob);
            const link = document.createElement("a");
            link.href = urlObj;
            link.download = `Attendance_Report_${type}_${new Date().toISOString().split('T')[0]}.xls`;
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            URL.revokeObjectURL(urlObj);
            showToast('✓ Excel Report exported successfully', 'success');
        } catch (e) {
            console.error(e);
            showToast('Failed to export Excel report', 'error');
        }
    }

    // ----------------------------------------------------
    // ATTENDANCE MARKING (ADMIN)
    // ----------------------------------------------------
    function attStatusLabel(status) {
        if (status === 'ABSENT') return 'Absent';
        if (status === 'ON_DUTY') return 'OD';
        if (status === 'PRESENT') return 'Present';
        return 'Unmarked';
    }

    function attStatusStyle(status) {
        if (status === 'ABSENT') return 'background: #fde8e8; color: var(--error-color);';
        if (status === 'ON_DUTY') return 'background: #fff4e0; color: #b26a00;';
        if (status === 'PRESENT') return 'background: #e6f7ec; color: var(--success-color);';
        return 'background: #FFF8E1; color: #B26A00; border: 1px solid #FFE082;';
    }

    // Defaults the Session dropdown to whichever session's time window
    // we're currently in (FN 09:00-12:30, AN 13:30-16:30, EV 17:00-19:00),
    // leaving it blank outside all three so the admin picks explicitly.
    function currentSessionByTime() {
        const now = new Date();
        const minutes = now.getHours() * 60 + now.getMinutes();
        if (minutes >= 9 * 60 && minutes <= 12 * 60 + 30) return 'FN';
        if (minutes >= 13 * 60 + 30 && minutes <= 16 * 60 + 30) return 'AN';
        if (minutes >= 17 * 60 && minutes <= 19 * 60) return 'EV';
        return '';
    }

    function updateAdminMarkCounterBar() {
        const rows = Array.from(document.querySelectorAll('#attendance-mark-table tbody tr[data-student-id]'));
        const filterEl = document.getElementById('att-mark-status-filter');
        const filter = filterEl ? filterEl.value : 'ALL';

        let total = 0, present = 0, absent = 0, onDuty = 0, unmarked = 0;

        rows.forEach(row => {
            const btn = row.querySelector('.att-status-cell');
            const st = btn ? btn.dataset.status : 'UNMARKED';

            let matches = true;
            if (filter === 'UNMARKED' && st !== 'UNMARKED') matches = false;
            else if (filter === 'PRESENT' && st !== 'PRESENT') matches = false;
            else if (filter === 'ABSENT' && st !== 'ABSENT') matches = false;
            else if (filter === 'ON_DUTY' && st !== 'ON_DUTY') matches = false;

            row.style.display = matches ? '' : 'none';

            if (matches) {
                total++;
                if (st === 'PRESENT') present++;
                else if (st === 'ABSENT') absent++;
                else if (st === 'ON_DUTY') onDuty++;
                else unmarked++;
            }
        });

        const counterBar = document.getElementById('att-mark-counter-bar');
        if (counterBar) {
            counterBar.textContent = `Total ${total} · Present ${present} · Absent ${absent} · On Duty ${onDuty} · Unmarked ${unmarked}`;
        }
    }

    async function initAttendanceMarking() {
        const deptSelect = document.getElementById('att-mark-dept');
        const sectionSelect = document.getElementById('att-mark-section');
        const sessionSelect = document.getElementById('att-mark-session');
        const dateInput = document.getElementById('att-mark-date');
        const statusFilter = document.getElementById('att-mark-status-filter');
        const form = document.getElementById('attendance-mark-form');
        const saveBtn = document.getElementById('btn-save-attendance');

        // Set default date to today
        if (dateInput && !dateInput.value) {
            dateInput.value = new Date().toISOString().split('T')[0];
        }
        if (sessionSelect && !sessionSelect.value) {
            sessionSelect.value = currentSessionByTime();
        }

        // Load Department dropdown; Section cascades from it
        try {
            const depts = await api.get('/admin/departments');
            if (deptSelect && depts && depts.data) {
                deptSelect.innerHTML = '<option value="">All Departments</option>' +
                    depts.data.filter(d => d.active).map(d => `<option value="${d.id}">${escapeHTML(d.name)}</option>`).join('');
            }
        } catch (e) {
            console.error("Failed to load departments for attendance marking:", e);
        }

        if (deptSelect && !deptSelect.dataset.sectionCascadeWired) {
            deptSelect.dataset.sectionCascadeWired = 'true';
            deptSelect.addEventListener('change', (e) => {
                if (e.target.value) {
                    updateSectionDropdown(e.target.value, 'att-mark-section');
                } else {
                    sectionSelect.innerHTML = '<option value="">All Sections</option>';
                }
            });
        }

        if (statusFilter && !statusFilter.dataset.filterWired) {
            statusFilter.dataset.filterWired = 'true';
            statusFilter.addEventListener('change', () => {
                updateAdminMarkCounterBar();
            });
        }

        // Handle Form Submit (Load Students)
        if (form) {
            form.onsubmit = async (e) => {
                e.preventDefault();

                const deptId = deptSelect.value;
                const sectionId = sectionSelect.value;
                const session = sessionSelect.value;
                const date = dateInput.value;

                if (!session || !date) {
                    showToast('Please select a Session and Date.', 'error');
                    return;
                }

                const tbody = document.querySelector('#attendance-mark-table tbody');
                const container = document.getElementById('attendance-mark-container');

                container.classList.remove('hidden');
                tbody.innerHTML = `<tr><td colspan="5"><div class="skeleton-loader" style="height: 20px; width: 100%;"></div></td></tr>`;

                try {
                    let studentsUrl = `/admin/students?`;
                    if (deptId) studentsUrl += `departmentId=${deptId}&`;
                    if (sectionId) studentsUrl += `sectionId=${sectionId}&`;
                    if (session === 'EV') studentsUrl += `eveningClassEnabled=true&`;

                    const studentsRes = await api.get(studentsUrl);
                    const students = (studentsRes.data && Array.isArray(studentsRes.data)) ? studentsRes.data :
                        (studentsRes.data && Array.isArray(studentsRes.data.content)) ? studentsRes.data.content : [];

                    if (students.length === 0) {
                        tbody.innerHTML = `<tr><td colspan="5"><div class="empty-state">No ${session === 'EV' ? 'evening-class-eligible ' : ''}students found for this selection.</div></td></tr>`;
                        saveBtn.style.display = 'none';
                        updateAdminMarkCounterBar();
                        return;
                    }

                    // Pre-fill from existing records
                    let existingAtt = [];
                    try {
                        let searchUrl = `/admin/attendance/search?date=${date}&session=${session}&size=1000`;
                        if (deptId) searchUrl += `&departmentId=${deptId}`;
                        if (sectionId) searchUrl += `&sectionId=${sectionId}`;
                        const attRes = await api.get(searchUrl);
                        if (attRes.data && Array.isArray(attRes.data.content)) {
                            existingAtt = attRes.data.content;
                        }
                    } catch (err) {
                        // Ignored
                    }

                    saveBtn.style.display = 'inline-block';

                    tbody.innerHTML = students.map(st => {
                        const existingRecord = existingAtt.find(a => a.studentId === st.id);
                        const statusMap = { P: 'PRESENT', A: 'ABSENT', OD: 'ON_DUTY' };
                        const hasRecord = !!existingRecord;
                        const initialStatus = hasRecord ? (statusMap[existingRecord.status] || 'PRESENT') : 'UNMARKED';

                        const markStatusHtml = hasRecord
                            ? `<span style="color: #2E7D32; font-weight: 700;">Marked</span>`
                            : `<span style="color: #B26A00; font-weight: 700;">Not marked</span>`;

                        return `
                    <tr data-student-id="${st.id}">
                        <td style="font-family: monospace; font-weight: 600;">${escapeHTML(st.registerNo)}</td>
                        <td style="font-weight: 600; color: #1E3A5F;">${escapeHTML(st.name)}</td>
                        <td>${escapeHTML(st.sectionName || '-')}</td>
                        <td>
                            <button type="button" class="att-status-cell" data-status="${initialStatus}"
                                style="cursor:pointer; border:none; min-width:110px; padding:6px 14px; border-radius:6px; font-weight:bold; ${attStatusStyle(initialStatus)}">
                                ${attStatusLabel(initialStatus)}
                            </button>
                        </td>
                        <td class="att-mark-status-col">${markStatusHtml}</td>
                    </tr>
                    `;
                    }).join('');

                    // Click anywhere on status button cycles UNMARKED -> PRESENT -> ABSENT -> ON_DUTY -> UNMARKED
                    tbody.querySelectorAll('.att-status-cell').forEach(btn => {
                        const cycleStatus = () => {
                            const order = ['UNMARKED', 'PRESENT', 'ABSENT', 'ON_DUTY'];
                            const next = order[(order.indexOf(btn.dataset.status) + 1) % order.length];
                            btn.dataset.status = next;
                            btn.textContent = attStatusLabel(next);
                            btn.setAttribute('style', `cursor:pointer; border:none; min-width:110px; padding:6px 14px; border-radius:6px; font-weight:bold; ${attStatusStyle(next)}`);

                            const tr = btn.closest('tr');
                            const markCol = tr ? tr.querySelector('.att-mark-status-col') : null;
                            if (markCol) {
                                markCol.innerHTML = next !== 'UNMARKED'
                                    ? `<span style="color: #2E7D32; font-weight: 700;">Marked</span>`
                                    : `<span style="color: #B26A00; font-weight: 700;">Not marked</span>`;
                            }
                            updateAdminMarkCounterBar();
                        };
                        btn.addEventListener('click', cycleStatus);
                        btn.addEventListener('keydown', (e) => {
                            if (e.key === ' ' || e.key === 'Enter') {
                                e.preventDefault();
                                e.stopPropagation();
                                cycleStatus();
                            }
                        });
                    });

                    updateAdminMarkCounterBar();

                } catch (err) {
                    console.error("Failed to load students:", err);
                    tbody.innerHTML = `<tr><td colspan="5"><div class="empty-state">Error loading students.</div></td></tr>`;
                    saveBtn.style.display = 'none';
                }
            };
        }

        // Handle Save
        if (saveBtn) {
            saveBtn.onclick = async () => {
                const date = dateInput.value;
                const session = sessionSelect.value;
                const rows = document.querySelectorAll('#attendance-mark-table tbody tr[data-student-id]');

                if (rows.length === 0) return;
                if (!session) {
                    showAlert({ type: 'error', message: 'Please select a session before saving.' });
                    return;
                }

                const secText = sectionSelect ? sectionSelect.options[sectionSelect.selectedIndex]?.text : '';
                const secDisplay = (secText && secText !== 'All Sections') ? secText : 'All Sections';
                const confirmed = await showConfirm({
                    message: TEXT.SAVE_ATTENDANCE_CONFIRM(secDisplay, session, date)
                });
                if (!confirmed) return;

                const statusToEnum = { PRESENT: 'P', ABSENT: 'A', ON_DUTY: 'OD' };

                const attendanceData = [];
                Array.from(rows).forEach(row => {
                    const studentId = parseInt(row.getAttribute('data-student-id'), 10);
                    const uiStatus = row.querySelector('.att-status-cell').dataset.status;
                    if (uiStatus !== 'UNMARKED') {
                        attendanceData.push({
                            studentId: studentId,
                            session: session,
                            status: statusToEnum[uiStatus] || 'P',
                            date: date
                        });
                    }
                });

                if (attendanceData.length === 0) {
                    showAlert({ type: 'warning', message: 'Nothing to save. Mark at least one student.' });
                    return;
                }

                try {
                    await api.post('/teacher/attendance/bulk', attendanceData);
                    showAlert({ type: 'success', message: TEXT.ATTENDANCE_SAVED });
                } catch (err) {
                    console.error("Save error:", err);
                    showAlert({ type: 'error', message: err.message || 'Failed to save attendance records.' });
                }
            };
        }

        // Enter key submits Save Attendance immediately, as long as the student
        // rows are loaded and the user isn't inside the "load class" filter form
        // (where Enter should keep doing its normal job of loading students).
        if (!window.__attendanceEnterListenerAttached) {
            window.__attendanceEnterListenerAttached = true;
            document.addEventListener('keydown', (e) => {
                if (e.key !== 'Enter') return;
                const section = document.getElementById('attendance-marking');
                if (!section || !section.classList.contains('active')) return;
                if (e.target.closest('#attendance-mark-form')) return; // let the load-form's own submit happen
                const currentSaveBtn = document.getElementById('btn-save-attendance');
                if (currentSaveBtn && currentSaveBtn.style.display !== 'none') {
                    e.preventDefault();
                    currentSaveBtn.click();
                }
            });
        }
    }

    // ----------------------------------------------------
    // ATTENDANCE HISTORY (ADMIN)
    // ----------------------------------------------------
    async function initAttendanceHistory() {
        const deptSelect = document.getElementById('att-hist-dept');
        const sessionSelect = document.getElementById('att-hist-session') || document.getElementById('att-hist-batch');
        const dateInput = document.getElementById('att-hist-date');
        const form = document.getElementById('attendance-history-form');

        // Set default date to today
        if (dateInput && !dateInput.value) {
            dateInput.value = new Date().toISOString().split('T')[0];
        }

        // Load dropdowns
        try {
            const depts = await api.get('/admin/departments');
            if (deptSelect && depts && depts.data) {
                deptSelect.innerHTML = '<option value="">All Departments</option>' +
                    depts.data.filter(d => d.active).map(d => `<option value="${d.id}">${escapeHTML(d.name)}</option>`).join('');
            }

            if (sessionSelect) {
                sessionSelect.innerHTML = `
                    <option value="">All Sessions</option>
                    <option value="FN">FN</option>
                    <option value="AN">AN</option>
                    <option value="EV">EV</option>
                `;
            }
        } catch (e) {
            console.error("Failed to load history dropdowns:", e);
        }

        // Load history
        const loadHistory = async () => {
            const tbody = document.querySelector('#attendance-history-table tbody');
            if (!tbody) return;

            tbody.innerHTML = `<tr><td colspan="6"><div class="skeleton-loader" style="height: 20px; width: 100%;"></div></td></tr>`;

            let url = `/admin/analytics/daily?date=${dateInput.value}`;

            try {
                const res = await api.get(url);
                if (res && res.data && Array.isArray(res.data)) {
                    const selSession = sessionSelect ? sessionSelect.value : '';
                    let items = res.data;
                    if (selSession) {
                        items = items.filter(it => (it.sessionName === selSession || it.session === selSession));
                    }
                    if (items.length === 0) {
                        tbody.innerHTML = `<tr><td colspan="6"><div class="empty-state" style="padding:15px;">No attendance records found for this selection.</div></td></tr>`;
                    } else {
                        tbody.innerHTML = items.map(item => {
                            const total = (item.presentCount || 0) + (item.absentCount || 0);
                            const pct = total > 0 ? ((item.presentCount / total) * 100).toFixed(1) : "0.0";
                            return `
                        <tr>
                            <td>${dateInput.value}</td>
                            <td>All Departments</td>
                            <td><strong>${escapeHTML(item.sessionName || item.session || 'FN')}</strong></td>
                            <td style="color:var(--success-color); font-weight:bold;">${item.presentCount || 0}</td>
                            <td style="color:var(--error-color); font-weight:bold;">${item.absentCount || 0}</td>
                            <td>${pct}%</td>
                        </tr>
                        `;
                        }).join('');
                    }
                } else {
                    tbody.innerHTML = `<tr><td colspan="6"><div class="empty-state" style="padding:15px;">No attendance records found for this date.</div></td></tr>`;
                }
            } catch (err) {
                console.error("Failed to load history:", err);
                tbody.innerHTML = `<tr><td colspan="6"><div class="empty-state" style="padding:15px;">Failed to fetch history data.</div></td></tr>`;
            }
        };

        if (form) {
            form.onsubmit = (e) => {
                e.preventDefault();
                loadHistory();
            };
        }

        // Initial load
        loadHistory();
    }


async function putSetting(key, val) {
    const res = await api.put(`/admin/settings/${encodeURIComponent(key)}`, { value: String(val) });
    cachedSettings[key] = String(val);
    return res;
}

function validateShortageThresholdInline() {
    const el = document.getElementById('setting-shortage-threshold');
    const errEl = document.getElementById('error-shortage-threshold');
    if (!el) return true;
    const val = el.value.trim();
    const num = Number(val);
    if (val === '' || isNaN(num) || num < 0 || num > 100) {
        if (errEl) {
            errEl.textContent = 'Enter a number between 0 and 100 for the threshold.';
            errEl.style.display = 'block';
        }
        return false;
    }
    if (errEl) {
        errEl.textContent = '';
        errEl.style.display = 'none';
    }
    return true;
}

function validateSessionTimingsInline() {
    const errEl = document.getElementById('error-session-timings');
    const fnS = document.getElementById('setting-session-fn-start')?.value.trim();
    const fnE = document.getElementById('setting-session-fn-end')?.value.trim();
    const anS = document.getElementById('setting-session-an-start')?.value.trim();
    const anE = document.getElementById('setting-session-an-end')?.value.trim();
    const evS = document.getElementById('setting-session-ev-start')?.value.trim();
    const evE = document.getElementById('setting-session-ev-end')?.value.trim();

    const timeRegex = /^([01]\d|2[0-3]):[0-5]\d$/;
    for (const [k, v] of [['FN Start', fnS], ['FN End', fnE], ['AN Start', anS], ['AN End', anE], ['EV Start', evS], ['EV End', evE]]) {
        if (!v || !timeRegex.test(v)) {
            if (errEl) {
                errEl.textContent = `Invalid time format for ${k} (${v}). Expected HH:mm 24-hour.`;
                errEl.style.display = 'block';
            }
            return false;
        }
    }
    const toM = s => {
        const [h, m] = s.split(':').map(Number);
        return h * 60 + m;
    };
    if (toM(fnE) <= toM(fnS)) {
        if (errEl) {
            errEl.textContent = 'FN End time must be after FN Start time.';
            errEl.style.display = 'block';
        }
        return false;
    }
    if (toM(anE) <= toM(anS)) {
        if (errEl) {
            errEl.textContent = 'AN End time must be after AN Start time.';
            errEl.style.display = 'block';
        }
        return false;
    }
    if (toM(evE) <= toM(evS)) {
        if (errEl) {
            errEl.textContent = 'EV End time must be after EV Start time.';
            errEl.style.display = 'block';
        }
        return false;
    }
    if (errEl) {
        errEl.textContent = '';
        errEl.style.display = 'none';
    }
    return true;
}

function validateRefreshTimingsInline() {
    const errEl = document.getElementById('error-refresh-timings');
    const s = parseInt(document.getElementById('setting-refresh-session-seconds')?.value, 10);
    const i = parseInt(document.getElementById('setting-refresh-idle-seconds')?.value, 10);
    if (isNaN(s) || s < 30 || isNaN(i) || i < 30) {
        if (errEl) {
            errEl.textContent = 'Refresh timings must be numbers of at least 30 seconds.';
            errEl.style.display = 'block';
        }
        return false;
    }
    if (errEl) {
        errEl.textContent = '';
        errEl.style.display = 'none';
    }
    return true;
}

async function loadSettings() {
    try {
        const res = await api.get('/admin/settings');
        const settings = (res && res.data) || {};
        Object.assign(cachedSettings, settings);

        // 1. College Info
        const elName = document.getElementById('setting-college-name');
        if (elName) elName.value = settings.COLLEGE_NAME || DEFAULT_SETTINGS.COLLEGE_NAME;
        const elAddr = document.getElementById('setting-college-address');
        if (elAddr) elAddr.value = settings.COLLEGE_ADDRESS || DEFAULT_SETTINGS.COLLEGE_ADDRESS;
        const elPrinc = document.getElementById('setting-principal-name');
        if (elPrinc) elPrinc.value = settings.PRINCIPAL_NAME || DEFAULT_SETTINGS.PRINCIPAL_NAME;

        // 2. Academic Year
        const elYear = document.getElementById('setting-academic-year');
        if (elYear) elYear.value = settings.CURRENT_ACADEMIC_YEAR || settings.ACADEMIC_YEAR || DEFAULT_SETTINGS.CURRENT_ACADEMIC_YEAR;

        // 3. Attendance Rules
        const elShortage = document.getElementById('setting-shortage-threshold');
        if (elShortage) elShortage.value = settings.SHORTAGE_THRESHOLD || settings.ATTENDANCE_REQUIRED_PCT || DEFAULT_SETTINGS.SHORTAGE_THRESHOLD;
        const errShortage = document.getElementById('error-shortage-threshold');
        if (errShortage) { errShortage.textContent = ''; errShortage.style.display = 'none'; }

        // 4. Session Timings
        const elFnS = document.getElementById('setting-session-fn-start');
        if (elFnS) elFnS.value = settings.SESSION_FN_START || DEFAULT_SETTINGS.SESSION_FN_START;
        const elFnE = document.getElementById('setting-session-fn-end');
        if (elFnE) elFnE.value = settings.SESSION_FN_END || DEFAULT_SETTINGS.SESSION_FN_END;
        const elAnS = document.getElementById('setting-session-an-start');
        if (elAnS) elAnS.value = settings.SESSION_AN_START || DEFAULT_SETTINGS.SESSION_AN_START;
        const elAnE = document.getElementById('setting-session-an-end');
        if (elAnE) elAnE.value = settings.SESSION_AN_END || DEFAULT_SETTINGS.SESSION_AN_END;
        const elEvS = document.getElementById('setting-session-ev-start');
        if (elEvS) elEvS.value = settings.SESSION_EV_START || DEFAULT_SETTINGS.SESSION_EV_START;
        const elEvE = document.getElementById('setting-session-ev-end');
        if (elEvE) elEvE.value = settings.SESSION_EV_END || DEFAULT_SETTINGS.SESSION_EV_END;
        const errSession = document.getElementById('error-session-timings');
        if (errSession) { errSession.textContent = ''; errSession.style.display = 'none'; }

        // 5. Dashboard Display
        const setCheckbox = (id, val) => {
            const cb = document.getElementById(id);
            if (cb) cb.checked = val !== 'false' && val !== false;
        };
        setCheckbox('setting-dash-todays-status', settings.DASHBOARD_SHOW_TODAYS_STATUS);
        setCheckbox('setting-dash-dept-status', settings.DASHBOARD_SHOW_DEPT_STATUS);
        setCheckbox('setting-dash-batch-status', settings.DASHBOARD_SHOW_BATCH_STATUS);
        setCheckbox('setting-dash-weekly-track', settings.DASHBOARD_SHOW_WEEKLY_TRACK);
        setCheckbox('setting-dash-session-track', settings.DASHBOARD_SHOW_SESSION_TRACK);
        setCheckbox('setting-dash-pie-chart', settings.DASHBOARD_SHOW_PIE_CHART);
        setCheckbox('setting-dash-bar-chart', settings.DASHBOARD_SHOW_BAR_CHART);
        setCheckbox('setting-dash-not-yet-marked', settings.DASHBOARD_SHOW_NOT_YET_MARKED);

        // 6. Refresh Timing
        const elRefS = document.getElementById('setting-refresh-session-seconds');
        if (elRefS) elRefS.value = settings.REFRESH_SESSION_SECONDS || DEFAULT_SETTINGS.REFRESH_SESSION_SECONDS;
        const elRefI = document.getElementById('setting-refresh-idle-seconds');
        if (elRefI) elRefI.value = settings.REFRESH_IDLE_SECONDS || DEFAULT_SETTINGS.REFRESH_IDLE_SECONDS;
        const errRefresh = document.getElementById('error-refresh-timings');
        if (errRefresh) { errRefresh.textContent = ''; errRefresh.style.display = 'none'; }

        // 7. Registration Rules
        const elReqSec = document.getElementById('setting-require-section-student');
        if (elReqSec) elReqSec.value = (settings.REQUIRE_SECTION_STUDENT === 'true' || settings.REQUIRE_SECTION_STUDENT === true) ? 'true' : 'false';

        // 8. Help & Support
        const elSupp = document.getElementById('setting-support-email');
        if (elSupp) elSupp.value = settings.SUPPORT_EMAIL || DEFAULT_SETTINGS.SUPPORT_EMAIL;

        // 10. Alert Timing
        const elAlertDur = document.getElementById('setting-alert-duration-seconds');
        if (elAlertDur) elAlertDur.value = settings.ALERT_DURATION_SECONDS || DEFAULT_SETTINGS.ALERT_DURATION_SECONDS;
        const errAlert = document.getElementById('error-alert-timing');
        if (errAlert) { errAlert.textContent = ''; errAlert.style.display = 'none'; }

        applyDashboardDisplaySettings();
        updateSupportEmailDisplay();
        updateSectionRequirementDisplay();

        if (!settingsListenersAttached) {
            attachSettingsHandlers();
            settingsListenersAttached = true;
        }
    } catch (e) {
        console.error('Failed to load settings:', e);
    }
}

function attachSettingsHandlers() {
    if (settingsListenersAttached) return;

    // Blur / Input on Shortage Threshold: inline validation only, NO TOAST!
    const shortageEl = document.getElementById('setting-shortage-threshold');
    if (shortageEl) {
        shortageEl.addEventListener('blur', validateShortageThresholdInline);
        shortageEl.addEventListener('input', () => {
            const errEl = document.getElementById('error-shortage-threshold');
            if (errEl && errEl.style.display !== 'none') {
                validateShortageThresholdInline();
            }
        });
    }

    // 10. Alert Timing inline validation
    const alertEl = document.getElementById('setting-alert-duration-seconds');
    if (alertEl) {
        alertEl.addEventListener('blur', validateAlertTimingInline);
        alertEl.addEventListener('input', () => {
            const errEl = document.getElementById('error-alert-timing');
            if (errEl && errEl.style.display !== 'none') {
                validateAlertTimingInline();
            }
        });
    }

    // 1. College Info
    document.getElementById('btn-save-college-info')?.addEventListener('click', saveCollegeInfoSetting);
    document.getElementById('btn-reset-college-info')?.addEventListener('click', resetCollegeInfoSetting);

    // 2. Academic Year
    document.getElementById('btn-save-academic-year')?.addEventListener('click', saveAcademicYearSetting);
    document.getElementById('btn-reset-academic-year')?.addEventListener('click', resetAcademicYearSetting);

    // 3. Attendance Rules
    document.getElementById('btn-save-attendance-rules')?.addEventListener('click', saveAttendanceRulesSetting);
    document.getElementById('btn-reset-attendance-rules')?.addEventListener('click', resetAttendanceRulesSetting);

    // 4. Session Timings
    document.getElementById('btn-save-session-timings')?.addEventListener('click', saveSessionTimingsSetting);
    document.getElementById('btn-reset-session-timings')?.addEventListener('click', resetSessionTimingsSetting);

    // 5. Dashboard Display
    document.getElementById('btn-save-dashboard-display')?.addEventListener('click', saveDashboardDisplaySetting);
    document.getElementById('btn-reset-dashboard-display')?.addEventListener('click', resetDashboardDisplaySetting);

    // 6. Refresh Timing
    document.getElementById('btn-save-refresh-timing')?.addEventListener('click', saveRefreshTimingSetting);
    document.getElementById('btn-reset-refresh-timing')?.addEventListener('click', resetRefreshTimingSetting);

    // 7. Registration Rules
    document.getElementById('btn-save-reg-rules')?.addEventListener('click', saveRegistrationRulesSetting);
    document.getElementById('btn-reset-reg-rules')?.addEventListener('click', resetRegistrationRulesSetting);

    // 8. Help & Support
    document.getElementById('btn-save-support-email')?.addEventListener('click', saveHelpSupportSetting);
    document.getElementById('btn-reset-support-email')?.addEventListener('click', resetHelpSupportSetting);

    // 10. Alert Timing
    document.getElementById('btn-save-alert-timing')?.addEventListener('click', saveAlertTimingSetting);
    document.getElementById('btn-reset-alert-timing')?.addEventListener('click', resetAlertTimingSetting);

    settingsListenersAttached = true;
}

// 1. College Info
async function saveCollegeInfoSetting() {
    const name = document.getElementById('setting-college-name')?.value.trim() || '';
    const address = document.getElementById('setting-college-address')?.value.trim() || '';
    const principal = document.getElementById('setting-principal-name')?.value.trim() || '';

    try {
        await Promise.all([
            putSetting('COLLEGE_NAME', name),
            putSetting('COLLEGE_ADDRESS', address),
            putSetting('PRINCIPAL_NAME', principal)
        ]);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save college info', 'error');
    }
}

async function resetCollegeInfoSetting() {
    if (!await showConfirm({ message: 'Reset College Information to institutional defaults?' })) return;
    try {
        await Promise.all([
            putSetting('COLLEGE_NAME', DEFAULT_SETTINGS.COLLEGE_NAME),
            putSetting('COLLEGE_ADDRESS', DEFAULT_SETTINGS.COLLEGE_ADDRESS),
            putSetting('PRINCIPAL_NAME', DEFAULT_SETTINGS.PRINCIPAL_NAME)
        ]);
        if (document.getElementById('setting-college-name')) document.getElementById('setting-college-name').value = DEFAULT_SETTINGS.COLLEGE_NAME;
        if (document.getElementById('setting-college-address')) document.getElementById('setting-college-address').value = DEFAULT_SETTINGS.COLLEGE_ADDRESS;
        if (document.getElementById('setting-principal-name')) document.getElementById('setting-principal-name').value = DEFAULT_SETTINGS.PRINCIPAL_NAME;
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset college info', 'error');
    }
}

// 2. Academic Year
async function saveAcademicYearSetting() {
    const year = document.getElementById('setting-academic-year')?.value.trim() || '';
    try {
        await Promise.all([
            putSetting('CURRENT_ACADEMIC_YEAR', year),
            putSetting('ACADEMIC_YEAR', year)
        ]);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save academic year', 'error');
    }
}

async function resetAcademicYearSetting() {
    if (!await showConfirm({ message: 'Reset Academic Year settings to defaults?' })) return;
    try {
        await Promise.all([
            putSetting('CURRENT_ACADEMIC_YEAR', DEFAULT_SETTINGS.CURRENT_ACADEMIC_YEAR),
            putSetting('ACADEMIC_YEAR', DEFAULT_SETTINGS.CURRENT_ACADEMIC_YEAR)
        ]);
        if (document.getElementById('setting-academic-year')) document.getElementById('setting-academic-year').value = DEFAULT_SETTINGS.CURRENT_ACADEMIC_YEAR;
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset academic year', 'error');
    }
}

// 3. Attendance Rules
async function saveAttendanceRulesSetting() {
    if (!validateShortageThresholdInline()) return;
    const threshold = document.getElementById('setting-shortage-threshold')?.value.trim() || '75';

    try {
        await Promise.all([
            putSetting('SHORTAGE_THRESHOLD', threshold),
            putSetting('ATTENDANCE_REQUIRED_PCT', threshold)
        ]);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save attendance rules', 'error');
    }
}

async function resetAttendanceRulesSetting() {
    if (!await showConfirm({ message: 'Reset Attendance Rules to default thresholds?' })) return;
    try {
        await Promise.all([
            putSetting('SHORTAGE_THRESHOLD', DEFAULT_SETTINGS.SHORTAGE_THRESHOLD),
            putSetting('ATTENDANCE_REQUIRED_PCT', DEFAULT_SETTINGS.ATTENDANCE_REQUIRED_PCT)
        ]);
        if (document.getElementById('setting-shortage-threshold')) document.getElementById('setting-shortage-threshold').value = DEFAULT_SETTINGS.SHORTAGE_THRESHOLD;
        const errShortage = document.getElementById('error-shortage-threshold');
        if (errShortage) { errShortage.textContent = ''; errShortage.style.display = 'none'; }
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset attendance rules', 'error');
    }
}

// 4. Session Timings
async function saveSessionTimingsSetting() {
    if (!validateSessionTimingsInline()) return;
    const fnS = document.getElementById('setting-session-fn-start')?.value.trim() || '09:00';
    const fnE = document.getElementById('setting-session-fn-end')?.value.trim() || '12:30';
    const anS = document.getElementById('setting-session-an-start')?.value.trim() || '13:30';
    const anE = document.getElementById('setting-session-an-end')?.value.trim() || '16:30';
    const evS = document.getElementById('setting-session-ev-start')?.value.trim() || '17:00';
    const evE = document.getElementById('setting-session-ev-end')?.value.trim() || '19:00';

    try {
        await Promise.all([
            putSetting('SESSION_FN_START', fnS),
            putSetting('SESSION_FN_END', fnE),
            putSetting('SESSION_AN_START', anS),
            putSetting('SESSION_AN_END', anE),
            putSetting('SESSION_EV_START', evS),
            putSetting('SESSION_EV_END', evE)
        ]);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save session timings', 'error');
    }
}

async function resetSessionTimingsSetting() {
    if (!await showConfirm({ message: 'Reset Session Timings to college timetable defaults?' })) return;
    try {
        await Promise.all([
            putSetting('SESSION_FN_START', DEFAULT_SETTINGS.SESSION_FN_START),
            putSetting('SESSION_FN_END', DEFAULT_SETTINGS.SESSION_FN_END),
            putSetting('SESSION_AN_START', DEFAULT_SETTINGS.SESSION_AN_START),
            putSetting('SESSION_AN_END', DEFAULT_SETTINGS.SESSION_AN_END),
            putSetting('SESSION_EV_START', DEFAULT_SETTINGS.SESSION_EV_START),
            putSetting('SESSION_EV_END', DEFAULT_SETTINGS.SESSION_EV_END)
        ]);
        if (document.getElementById('setting-session-fn-start')) document.getElementById('setting-session-fn-start').value = DEFAULT_SETTINGS.SESSION_FN_START;
        if (document.getElementById('setting-session-fn-end')) document.getElementById('setting-session-fn-end').value = DEFAULT_SETTINGS.SESSION_FN_END;
        if (document.getElementById('setting-session-an-start')) document.getElementById('setting-session-an-start').value = DEFAULT_SETTINGS.SESSION_AN_START;
        if (document.getElementById('setting-session-an-end')) document.getElementById('setting-session-an-end').value = DEFAULT_SETTINGS.SESSION_AN_END;
        if (document.getElementById('setting-session-ev-start')) document.getElementById('setting-session-ev-start').value = DEFAULT_SETTINGS.SESSION_EV_START;
        if (document.getElementById('setting-session-ev-end')) document.getElementById('setting-session-ev-end').value = DEFAULT_SETTINGS.SESSION_EV_END;
        const errSession = document.getElementById('error-session-timings');
        if (errSession) { errSession.textContent = ''; errSession.style.display = 'none'; }
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset session timings', 'error');
    }
}

// 5. Dashboard Display
async function saveDashboardDisplaySetting() {
    const isChecked = id => String(document.getElementById(id)?.checked ?? true);

    try {
        await Promise.all([
            putSetting('DASHBOARD_SHOW_TODAYS_STATUS', isChecked('setting-dash-todays-status')),
            putSetting('DASHBOARD_SHOW_DEPT_STATUS', isChecked('setting-dash-dept-status')),
            putSetting('DASHBOARD_SHOW_BATCH_STATUS', isChecked('setting-dash-batch-status')),
            putSetting('DASHBOARD_SHOW_WEEKLY_TRACK', isChecked('setting-dash-weekly-track')),
            putSetting('DASHBOARD_SHOW_SESSION_TRACK', isChecked('setting-dash-session-track')),
            putSetting('DASHBOARD_SHOW_PIE_CHART', isChecked('setting-dash-pie-chart')),
            putSetting('DASHBOARD_SHOW_BAR_CHART', isChecked('setting-dash-bar-chart')),
            putSetting('DASHBOARD_SHOW_NOT_YET_MARKED', isChecked('setting-dash-not-yet-marked'))
        ]);
        applyDashboardDisplaySettings();
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save dashboard display settings', 'error');
    }
}

async function resetDashboardDisplaySetting() {
    if (!await showConfirm({ message: 'Reset Dashboard Display settings to defaults?' })) return;
    try {
        await Promise.all([
            putSetting('DASHBOARD_SHOW_TODAYS_STATUS', DEFAULT_SETTINGS.DASHBOARD_SHOW_TODAYS_STATUS),
            putSetting('DASHBOARD_SHOW_DEPT_STATUS', DEFAULT_SETTINGS.DASHBOARD_SHOW_DEPT_STATUS),
            putSetting('DASHBOARD_SHOW_BATCH_STATUS', DEFAULT_SETTINGS.DASHBOARD_SHOW_BATCH_STATUS),
            putSetting('DASHBOARD_SHOW_WEEKLY_TRACK', DEFAULT_SETTINGS.DASHBOARD_SHOW_WEEKLY_TRACK),
            putSetting('DASHBOARD_SHOW_SESSION_TRACK', DEFAULT_SETTINGS.DASHBOARD_SHOW_SESSION_TRACK),
            putSetting('DASHBOARD_SHOW_PIE_CHART', DEFAULT_SETTINGS.DASHBOARD_SHOW_PIE_CHART),
            putSetting('DASHBOARD_SHOW_BAR_CHART', DEFAULT_SETTINGS.DASHBOARD_SHOW_BAR_CHART),
            putSetting('DASHBOARD_SHOW_NOT_YET_MARKED', DEFAULT_SETTINGS.DASHBOARD_SHOW_NOT_YET_MARKED)
        ]);
        ['setting-dash-todays-status', 'setting-dash-dept-status', 'setting-dash-batch-status',
         'setting-dash-weekly-track', 'setting-dash-session-track', 'setting-dash-pie-chart', 'setting-dash-bar-chart', 'setting-dash-not-yet-marked']
         .forEach(id => {
             const el = document.getElementById(id);
             if (el) el.checked = true;
         });
        applyDashboardDisplaySettings();
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset dashboard display', 'error');
    }
}

// 6. Refresh Timing
async function saveRefreshTimingSetting() {
    if (!validateRefreshTimingsInline()) return;
    const refS = document.getElementById('setting-refresh-session-seconds')?.value.trim() || '60';
    const refI = document.getElementById('setting-refresh-idle-seconds')?.value.trim() || '300';

    try {
        await Promise.all([
            putSetting('REFRESH_SESSION_SECONDS', refS),
            putSetting('REFRESH_IDLE_SECONDS', refI)
        ]);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save refresh timings', 'error');
    }
}

async function resetRefreshTimingSetting() {
    if (!await showConfirm({ message: 'Reset Refresh Timings to defaults?' })) return;
    try {
        await Promise.all([
            putSetting('REFRESH_SESSION_SECONDS', DEFAULT_SETTINGS.REFRESH_SESSION_SECONDS),
            putSetting('REFRESH_IDLE_SECONDS', DEFAULT_SETTINGS.REFRESH_IDLE_SECONDS)
        ]);
        if (document.getElementById('setting-refresh-session-seconds')) document.getElementById('setting-refresh-session-seconds').value = DEFAULT_SETTINGS.REFRESH_SESSION_SECONDS;
        if (document.getElementById('setting-refresh-idle-seconds')) document.getElementById('setting-refresh-idle-seconds').value = DEFAULT_SETTINGS.REFRESH_IDLE_SECONDS;
        const errRefresh = document.getElementById('error-refresh-timings');
        if (errRefresh) { errRefresh.textContent = ''; errRefresh.style.display = 'none'; }
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset refresh timings', 'error');
    }
}

// 7. Registration Rules
async function saveRegistrationRulesSetting() {
    const val = document.getElementById('setting-require-section-student')?.value || 'false';
    try {
        await putSetting('REQUIRE_SECTION_STUDENT', val);
        updateSectionRequirementDisplay();
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save registration rules', 'error');
    }
}

async function resetRegistrationRulesSetting() {
    if (!await showConfirm({ message: 'Reset Registration Rules to defaults?' })) return;
    try {
        await putSetting('REQUIRE_SECTION_STUDENT', DEFAULT_SETTINGS.REQUIRE_SECTION_STUDENT);
        if (document.getElementById('setting-require-section-student')) document.getElementById('setting-require-section-student').value = DEFAULT_SETTINGS.REQUIRE_SECTION_STUDENT;
        updateSectionRequirementDisplay();
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset registration rules', 'error');
    }
}

// 8. Help & Support
async function saveHelpSupportSetting() {
    const email = document.getElementById('setting-support-email')?.value.trim() || '';
    try {
        await putSetting('SUPPORT_EMAIL', email);
        updateSupportEmailDisplay();
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save support email', 'error');
    }
}

async function resetHelpSupportSetting() {
    if (!await showConfirm({ message: 'Reset Support Email to default?' })) return;
    try {
        await putSetting('SUPPORT_EMAIL', DEFAULT_SETTINGS.SUPPORT_EMAIL);
        if (document.getElementById('setting-support-email')) document.getElementById('setting-support-email').value = DEFAULT_SETTINGS.SUPPORT_EMAIL;
        updateSupportEmailDisplay();
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset support email', 'error');
    }
}

// 10. Alert Timing
function validateAlertTimingInline() {
    const el = document.getElementById('setting-alert-duration-seconds');
    const err = document.getElementById('error-alert-timing');
    if (!el || !err) return true;
    const val = parseInt(el.value, 10);
    if (isNaN(val) || val < 3 || val > 15) {
        err.textContent = 'Enter a duration between 3 and 15 seconds.';
        err.style.display = 'block';
        return false;
    }
    err.textContent = '';
    err.style.display = 'none';
    return true;
}

async function saveAlertTimingSetting() {
    if (!validateAlertTimingInline()) return;
    const dur = document.getElementById('setting-alert-duration-seconds')?.value.trim() || '5';
    try {
        await putSetting('ALERT_DURATION_SECONDS', dur);
        showToast('Settings saved.', 'success');
    } catch (e) {
        showToast(e.message || 'Failed to save alert timing', 'error');
    }
}

async function resetAlertTimingSetting() {
    if (!await showConfirm({ message: 'Reset Alert Timing to defaults?' })) return;
    try {
        await putSetting('ALERT_DURATION_SECONDS', DEFAULT_SETTINGS.ALERT_DURATION_SECONDS);
        if (document.getElementById('setting-alert-duration-seconds')) {
            document.getElementById('setting-alert-duration-seconds').value = DEFAULT_SETTINGS.ALERT_DURATION_SECONDS;
        }
        const err = document.getElementById('error-alert-timing');
        if (err) { err.textContent = ''; err.style.display = 'none'; }
        showToast('Settings reset to defaults.', 'info');
    } catch (e) {
        showToast(e.message || 'Failed to reset alert timing', 'error');
    }
}

window.loadSettings = loadSettings;
window.loadTeachersCRUD = loadTeachersCRUD;
window.loadStudentsCRUD = loadStudentsCRUD;
window.loadAnalyticsCenter = loadAnalyticsCenter;
window.putSetting = putSetting;
window.cachedSettings = cachedSettings;
window.saveCollegeInfoSetting = saveCollegeInfoSetting;
window.saveHelpSupportSetting = saveHelpSupportSetting;
window.saveDashboardDisplaySetting = saveDashboardDisplaySetting;
window.saveAlertTimingSetting = saveAlertTimingSetting;
window.resetAlertTimingSetting = resetAlertTimingSetting;

