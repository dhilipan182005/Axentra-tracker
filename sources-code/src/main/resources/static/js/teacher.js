import api from './api.js';
import { verifyRoleAccess, logoutUser, getCurrentUser } from './auth.js';
import { showAlert, showConfirm } from './ui/alerts.js';
import { escapeHTML, populateSelect } from './utils.js';

let currentTeacher = null;
let assignedSections = [];
let gridStudents = [];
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

export function initTeacherPortal() {
    if (!verifyRoleAccess(['ADMIN', 'CO_ADMIN', 'USER', 'TEACHER'])) return;

    const user = getCurrentUser();
    const userDisplay = document.getElementById('user-info-display');
    if (userDisplay && user) {
        userDisplay.textContent = user.fullName || user.username || 'Teacher';
    }

    api.get('/auth/me').then(res => {
        if (res && res.data && (res.data.name || res.data.fullName)) {
            const userDisplay = document.getElementById('user-info-display');
            if (userDisplay) {
                userDisplay.textContent = res.data.name || res.data.fullName;
            }
        }
    }).catch(() => {});

    const todayStr = new Date().toISOString().split('T')[0];
    const filterDate = document.getElementById('filter-date');
    if (filterDate) filterDate.value = todayStr;
    const exportDate = document.getElementById('export-date');
    if (exportDate) exportDate.value = todayStr;

    setupNavigation();

    setupEventListeners();

    initClock();

    loadInitialData();
}

function setupNavigation() {

    window.addEventListener('hashchange', () => {
        const hash = window.location.hash.replace('#', '').trim();
        showView(hash || 'dashboard');
    });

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

    const initialHash = window.location.hash.replace('#', '').trim();
    showView(initialHash || 'dashboard');
}

export function showView(viewName) {
    if (!viewName || viewName === 'logout') {
        logoutUser();
        return;
    }

    const menuLinks = document.querySelectorAll('#sidebar-menu a');
    menuLinks.forEach(link => {
        const href = link.getAttribute('href').replace('#', '').trim();
        if (href === viewName) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });

    if (window.location.hash !== `#${viewName}`) {
        window.history.pushState(null, '', `#${viewName}`);
    }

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
    } else if (viewName === 'attendance-history') {
        const panel = document.getElementById('view-attendance-history');
        if (panel) {
            panel.style.display = 'block';
            loadAttendanceHistoryView();
        }
    } else if (viewName === 'analysis') {
        const panel = document.getElementById('view-analysis');
        if (panel) {
            panel.style.display = 'block';
            loadAnalysisView();
        }
    } else if (viewName === 'profile') {
        const panel = document.getElementById('view-profile');
        if (panel) {
            panel.style.display = 'block';
            loadTeacherProfileView();
        }
    } else {
        const targetId = `view-${viewName}`;
        const targetPanel = document.getElementById(targetId);
        if (targetPanel) {
            targetPanel.style.display = 'block';
        } else {
            const fallback = document.getElementById('view-dashboard');
            if (fallback) fallback.style.display = 'block';
        }
    }
}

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

        tbody.querySelectorAll('.btn-open-class').forEach(btn => {
            btn.addEventListener('click', () => {
                const secId = btn.getAttribute('data-section-id');
                const deptId = btn.getAttribute('data-dept-id');

                showView('mark-attendance');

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

            const sessionSelect = document.getElementById('filter-session');
            if (sessionSelect && !sessionSelect.value) {
                const profileUser = (window.AxentraLayout?.getProfile()?.username || window.AxentraLayout?.getProfile()?.userId || localStorage.getItem('username') || localStorage.getItem('userId') || '').toLowerCase();
                if (currentSessionData.activeSession) {
                    sessionSelect.value = currentSessionData.activeSession;
                } else if (profileUser === 'demo') {
                    sessionSelect.value = 'FN';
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

    const profileUser = (window.AxentraLayout?.getProfile()?.username || window.AxentraLayout?.getProfile()?.userId || localStorage.getItem('username') || localStorage.getItem('userId') || '').toLowerCase();
    const isDemo = profileUser === 'demo';
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = isDemo || (sessionCard && sessionCard.status === 'OPEN');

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

                reasonSpan.textContent = `${sessionCard.code} is closed. Saving is allowed from ${sessionCard.startTime} to ${sessionCard.endTime}.`;
            } else {
                reasonSpan.textContent = `${selectedSession || 'FN'} is closed. Saving is allowed from 09:00 to 12:30.`;
            }
            reasonSpan.style.display = 'inline-block';
        }
    }
}

async function loadInitialData() {
    try {
        const [, sectionsRes, deptsRes, batchRes] = await Promise.all([
            fetchCurrentSessionDetails(),
            api.get('/teacher/sections'),
            api.get('/admin/departments').catch(() => ({ data: [] })),
            api.get('/admin/batches').catch(() => ({ data: [] }))
        ]);

        assignedSections = sectionsRes.data || [];

        const sectionSelect = document.getElementById('filter-section');
        if (assignedSections.length === 0) {
            isTeacherSectionless = true;
            if (sectionSelect) {
                sectionSelect.innerHTML = '<option value="">No sections assigned</option>';
                sectionSelect.disabled = true;
            }
            showInlinePanel("No sections are assigned to your account. Ask the admin to assign sections.", false);
            updateSaveGateStatus();
            return;
        }

        isTeacherSectionless = false;
        if (sectionSelect) {
            sectionSelect.disabled = false;
            let optionsHtml = '<option value="">All</option>';
            assignedSections.forEach(sec => {
                const deptCode = sec.department ? (sec.department.departmentCode || sec.department.code || '') : '';
                optionsHtml += `<option value="${sec.id}">${escapeHTML(sec.sectionName)} ${deptCode ? `(${escapeHTML(deptCode)})` : ''}</option>`;
            });
            sectionSelect.innerHTML = optionsHtml;
        }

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

        await Promise.all([
            loadAttendanceGrid(false),
            loadAttendanceSummary()
        ]);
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

function setupEventListeners() {

    const dateInput = document.getElementById('filter-date');
    if (dateInput) {
        dateInput.addEventListener('change', () => {
            const val = dateInput.value;
            const errEl = document.getElementById('filter-date-error');
            if (!val) {
                if (errEl) errEl.style.display = 'block';
                return;
            } else {
                if (errEl) errEl.style.display = 'none';
            }
            loadAttendanceGrid(true);
            loadAttendanceSummary();
        });
    }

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

                        showAlert(`${sessionCard.code} is closed. You can view this list but cannot mark it.`, 'info');
                    }
                }
                loadAttendanceGrid(true);
                loadAttendanceSummary();
            });
        }
    });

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

    const markAllPresentBtn = document.getElementById('btn-mark-all-present');
    if (markAllPresentBtn) {
        markAllPresentBtn.addEventListener('click', handleMarkAllPresent);
    }

    const saveAttendanceBtn = document.getElementById('btn-save-attendance');
    if (saveAttendanceBtn) {
        saveAttendanceBtn.addEventListener('click', handleSaveAttendance);
    }

    const retryBtn = document.getElementById('btn-grid-retry');
    if (retryBtn) {
        retryBtn.addEventListener('click', () => {
            loadAttendanceGrid(true);
            loadAttendanceSummary();
        });
    }

    const exportBtn = document.getElementById('btn-export-pdf');
    if (exportBtn) {
        exportBtn.addEventListener('click', () => window.print());
    }
}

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
        tbody.innerHTML = `<tr><td colspan="5" style="text-align: center; padding: 30px; color: #64748B;">Loading students...</td></tr>`;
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

                showInlinePanel("No students match this search.", false);
            } else {

                showInlinePanel("No students in this filter.", false);
            }
            gridStudents = [];
            renderGrid();
            return;
        }

        hideInlinePanel();

        gridStudents = students.map(s => {
            const rawStatus = s.status || null;
            return {
                student: s,
                initialStatus: rawStatus,
                currentStatus: rawStatus,
                isDirty: false
            };
        });

        renderGrid();
        updateSaveGateStatus();
    } catch (e) {
        console.error('Failed to load students:', e);

        if (userAction) {
            showAlert("Could not load students. Check the server and try again.", "error");
        }
        showInlinePanel("Could not load students. Check the server and try again.", true);
    }
}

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

        const unmarkedOption = document.getElementById('opt-status-unmarked');
        if (unmarkedOption) {
            unmarkedOption.textContent = `Unmarked (${summary.unmarked})`;
        }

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

        return `
            <tr class="grid-row ${rowClass}" tabindex="0" data-index="${index}">
                <td style="text-align: center; color: #64748B;">${displayIndex + 1}</td>
                <td style="font-family: monospace; font-weight: 600;">${escapeHTML(s.registerNumber)}</td>
                <td style="font-weight: 600; color: #1E3A5F;">
                    ${escapeHTML(s.name)}
                </td>
                <td>${escapeHTML(s.section || '-')}</td>
                <td style="text-align: center;">${statusBtnHtml}</td>
            </tr>
        `;
    }).join('');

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

function cycleStudentStatus(index) {
    const item = gridStudents[index];
    if (!item) return;

    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const profileUser = (window.AxentraLayout?.getProfile()?.username || window.AxentraLayout?.getProfile()?.userId || localStorage.getItem('username') || localStorage.getItem('userId') || '').toLowerCase();
    const isDemo = profileUser === 'demo';
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = isDemo || (sessionCard && sessionCard.status === 'OPEN');

    if (!isOpen) {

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

    if (selectedSession === 'EV' && !item.student.eveningClassEnabled) {
        showAlert("Student is not eligible for evening class.", "info");
        return;
    }

    const current = item.currentStatus;
    let nextStatus = 'P';
    if (current === null) {
        nextStatus = 'P';
    } else if (current === 'P') {
        nextStatus = 'A';
    } else if (current === 'A') {
        nextStatus = 'OD';
    } else if (current === 'OD') {
        nextStatus = 'P';
    }

    item.currentStatus = nextStatus;
    item.isDirty = true;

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

    const nameCell = row.cells[2];
    if (nameCell) {
        nameCell.textContent = item.student.name;
    }

    const statusCell = row.cells[4];
    if (statusCell) {
        let btnHtml = '';
        if (status === 'P') btnHtml = `<button type="button" class="status-btn status-btn-present" data-index="${index}">Present</button>`;
        else if (status === 'A') btnHtml = `<button type="button" class="status-btn status-btn-absent" data-index="${index}">Absent</button>`;
        else if (status === 'OD') btnHtml = `<button type="button" class="status-btn status-btn-od" data-index="${index}">On Duty</button>`;
        else btnHtml = `<button type="button" class="status-btn status-btn-unmarked" data-index="${index}">Unmarked</button>`;
        statusCell.innerHTML = btnHtml;
    }
}

async function handleMarkAllPresent() {
    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const profileUser = (window.AxentraLayout?.getProfile()?.username || window.AxentraLayout?.getProfile()?.userId || localStorage.getItem('username') || localStorage.getItem('userId') || '').toLowerCase();
    const isDemo = profileUser === 'demo';
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = isDemo || (sessionCard && sessionCard.status === 'OPEN');

    if (!isOpen) {
        let alertMsg = sessionCard && sessionCard.status === 'NOT_STARTED'
            ? `Marking for ${sessionCard.code} is closed. It opens at ${sessionCard.startTime}.`
            : `Marking for ${selectedSession || 'FN'} closed at ${sessionCard ? sessionCard.endTime : '12:30'}.`;
        showAlert(alertMsg, 'warning');
        return;
    }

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

async function handleSaveAttendance() {
    const sessionSelect = document.getElementById('filter-session');
    const selectedSession = sessionSelect ? sessionSelect.value : currentSessionData.activeSession;
    const profileUser = (window.AxentraLayout?.getProfile()?.username || window.AxentraLayout?.getProfile()?.userId || localStorage.getItem('username') || localStorage.getItem('userId') || '').toLowerCase();
    const isDemo = profileUser === 'demo';
    const sessionCard = (currentSessionData.sessionCards || []).find(sc => sc.code === selectedSession);
    const isOpen = isDemo || (sessionCard && sessionCard.status === 'OPEN');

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

    const requests = [];
    let presentCount = 0;
    let absentCount = 0;
    let odCount = 0;
    let unmarkedCount = 0;

    gridStudents.forEach(item => {
        if (item.currentStatus === null) {
            unmarkedCount++;
            if (item.initialStatus !== null) {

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

    if (requests.length === 0) {
        showAlert("Nothing to save. Mark at least one student.", "warning");
        return;
    }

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

            const rejectedStr = rejected.map(r => `${r.registerNo} ${r.reason || ''}`.trim()).join(', ');
            const finalRejectedStr = rejectedStr.endsWith('.') ? rejectedStr : `${rejectedStr}.`;
            showAlert(`Saved ${savedCount} of ${totalSubmitted}. Not saved: ${finalRejectedStr}`, 'warning');
        } else {

            let successMsg = `Saved ${savedCount} student${savedCount === 1 ? '' : 's'} for ${selectedSession} on ${formattedDate}.`;
            if (unmarkedCount > 0) {
                successMsg += ` ${unmarkedCount} student${unmarkedCount === 1 ? ' is' : 's are'} still unmarked.`;
            }
            showAlert(successMsg, 'success');
        }

        await loadAttendanceGrid(false);
        await loadAttendanceSummary();
    } catch (e) {
        console.error('Save attendance error:', e);

        showAlert("Attendance was not saved. Please try again.", "error");
    } finally {
        if (saveBtn) {
            saveBtn.disabled = false;
            saveBtn.textContent = 'Save Attendance';
            updateSaveGateStatus();
        }
    }
}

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

let profileFormWired = false;
let historyFormWired = false;

async function fetchAndRenderTeacherHistory() {
    const tbody = document.getElementById('history-table-body');
    const dateInput = document.getElementById('history-filter-date');
    const sessInput = document.getElementById('history-filter-session');
    if (!tbody) return;

    const date = dateInput?.value || new Date().toISOString().split('T')[0];
    const session = sessInput?.value || '';
    const qs = new URLSearchParams();
    if (date) qs.set('date', date);
    if (session) qs.set('session', session);

    tbody.innerHTML = '<tr><td colspan="6" class="text-center">Loading attendance history...</td></tr>';
    try {
        const res = await api.get(`/teacher/attendance?${qs.toString()}`);
        const rows = extractArray(res);
        if (!rows.length) {
            tbody.innerHTML = '<tr><td colspan="6" class="text-center">No attendance logs found for this filter.</td></tr>';
            return;
        }
        tbody.innerHTML = rows.map((r) => {
            const st = String(r.status || '').toUpperCase();
            const color = st === 'P' ? 'var(--ax-success, #16A34A)' : (st === 'A' ? 'var(--ax-danger, #DC2626)' : 'var(--ax-blue, #2563EB)');
            return `
            <tr>
                <td><strong>${escapeHTML(r.registerNumber || '-')}</strong></td>
                <td>${escapeHTML(r.studentName || '-')}</td>
                <td>${escapeHTML(r.date || date)}</td>
                <td>${escapeHTML(r.session || '-')}</td>
                <td><strong style="color:${color};">${escapeHTML(r.status || '-')}</strong></td>
                <td>${escapeHTML(r.markedBy || '-')}</td>
            </tr>`;
        }).join('');
    } catch (e) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center" style="color:var(--ax-danger);">${escapeHTML(e.message || 'Failed to load history')}</td></tr>`;
    }
}

async function loadAttendanceHistoryView() {
    const dateInput = document.getElementById('history-filter-date');
    if (dateInput && !dateInput.value) {
        dateInput.value = new Date().toISOString().split('T')[0];
    }
    if (!historyFormWired) {
        historyFormWired = true;
        document.getElementById('btn-load-history')?.addEventListener('click', fetchAndRenderTeacherHistory);
    }
    await fetchAndRenderTeacherHistory();
}

async function loadAnalysisView() {
    try {
        const [secRes, sumRes] = await Promise.all([
            api.get('/teacher/sections').catch(() => ({ data: [] })),
            api.get('/teacher/dashboard/stats').catch(() => ({ data: {} }))
        ]);
        const sections = extractArray(secRes);
        const summary = (sumRes && sumRes.data) ? sumRes.data : sumRes;
        document.getElementById('analysis-sections-count')?.textContent !== undefined && (document.getElementById('analysis-sections-count').textContent = String(sections.length));
        if (document.getElementById('analysis-total-count')) document.getElementById('analysis-total-count').textContent = String(summary.totalStudents ?? summary.total ?? 0);
        if (document.getElementById('analysis-present-count')) document.getElementById('analysis-present-count').textContent = String(summary.presentToday ?? summary.present ?? 0);
        if (document.getElementById('analysis-absent-count')) document.getElementById('analysis-absent-count').textContent = String(summary.absentToday ?? summary.absent ?? 0);
    } catch (_) {}
}

async function loadTeacherProfileView() {
    const profile = window.AxentraLayout?.getProfile();
    const userIdEl = document.getElementById('profile-userid');
    const nameEl = document.getElementById('profile-fullname');
    const emailEl = document.getElementById('profile-email');
    const roleEl = document.getElementById('profile-role');
    const assignEl = document.getElementById('profile-assignments');
    const activityEl = document.getElementById('profile-activity-summary');
    const demoNotice = document.getElementById('profile-demo-notice');
    const submitBtn = document.getElementById('btn-update-profile-password');

    const uid = profile?.userId || profile?.username || localStorage.getItem('userId') || '-';
    if (userIdEl) userIdEl.textContent = uid;
    if (nameEl) nameEl.textContent = profile?.fullName || profile?.name || uid;
    if (emailEl) emailEl.textContent = profile?.email || '-';
    if (roleEl) roleEl.textContent = profile?.roleDisplayName || localStorage.getItem('roleDisplayName') || profile?.role || '-';

    const isDemo = String(uid).toLowerCase() === 'demo';
    if (demoNotice) demoNotice.style.display = isDemo ? 'block' : 'none';
    if (submitBtn) submitBtn.disabled = isDemo;

    if (assignEl) {
        try {
            const [res, sumRes] = await Promise.all([
                api.get('/teacher/sections'),
                api.get('/teacher/dashboard/stats').catch(() => null)
            ]);
            const sections = extractArray(res);
            if (!sections.length) {
                assignEl.textContent = 'No assigned sections yet.';
            } else {
                assignEl.innerHTML = sections.map((s) => {
                    const dept = s.department ? (s.department.departmentCode || s.department.name || '') : '';
                    return `<span class="ax-badge-blue" style="margin:2px 4px 2px 0;">${escapeHTML(s.sectionName)}${dept ? ' (' + escapeHTML(dept) + ')' : ''}</span>`;
                }).join('');
            }
            if (activityEl) {
                const summary = (sumRes && sumRes.data) ? sumRes.data : (sumRes || {});
                const total = summary.totalStudents ?? summary.total ?? 0;
                const present = summary.presentToday ?? summary.present ?? 0;
                const absent = summary.absentToday ?? summary.absent ?? 0;
                activityEl.textContent = `${sections.length} assigned classes · Today: ${present} Present, ${absent} Absent (${total} active members)`;
            }
        } catch (_) {
            assignEl.textContent = 'Unable to load section assignments.';
            if (activityEl) activityEl.textContent = 'Activity summary unavailable.';
        }
    }

    const form = document.getElementById('profile-password-form');
    if (form && !profileFormWired) {
        profileFormWired = true;
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const currentPassword = document.getElementById('profile-current-password')?.value || '';
            const newPassword = document.getElementById('profile-new-password')?.value || '';
            const confirmPassword = document.getElementById('profile-confirm-password')?.value || '';

            if (newPassword.length < 8) {
                showAlert('New password must be at least 8 characters long.', 'warning');
                return;
            }
            if (newPassword !== confirmPassword) {
                showAlert('New password and confirmation do not match.', 'error');
                return;
            }

            try {
                await api.post('/auth/change-password', { currentPassword, newPassword });
                showAlert('Password updated successfully.', 'success');
                form.reset();
            } catch (err) {
                showAlert(err.message || 'Could not update password.', 'error');
            }
        });
    }
}

const bootTeacherPortal = async () => {
    try {
        window.AxentraLoader?.hide();
        await Promise.allSettled([
            window.AxentraLayout?.init(),
            initTeacherPortal()
        ]);
        loadTeacherProfileView();
    } finally {
        window.AxentraLoader?.hide();
    }
};

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', bootTeacherPortal);
} else {
    bootTeacherPortal();
}
