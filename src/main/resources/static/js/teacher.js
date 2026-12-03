import api from './api.js';
import { verifyRoleAccess, logoutUser, getCurrentUser } from './auth.js';
import { showAlert, showConfirm } from './ui/alerts.js';
import { escapeHTML, populateSelect } from './utils.js';

// Application State
let currentTeacher = null;
let assignedSections = [];
let gridStudents = []; // [{ student, currentStatus, initialStatus, isDirty }]
let currentSessionData = {
    currentTime: '',
    activeSession: null,
    sessionCards: [],
    sessions: {}
};
let isTeacherSectionless = false;
let searchDebounceTimer = null;
let autoRefreshTimer = null;
let clockTimer = null;

// Initialize Teacher Portal
export function initTeacherPortal() {
    if (!verifyRoleAccess(['ADMIN', 'TEACHER'])) return;

    // Set user display
    const user = getCurrentUser();
    const userDisplay = document.getElementById('user-info-display');
    if (userDisplay && user) {
        userDisplay.textContent = user.fullName || user.username || 'Teacher';
    }
    // Fetch real profile from server to guarantee full name
    api.get('/auth/me').then(res => {
        if (res && res.data && (res.data.name || res.data.fullName)) {
            const userDisplay = document.getElementById('user-info-display');
            if (userDisplay) {
                userDisplay.textContent = res.data.name || res.data.fullName;
            }
        }
    }).catch(() => {});

    // Default dates to today
    const todayStr = new Date().toISOString().split('T')[0];
    const filterDate = document.getElementById('filter-date');
    if (filterDate) filterDate.value = todayStr;
    const exportDate = document.getElementById('export-date');
    if (exportDate) exportDate.value = todayStr;

    // Setup navigation
    setupNavigation();

    // Setup event listeners
    setupEventListeners();

    // Start clock and session polling
    initClock();

    // Load initial data
    loadInitialData();
}

// 2. & 3. Navigation with showView(name)
function setupNavigation() {
    // Listen for hash change
    window.addEventListener('hashchange', () => {
        const hash = window.location.hash.replace('#', '').trim();
        showView(hash || 'dashboard');
    });

    // Sidebar link clicks
    const menuLinks = document.querySelectorAll('#sidebar-menu a');
    menuLinks.forEach(link => {
        link.addEventListener('click', (e) => {
            const href = link.getAttribute('href');
            if (href === '#logout') {
                e.preventDefault();
                logoutUser();
                return;
            }
            const viewName = href.replace('#', '').trim();
            showView(viewName);
        });
    });

    const logoutBtn = document.getElementById('btn-logout');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', () => logoutUser());
    }

    // Initial view from hash
    const initialHash = window.location.hash.replace('#', '').trim();
    showView(initialHash || 'dashboard');
}

export function showView(viewName) {
    if (!viewName || viewName === 'logout') {
        logoutUser();
        return;
    }

    // Update active class on sidebar
    const menuLinks = document.querySelectorAll('#sidebar-menu a');
    menuLinks.forEach(link => {
        const href = link.getAttribute('href').replace('#', '').trim();
        if (href === viewName) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });

    // Update URL hash without re-triggering loop
    if (window.location.hash !== `#${viewName}`) {
        window.history.pushState(null, '', `#${viewName}`);
    }

    // Map viewName to DOM panels
    const panels = document.querySelectorAll('.view-panel');
    panels.forEach(p => p.style.display = 'none');

    const attendanceContainer = document.getElementById('attendance-main-container');

    if (viewName === 'dashboard') {
        const panel = document.getElementById('view-dashboard');
        if (panel) {
            panel.style.display = 'block';
            if (attendanceContainer && attendanceContainer.parentElement !== panel) {
                panel.appendChild(attendanceContainer);
            }
        }
    } else if (viewName === 'mark-attendance') {
        const panel = document.getElementById('view-mark-attendance');
        if (panel) {
            panel.style.display = 'block';
            if (attendanceContainer && attendanceContainer.parentElement !== panel) {
                panel.appendChild(attendanceContainer);
            }
        }
    } else if (viewName === 'my-classes') {
        const panel = document.getElementById('view-my-classes');
        if (panel) {
            panel.style.display = 'block';
            loadMyClasses();
        }
    } else {
        const targetId = `view-${viewName}`;
        const targetPanel = document.getElementById(targetId);
        if (targetPanel) {
            targetPanel.style.display = 'block';
        } else {
            // View with no content yet shows a "Coming soon" card, never a blank page
            const fallback = document.getElementById('view-dashboard');
            if (fallback) fallback.style.display = 'block';
        }
    }
}

// 5. My Classes View Loader
async function loadMyClasses() {
    const tableCard = document.getElementById('my-classes-table-card');
    const emptyCard = document.getElementById('my-classes-empty');
    const tbody = document.getElementById('my-classes-body');
    if (!tbody) return;

    tbody.innerHTML = `<tr><td colspan="7" style="text-align: center; padding: 30px; color: #64748B;">Loading classes...</td></tr>`;

    try {
        const res = await api.get('/teacher/my-classes');
        const classes = res.data || [];

        if (classes.length === 0) {
            if (tableCard) tableCard.style.display = 'none';
            if (emptyCard) emptyCard.style.display = 'block';
            return;
        }

        if (tableCard) tableCard.style.display = 'block';
        if (emptyCard) emptyCard.style.display = 'none';

        tbody.innerHTML = classes.map(c => `
            <tr>
                <td style="font-weight: 600; color: #1E3A5F;">${escapeHTML(c.departmentName || '-')}</td>
                <td style="font-weight: 600;">${escapeHTML(c.sectionName || '-')}</td>
                <td>${escapeHTML(c.batches || '-')}</td>
                <td style="text-align: center; font-weight: 600;">${c.studentsCount || 0}</td>
                <td style="text-align: center; color: #2E7D32; font-weight: 700;">${c.markedToday || 0}</td>
                <td style="text-align: center; color: #B26A00; font-weight: 700;">${c.unmarkedToday || 0}</td>
                <td style="text-align: center;">
                    <button type="button" class="btn btn-sm btn-open-class" data-section-id="${c.sectionId}" data-dept-id="${c.departmentId}" style="background-color: #1E3A5F; color: #FFFFFF; border: none; padding: 4px 12px; border-radius: 3px; font-size: 12px; font-weight: 600; cursor: pointer;">
                        Open
                    </button>
                </td>
            </tr>
        `).join('');

        // Wire Open buttons
        tbody.querySelectorAll('.btn-open-class').forEach(btn => {
            btn.addEventListener('click', () => {
                const secId = btn.getAttribute('data-section-id');
                const deptId = btn.getAttribute('data-dept-id');

                // Switch to Mark Attendance view
                showView('mark-attendance');

                // Pre-filter section and department
                const deptSelect = document.getElementById('filter-dept');
                const secSelect = document.getElementById('filter-section');

                if (deptSelect && deptId) deptSelect.value = deptId;
                if (secSelect && secId) {
                    secSelect.value = secId;
                    loadAttendanceGrid(true);
                    loadAttendanceSummary();
                }
            });
        });

    } catch (err) {
        console.error('Error loading my classes:', err);
        tbody.innerHTML = `<tr><td colspan="7" style="text-align: center; padding: 30px; color: #C62828;">Failed to load classes.</td></tr>`;
    }
}

// 4. Session Cards & Clock
function initClock() {
    const timeDisplay = document.getElementById('current-time-display');
    function tick() {
        const now = new Date();
        if (timeDisplay) {
            timeDisplay.textContent = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false });
        }
    }
    tick();
    if (!clockTimer) {
        clockTimer = setInterval(tick, 1000);
    }

    // Polling every 30 seconds for session status
    if (!autoRefreshTimer) {
        autoRefreshTimer = setInterval(() => {
            fetchCurrentSessionDetails().then(() => {
                updateSaveGateStatus();
                loadAttendanceSummary();
            }).catch(() => {});
        }, 30000);
    }
}

async function fetchCurrentSessionDetails() {
    try {
        const res = await api.get('/teacher/session/current');
        if (res && res.data) {
            currentSessionData = res.data;
            renderSessionCards(currentSessionData.sessionCards || []);

            // Set session filter to the open session if user hasn't explicitly chosen one
            const sessionSelect = document.getElementById('filter-session');
            if (sessionSelect && currentSessionData.activeSession) {
                if (!sessionSelect.value) {
                    sessionSelect.value = currentSessionData.activeSession;
                }
            }
            updateSaveGateStatus();
        }
    } catch (e) {
        console.error('Failed to fetch session timings:', e);
    }
}

function renderSessionCards(sessionCards) {
    const container = document.getElementById('session-cards-container');
    if (!container) return;

    if (!sessionCards || sessionCards.length === 0) {
        container.innerHTML = '';
        return;
    }

    container.innerHTML = sessionCards.map(sc => {
        const isOpen = sc.status === 'OPEN';
        const isNotStarted = sc.status === 'NOT_STARTED';
        const badgeBg = isOpen ? '#16A34A' : '#E2E8F0';
        const badgeColor = isOpen ? '#FFFFFF' : '#475569';
        const cardBorder = isOpen ? '#16A34A' : '#CCCCCC';
        const cardBg = isOpen ? '#F0FDF4' : '#FFFFFF';
        const statusText = isOpen ? 'OPEN' : (isNotStarted ? 'NOT STARTED' : 'CLOSED');

        return `
            <div class="session-card" id="card-${escapeHTML(sc.code)}" style="background: ${cardBg}; border: 1px solid ${cardBorder}; border-radius: 4px; padding: 14px 18px; display: flex; flex-direction: column; justify-content: space-between;">
                <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px;">
                    <div>
                        <h4 style="margin: 0 0 4px 0; font-size: 15px; color: #1E3A5F; font-weight: 700;">${escapeHTML(sc.name)}</h4>
                        <span style="font-size: 13px; color: #64748B;">${escapeHTML(sc.startTime)} – ${escapeHTML(sc.endTime)}</span>
                    </div>
                    <span class="badge" style="background: #D9E6F2; color: #1E3A5F; font-weight: 700; padding: 2px 8px; border-radius: 3px; font-size: 12px;">${escapeHTML(sc.code)}</span>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 8px;">
                    <span style="font-size: 12px; font-weight: 600; color: ${isOpen ? '#16A34A' : '#64748B'};">
                        ${isOpen ? '● Marking window open' : (isNotStarted ? '○ Opens at ' + escapeHTML(sc.startTime) : '✕ Closed at ' + escapeHTML(sc.endTime))}
                    </span>
                    <span class="badge" style="background: ${badgeBg}; color: ${badgeColor}; font-weight: 700; padding: 4px 10px; border-radius: 3px; font-size: 11px;">${statusText}</span>
                </div>
            </div>
        `;
    }).join('');
}

// 11. Save Gate
function updateSaveGateStatus() {
    const saveBtn = document.getElementById('btn-save-attendance');
    const reasonSpan = document.getElementById('save-blocked-reason');
    if (!saveBtn) return;

    if (isTeacherSectionless) {
        saveBtn.style.display = 'none';
        if (reasonSpan) reasonSpan.style.display = 'none';
        return;
    }
    saveBtn.style.display = 'inline-block';

    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;

    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = sessionCard && sessionCard.status === 'OPEN';

    if (isOpen) {
        if (!gridStudents || gridStudents.length === 0) {
            saveBtn.disabled = true;
            saveBtn.style.opacity = '0.6';
            saveBtn.style.cursor = 'not-allowed';
            if (reasonSpan) {
                reasonSpan.style.display = 'none';
                reasonSpan.textContent = '';
            }
            return;
        }
        saveBtn.disabled = false;
        saveBtn.style.opacity = '1';
        saveBtn.style.cursor = 'pointer';
        if (reasonSpan) {
            reasonSpan.style.display = 'none';
            reasonSpan.textContent = '';
        }
    } else {
        saveBtn.disabled = true;
        saveBtn.style.opacity = '0.6';
        saveBtn.style.cursor = 'not-allowed';

        if (reasonSpan) {
            if (sessionCard) {
                // Exact A7 wording
                reasonSpan.textContent = `${sessionCard.code} is closed. Saving is allowed from ${sessionCard.startTime} to ${sessionCard.endTime}.`;
            } else {
                reasonSpan.textContent = `${selectedSession || 'FN'} is closed. Saving is allowed from 09:00 to 12:30.`;
            }
            reasonSpan.style.display = 'inline-block';
        }
    }
}

// 0.2, 5. Filters & Data Loading
async function loadInitialData() {
    try {
        await fetchCurrentSessionDetails();

        // 1. Fetch Teacher's assigned sections
        const sectionsRes = await api.get('/teacher/sections');
        assignedSections = sectionsRes.data || [];

        const sectionSelect = document.getElementById('filter-section');
        if (assignedSections.length === 0) {
            isTeacherSectionless = true;
            if (sectionSelect) {
                sectionSelect.innerHTML = '<option value="">No sections assigned</option>';
                sectionSelect.disabled = true;
            }
            // Show inline panel I2
            showInlinePanel("No sections are assigned to your account. Ask the admin to assign sections.", false);
            updateSaveGateStatus();
            return;
        }

        isTeacherSectionless = false;
        if (sectionSelect) {
            sectionSelect.disabled = false;
            let optionsHtml = '<option value="">All</option>';
            assignedSections.forEach(sec => {
                const deptCode = sec.department ? sec.department.code : '';
                optionsHtml += `<option value="${sec.id}">${escapeHTML(sec.sectionName)} ${deptCode ? `(${escapeHTML(deptCode)})` : ''}</option>`;
            });
            sectionSelect.innerHTML = optionsHtml;
        }

        // 2. Fetch Departments and Batches for dropdowns
        const [deptsRes, batchRes] = await Promise.all([
            api.get('/admin/departments').catch(() => ({ data: [] })),
            api.get('/admin/batches').catch(() => ({ data: [] }))
        ]);

        const depts = (deptsRes.data || []).filter(d => d.active);
        const deptSelect = document.getElementById('filter-dept');
        if (deptSelect) {
            populateSelect(deptSelect, depts, { placeholder: 'All' });
        }
        const exportDept = document.getElementById('export-dept');
        if (exportDept) {
            exportDept.disabled = false;
            populateSelect(exportDept, depts, { placeholder: 'All Departments' });
        }

        const batches = (batchRes.data || []).filter(b => b.active);
        const batchSelect = document.getElementById('filter-batch');
        if (batchSelect) {
            populateSelect(batchSelect, batches, { placeholder: 'All' });
        }

        // 3. Load grid & summary
        await loadAttendanceGrid(false);
        await loadAttendanceSummary();
    } catch (e) {
        console.error('Error during initial teacher portal setup:', e);
    }
}

function showInlinePanel(message, showRetry = false) {
    const inlinePanel = document.getElementById('grid-inline-panel');
    const inlineMsg = document.getElementById('grid-inline-message');
    const retryBtn = document.getElementById('btn-grid-retry');
    const tableContainer = document.getElementById('grid-table-container');

    if (inlinePanel && inlineMsg) {
        inlineMsg.textContent = message;
        inlinePanel.style.display = 'block';
        if (retryBtn) retryBtn.style.display = showRetry ? 'inline-block' : 'none';
    }
    if (tableContainer) {
        tableContainer.style.display = 'none';
    }
}

function hideInlinePanel() {
    const inlinePanel = document.getElementById('grid-inline-panel');
    const tableContainer = document.getElementById('grid-table-container');
    if (inlinePanel) inlinePanel.style.display = 'none';
    if (tableContainer) tableContainer.style.display = 'block';
}

// Event Listeners setup
function setupEventListeners() {
    // Date change
    const dateInput = document.getElementById('filter-date');
    if (dateInput) {
        dateInput.addEventListener('change', () => {
            const val = dateInput.value;
            const errEl = document.getElementById('filter-date-error');
            if (!val) {
                if (errEl) errEl.style.display = 'block'; // I1: Choose a date.
                return;
            } else {
                if (errEl) errEl.style.display = 'none';
            }
            loadAttendanceGrid(true);
            loadAttendanceSummary();
        });
    }

    // Filter dropdowns
    ['filter-dept', 'filter-section', 'filter-batch', 'filter-year', 'filter-session', 'filter-status'].forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener('change', () => {
                if (id === 'filter-status') {
                    renderGrid();
                    return;
                }
                if (id === 'filter-session') {
                    updateSaveGateStatus();
                    const selectedSession = el.value;
                    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
                    if (sessionCard && sessionCard.status !== 'OPEN') {
                        // A6 Session closed, viewing allowed (info)
                        showAlert(`${sessionCard.code} is closed. You can view this list but cannot mark it.`, 'info');
                    }
                }
                loadAttendanceGrid(true);
                loadAttendanceSummary();
            });
        }
    });

    // Search input (300ms debounce)
    const searchInput = document.getElementById('filter-search');
    if (searchInput) {
        searchInput.addEventListener('input', () => {
            clearTimeout(searchDebounceTimer);
            searchDebounceTimer = setTimeout(() => {
                loadAttendanceGrid(true);
                loadAttendanceSummary();
            }, 300);
        });
    }

    // Mark All Present
    const markAllPresentBtn = document.getElementById('btn-mark-all-present');
    if (markAllPresentBtn) {
        markAllPresentBtn.addEventListener('click', handleMarkAllPresent);
    }

    // Save Attendance
    const saveAttendanceBtn = document.getElementById('btn-save-attendance');
    if (saveAttendanceBtn) {
        saveAttendanceBtn.addEventListener('click', handleSaveAttendance);
    }

    // Retry button in inline panel
    const retryBtn = document.getElementById('btn-grid-retry');
    if (retryBtn) {
        retryBtn.addEventListener('click', () => {
            loadAttendanceGrid(true);
            loadAttendanceSummary();
        });
    }

    // Reports export
    const exportBtn = document.getElementById('btn-export-pdf');
    if (exportBtn) {
        exportBtn.addEventListener('click', () => window.print());
    }
}

// 5., 7., 8. Loading the Attendance Grid
async function loadAttendanceGrid(userAction = false) {
    if (isTeacherSectionless) {
        showInlinePanel("No sections are assigned to your account. Ask the admin to assign sections.", false);
        return;
    }

    const dateVal = document.getElementById('filter-date')?.value;
    const dateErr = document.getElementById('filter-date-error');
    if (!dateVal) {
        if (dateErr) dateErr.style.display = 'block';
        return;
    } else {
        if (dateErr) dateErr.style.display = 'none';
    }

    const deptId = document.getElementById('filter-dept')?.value;
    const sectionId = document.getElementById('filter-section')?.value;
    const batchId = document.getElementById('filter-batch')?.value;
    const year = document.getElementById('filter-year')?.value;
    const session = document.getElementById('filter-session')?.value;
    const markStatus = document.getElementById('filter-status')?.value || 'ALL';
    const query = document.getElementById('filter-search')?.value?.trim();

    const tbody = document.getElementById('student-grid-body');
    if (tbody) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; padding: 30px; color: #64748B;">Loading students...</td></tr>`;
    }

    try {
        let params = new URLSearchParams();
        if (dateVal) params.append('date', dateVal);
        if (session) params.append('session', session);
        if (deptId) params.append('departmentId', deptId);
        if (sectionId) params.append('sectionId', sectionId);
        if (batchId) params.append('batchId', batchId);
        if (year) params.append('year', year);
        if (markStatus) params.append('markStatus', markStatus);
        if (query) params.append('query', query);

        const res = await api.get(`/teacher/students/grid?${params.toString()}`);
        const students = res.data || [];

        if (students.length === 0) {
            if (query) {
                // I3: Search with no result
                showInlinePanel("No students match this search.", false);
            } else {
                // I4: Filter with no result
                showInlinePanel("No students in this filter.", false);
            }
            gridStudents = [];
            renderGrid();
            return;
        }

        hideInlinePanel();

        // 8.1 No fallback to 'P'! Unmarked students have status: null
        gridStudents = students.map(s => {
            const rawStatus = s.status || null; // null if unmarked
            return {
                student: s,
                initialStatus: rawStatus,
                currentStatus: rawStatus,
                isDirty: false
            };
        });

        renderGrid();
    } catch (e) {
        console.error('Failed to load students:', e);
        // A4: Could not load the list
        if (userAction) {
            showAlert("Could not load students. Check the server and try again.", "error");
        }
        showInlinePanel("Could not load students. Check the server and try again.", true);
    }
}

// 6. Counter Bar & Summary from Server
async function loadAttendanceSummary() {
    if (isTeacherSectionless) {
        updateCounterDisplay(0, 0, 0, 0);
        return;
    }

    const dateVal = document.getElementById('filter-date')?.value;
    const deptId = document.getElementById('filter-dept')?.value;
    const sectionId = document.getElementById('filter-section')?.value;
    const batchId = document.getElementById('filter-batch')?.value;
    const year = document.getElementById('filter-year')?.value;
    const session = document.getElementById('filter-session')?.value;
    const query = document.getElementById('filter-search')?.value?.trim();

    try {
        let params = new URLSearchParams();
        if (dateVal) params.append('date', dateVal);
        if (session) params.append('session', session);
        if (deptId) params.append('departmentId', deptId);
        if (sectionId) params.append('sectionId', sectionId);
        if (batchId) params.append('batchId', batchId);
        if (year) params.append('year', year);
        if (query) params.append('query', query);

        const res = await api.get(`/teacher/attendance/summary?${params.toString()}`);
        const summary = res.data || { total: 0, present: 0, absent: 0, onDuty: 0, unmarked: 0 };

        updateCounterDisplay(summary.total, summary.present, summary.absent, summary.unmarked);

        // 5.4 Update Unmarked filter option with count
        const unmarkedOption = document.getElementById('opt-status-unmarked');
        if (unmarkedOption) {
            unmarkedOption.textContent = `Unmarked (${summary.unmarked})`;
        }

        // EV session hidden students notice
        const evNotice = document.getElementById('ev-hidden-notice');
        if (evNotice) {
            if (session === 'EV' && summary.hiddenEveningCount && summary.hiddenEveningCount > 0) {
                const count = summary.hiddenEveningCount;
                evNotice.textContent = `Hidden for evening session: ${count} student${count === 1 ? '' : 's'} with Evening Class set to No.`;
                evNotice.style.display = 'block';
            } else {
                evNotice.style.display = 'none';
            }
        }
    } catch (e) {
        console.warn('Failed to load attendance summary:', e);
    }
}

function updateCounterDisplay(total, present, absent, unmarked) {
    const countTotal = document.getElementById('count-total');
    const countPresent = document.getElementById('count-present');
    const countAbsent = document.getElementById('count-absent');
    const countUnmarked = document.getElementById('count-unmarked');

    if (countTotal) countTotal.textContent = total;
    if (countPresent) countPresent.textContent = present;
    if (countAbsent) countAbsent.textContent = absent;
    if (countUnmarked) countUnmarked.textContent = unmarked;
}

// Recalculate local counts dynamically as user marks rows
function recalculateLocalCounters() {
    let present = 0;
    let absent = 0;
    let unmarked = 0;

    gridStudents.forEach(item => {
        if (item.currentStatus === 'P' || item.currentStatus === 'OD') present++;
        else if (item.currentStatus === 'A') absent++;
        else unmarked++;
    });

    updateCounterDisplay(gridStudents.length, present, absent, unmarked);

    const unmarkedOption = document.getElementById('opt-status-unmarked');
    if (unmarkedOption) {
        unmarkedOption.textContent = `Unmarked (${unmarked})`;
    }
}

// 7. Render Student Grid
function renderGrid() {
    const tbody = document.getElementById('student-grid-body');
    if (!tbody) return;

    if (gridStudents.length === 0) {
        return;
    }

    const sessionSelect = document.getElementById('filter-session');
    const currentSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const filterStatus = (document.getElementById('filter-status')?.value || 'ALL').toUpperCase();

    const visibleItems = [];
    gridStudents.forEach((item, index) => {
        const status = item.currentStatus;
        if (filterStatus === 'UNMARKED' && status !== null) return;
        if (filterStatus === 'MARKED' && status === null) return;
        if (filterStatus === 'PRESENT' && status !== 'P') return;
        if (filterStatus === 'ABSENT' && status !== 'A') return;
        if ((filterStatus === 'OD' || filterStatus === 'ON_DUTY') && status !== 'OD') return;
        visibleItems.push({ item, index });
    });

    if (visibleItems.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align: center; padding: 30px; color: #64748B;">No students in this filter.</td></tr>`;
        return;
    }

    tbody.innerHTML = visibleItems.map(({ item, index }, displayIndex) => {
        const s = item.student;
        const status = item.currentStatus;
        const isMarked = status !== null;

        let rowClass = 'row-unmarked';
        if (status === 'P') rowClass = 'row-marked row-present';
        else if (status === 'A') rowClass = 'row-marked row-absent';
        else if (status === 'OD') rowClass = 'row-marked row-od';

        const isEvening = currentSession === 'EV';
        const isEveningExempt = isEvening && !s.eveningClassEnabled;

        let statusBtnHtml = '';
        if (isEveningExempt) {
            statusBtnHtml = `<span class="status-btn status-btn-exempt">Exempt</span>`;
        } else if (status === 'P') {
            statusBtnHtml = `<button type="button" class="status-btn status-btn-present" data-index="${index}">Present</button>`;
        } else if (status === 'A') {
            statusBtnHtml = `<button type="button" class="status-btn status-btn-absent" data-index="${index}">Absent</button>`;
        } else if (status === 'OD') {
            statusBtnHtml = `<button type="button" class="status-btn status-btn-od" data-index="${index}">On Duty</button>`;
        } else {
            statusBtnHtml = `<button type="button" class="status-btn status-btn-unmarked" data-index="${index}">Unmarked</button>`;
        }

        const markChip = isMarked
            ? `<span class="chip-marked">Marked</span>`
            : `<span class="chip-unmarked">Not marked</span>`;

        const markStateText = isMarked
            ? `<span style="color: #2E7D32; font-weight: 700;">Marked</span>`
            : `<span style="color: #B26A00; font-weight: 700;">Not marked</span>`;

        return `
            <tr class="grid-row ${rowClass}" tabindex="0" data-index="${index}">
                <td style="text-align: center; color: #64748B;">${displayIndex + 1}</td>
                <td style="font-family: monospace; font-weight: 600;">${escapeHTML(s.registerNumber)}</td>
                <td style="font-weight: 600; color: #1E3A5F;">
                    ${escapeHTML(s.name)}
                </td>
                <td>${escapeHTML(s.section || '-')}</td>
                <td style="text-align: center;">${statusBtnHtml}</td>
                <td style="text-align: center;">${markStateText}</td>
            </tr>
        `;
    }).join('');

    // Attach click and keyboard listeners for rows and buttons
    const rows = tbody.querySelectorAll('.grid-row');
    rows.forEach(row => {
        const index = parseInt(row.getAttribute('data-index'), 10);

        row.addEventListener('click', (e) => {
            cycleStudentStatus(index);
        });

        row.addEventListener('keydown', (e) => {
            if (e.key === ' ' || e.key === 'Enter') {
                e.preventDefault();
                cycleStudentStatus(index);
            } else if (e.key === 'ArrowDown') {
                e.preventDefault();
                const nextRow = rows[index + 1];
                if (nextRow) nextRow.focus();
            } else if (e.key === 'ArrowUp') {
                e.preventDefault();
                const prevRow = rows[index - 1];
                if (prevRow) prevRow.focus();
            }
        });
    });
}

// 8.2 Cycling Status: Unmarked → Present → Absent → On Duty → Unmarked
function cycleStudentStatus(index) {
    const item = gridStudents[index];
    if (!item) return;

    // Check if session is closed (Rule 10.4 & A5)
    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = sessionCard && sessionCard.status === 'OPEN';

    if (!isOpen) {
        // A5 Session closed, marking blocked (warning)
        let alertMsg = '';
        if (sessionCard) {
            if (sessionCard.status === 'NOT_STARTED') {
                alertMsg = `Marking for ${sessionCard.code} is closed. It opens at ${sessionCard.startTime}.`;
            } else {
                alertMsg = `Marking for ${sessionCard.code} closed at ${sessionCard.endTime}.`;
            }
        } else {
            alertMsg = `Marking for ${selectedSession || 'this session'} is closed.`;
        }
        showAlert(alertMsg, 'warning');
        return;
    }

    // Exempt check for Evening session
    if (selectedSession === 'EV' && !item.student.eveningClassEnabled) {
        showAlert("Student is not eligible for evening class.", "info");
        return;
    }

    // Cycle: null (Unmarked) -> P -> A -> OD -> null (Unmarked)
    const current = item.currentStatus;
    let nextStatus = 'P';
    if (current === null) {
        nextStatus = 'P';
    } else if (current === 'P') {
        nextStatus = 'A';
    } else if (current === 'A') {
        nextStatus = 'OD';
    } else if (current === 'OD') {
        nextStatus = null;
    }

    item.currentStatus = nextStatus;
    item.isDirty = true;

    // Update row DOM directly without full re-render to retain focus
    updateSingleRowDOM(index);
    recalculateLocalCounters();
}

function updateSingleRowDOM(index) {
    const tbody = document.getElementById('student-grid-body');
    if (!tbody) return;
    const row = tbody.querySelector(`tr[data-index="${index}"]`);
    if (!row) return;

    const item = gridStudents[index];
    const status = item.currentStatus;
    const isMarked = status !== null;

    let rowClass = 'row-unmarked';
    if (status === 'P') rowClass = 'row-marked row-present';
    else if (status === 'A') rowClass = 'row-marked row-absent';
    else if (status === 'OD') rowClass = 'row-marked row-od';

    row.className = `grid-row ${rowClass}`;

    // Update name cell (no chip next to name)
    const nameCell = row.cells[2];
    if (nameCell) {
        nameCell.textContent = item.student.name;
    }

    // Update status cell button
    const statusCell = row.cells[4];
    if (statusCell) {
        let btnHtml = '';
        if (status === 'P') btnHtml = `<button type="button" class="status-btn status-btn-present" data-index="${index}">Present</button>`;
        else if (status === 'A') btnHtml = `<button type="button" class="status-btn status-btn-absent" data-index="${index}">Absent</button>`;
        else if (status === 'OD') btnHtml = `<button type="button" class="status-btn status-btn-od" data-index="${index}">On Duty</button>`;
        else btnHtml = `<button type="button" class="status-btn status-btn-unmarked" data-index="${index}">Unmarked</button>`;
        statusCell.innerHTML = btnHtml;
    }

    // Update mark state cell
    const markStateCell = row.cells[5];
    if (markStateCell) {
        markStateCell.innerHTML = isMarked
            ? `<span style="color: #2E7D32; font-weight: 700;">Marked</span>`
            : `<span style="color: #B26A00; font-weight: 700;">Not marked</span>`;
    }
}

// 9. Mark All Present
async function handleMarkAllPresent() {
    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = sessionCard && sessionCard.status === 'OPEN';

    if (!isOpen) {
        let alertMsg = sessionCard && sessionCard.status === 'NOT_STARTED'
            ? `Marking for ${sessionCard.code} is closed. It opens at ${sessionCard.startTime}.`
            : `Marking for ${selectedSession || 'FN'} closed at ${sessionCard ? sessionCard.endTime : '12:30'}.`;
        showAlert(alertMsg, 'warning');
        return;
    }

    // 9.1 Affects only the rows visible under the current filters, and only rows that are currently unmarked
    const unmarkedIndices = [];
    gridStudents.forEach((item, index) => {
        if (item.currentStatus === null) {
            unmarkedIndices.push(index);
        }
    });

    if (unmarkedIndices.length === 0) {
        showAlert("Nothing to mark. All visible students already have a status.", "info");
        return;
    }

    // 9.2 Confirm dialog C1: "Mark 5 visible unmarked students as Present?"
    const confirmMessage = `Mark ${unmarkedIndices.length} visible unmarked students as Present?`;
    const confirmed = await showConfirm({
        message: confirmMessage,
        okText: "OK",
        cancelText: "Cancel"
    });

    if (!confirmed) return;

    unmarkedIndices.forEach(idx => {
        gridStudents[idx].currentStatus = 'P';
        gridStudents[idx].isDirty = true;
        updateSingleRowDOM(idx);
    });

    recalculateLocalCounters();
}

// 8.3 & 10. Save Attendance
async function handleSaveAttendance() {
    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = sessionCard && sessionCard.status === 'OPEN';

    // 11.1 Save gate check
    if (!isOpen) {
        const msg = sessionCard
            ? `${sessionCard.code} is closed. Saving is allowed from ${sessionCard.startTime} to ${sessionCard.endTime}.`
            : `${selectedSession || 'FN'} is closed. Saving is allowed from 09:00 to 12:30.`;
        showAlert(msg, 'error');
        return;
    }

    const dateVal = document.getElementById('filter-date')?.value;
    if (!dateVal) {
        const errEl = document.getElementById('filter-date-error');
        if (errEl) errEl.style.display = 'block';
        return;
    }

    // 8.3 Save sends only rows whose status the teacher set in this session, or existing records the teacher changed.
    // Unmarked rows that were never marked are never sent.
    // Rows that were previously marked and cycled to Unmarked are sent with status: null to delete record & log.
    const requests = [];
    let presentCount = 0;
    let absentCount = 0;
    let odCount = 0;
    let unmarkedCount = 0;

    gridStudents.forEach(item => {
        if (item.currentStatus === null) {
            unmarkedCount++;
            if (item.initialStatus !== null) {
                // Previously marked, now unmarking!
                requests.push({
                    studentId: item.student.id,
                    date: dateVal,
                    session: selectedSession,
                    status: null
                });
            }
        } else {
            if (item.currentStatus === 'P') presentCount++;
            else if (item.currentStatus === 'A') absentCount++;
            else if (item.currentStatus === 'OD') odCount++;

            // Only send if set or dirty
            if (item.currentStatus !== null) {
                requests.push({
                    studentId: item.student.id,
                    date: dateVal,
                    session: selectedSession,
                    status: item.currentStatus
                });
            }
        }
    });

    // 10. A8: Nothing to save
    if (requests.length === 0) {
        showAlert("Nothing to save. Mark at least one student.", "warning");
        return;
    }

    // 10. Confirm Dialog C2:
    // "Save 10 present, 1 absent, 0 on duty? 1 student stays unmarked."
    let confirmMsg = `Save ${presentCount} present, ${absentCount} absent, ${odCount} on duty?`;
    if (unmarkedCount > 0) {
        confirmMsg += ` ${unmarkedCount} student${unmarkedCount === 1 ? ' stays' : 's stay'} unmarked.`;
    }

    const confirmed = await showConfirm({
        message: confirmMsg,
        okText: "OK",
        cancelText: "Cancel"
    });

    if (!confirmed) return;

    const saveBtn = document.getElementById('btn-save-attendance');
    if (saveBtn) {
        saveBtn.disabled = true;
        saveBtn.textContent = 'Saving...';
    }

    try {
        const res = await api.post('/teacher/attendance/bulk', requests);
        const data = res.data || {};
        const savedCount = data.savedCount || 0;
        const totalSubmitted = data.totalSubmitted || requests.length;
        const rejected = data.rejected || [];

        const formattedDate = formatDisplayDate(dateVal);

        if (rejected.length > 0) {
            // A2: Partial save (warning)
            // "Saved 10 of 12. Not saved: 811323106013 (not in your sections)."
            const rejectedStr = rejected.map(r => `${r.registerNo} ${r.reason || ''}`.trim()).join(', ');
            const finalRejectedStr = rejectedStr.endsWith('.') ? rejectedStr : `${rejectedStr}.`;
            showAlert(`Saved ${savedCount} of ${totalSubmitted}. Not saved: ${finalRejectedStr}`, 'warning');
        } else {
            // A1: Save success (success)
            // "Saved 11 students for FN on 16 Oct 2026. 1 student is still unmarked."
            let successMsg = `Saved ${savedCount} student${savedCount === 1 ? '' : 's'} for ${selectedSession} on ${formattedDate}.`;
            if (unmarkedCount > 0) {
                successMsg += ` ${unmarkedCount} student${unmarkedCount === 1 ? ' is' : 's are'} still unmarked.`;
            }
            showAlert(successMsg, 'success');
        }

        // 8.5 After save, reload the grid from the server and show the new counts
        await loadAttendanceGrid(false);
        await loadAttendanceSummary();
    } catch (e) {
        console.error('Save attendance error:', e);
        // A3: Save failed (error)
        // Technical error logged to console only, user sees: "Attendance was not saved. Please try again."
        showAlert("Attendance was not saved. Please try again.", "error");
    } finally {
        if (saveBtn) {
            saveBtn.disabled = false;
            saveBtn.textContent = 'Save Attendance';
            updateSaveGateStatus();
        }
    }
}

// Date formatter for A1: "16 Oct 2026"
function formatDisplayDate(dateStr) {
    if (!dateStr) return '';
    try {
        const [y, m, d] = dateStr.split('-');
        const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
        const monthName = months[parseInt(m, 10) - 1] || m;
        return `${parseInt(d, 10)} ${monthName} ${y}`;
    } catch (e) {
        return dateStr;
    }
}

// Auto-run on DOM ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initTeacherPortal);
} else {
    initTeacherPortal();
}
