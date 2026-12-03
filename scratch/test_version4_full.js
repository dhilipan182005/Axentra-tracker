const puppeteer = require('puppeteer-core');

const CHROME_PATH = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const BASE_URL = 'http://localhost:8080';

async function runTests() {
    console.log('=== JJCET ERP VERSION 4 FULL VERIFICATION SUITE ===\n');
    let errorsLogged = [];
    const testResults = [];

    function record(testId, name, passed, details = '') {
        testResults.push({ testId, name, passed, details });
        console.log(`[${passed ? 'PASS' : 'FAIL'}] Test ${testId}: ${name} ${details ? '- ' + details : ''}`);
    }

    // Helper: Admin Token
    async function getAdminToken() {
        const res = await fetch(`${BASE_URL}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ identifier: 'ADMIN001', password: 'Jjcet@PlacementCell' })
        });
        const data = await res.json();
        return data.token;
    }

    // Helper: Teacher Token
    async function getTeacherToken() {
        const res = await fetch(`${BASE_URL}/api/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ identifier: 'test.teacher@jjcet.ac.in', password: 'Teacher@123' })
        });
        const data = await res.json();
        return data.token;
    }

    const adminToken = await getAdminToken();
    const teacherToken = await getTeacherToken();

    // 0. Setup initial state: Clear assignments for teacher 193
    await fetch(`${BASE_URL}/api/admin/teachers/193/assignments`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
        body: JSON.stringify({ sectionIds: [], batchYears: [], departmentIds: [] })
    });

    // Ensure institutional settings: SESSION_FN_END = 12:30
    await fetch(`${BASE_URL}/api/admin/settings/SESSION_FN_END`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
        body: JSON.stringify({ value: '12:30' })
    });

    // Setup 1 student in Section 1 with eveningClassEnabled: false, and rest true
    const sec1Res = await fetch(`${BASE_URL}/api/admin/students?sectionId=1`, {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    });
    const sec1Data = await sec1Res.json();
    const studentsList = sec1Data.data || [];
    for (let i = 0; i < studentsList.length; i++) {
        const s = studentsList[i];
        await fetch(`${BASE_URL}/api/admin/students/${s.id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({
                name: s.name,
                registerNumber: s.registerNo,
                gender: s.gender || 'MALE',
                departmentId: 1,
                year: 2,
                sectionId: 1,
                hosteller: false,
                eveningClassEnabled: i !== 0, // First student is NOT eligible for evening class
                active: true
            })
        });
    }

    const browser = await puppeteer.launch({
        executablePath: CHROME_PATH,
        headless: 'new',
        args: ['--no-sandbox', '--disable-setuid-sandbox', '--window-size=1280,850']
    });

    const page = await browser.newPage();
    await page.setViewport({ width: 1280, height: 850 });

    page.on('console', msg => {
        if (msg.type() === 'error') {
            const text = msg.text();
            if (text.includes('favicon.ico')) return;
            console.error('BROWSER CONSOLE ERROR:', text);
            errorsLogged.push(text);
        }
    });
    page.on('pageerror', err => {
        console.error('BROWSER PAGE ERROR:', err.message);
        errorsLogged.push(err.message);
    });

    try {
        // =========================================================================
        // TEST 1: Teacher Header, Single Logout, Sidebar Order, and Panel I2 (0 Sections)
        // =========================================================================
        await page.goto(`${BASE_URL}/login.html`, { waitUntil: 'networkidle2' });
        await page.type('#userId', 'test.teacher@jjcet.ac.in');
        await page.type('#password', 'Teacher@123');
        await Promise.all([
            page.waitForNavigation({ waitUntil: 'networkidle2' }),
            page.click('#login-btn')
        ]);

        await page.waitForSelector('#sidebar-menu');
        await new Promise(r => setTimeout(r, 600));

        // 1a. Header Full Name
        const headerName = await page.$eval('#user-info-display', el => el ? el.textContent.trim() : '');
        const hasValidName = headerName.length > 0 && !headerName.toLowerCase().includes('undefined');

        // 1b. Single Logout button in top-right, none in sidebar
        const topLogout = await page.$('#btn-logout');
        const sidebarLogout = await page.$('#sidebar-menu a[href="#logout"]');
        const singleLogout = !!topLogout && !sidebarLogout;

        // 1c. Exact sidebar order
        const sidebarLinks = await page.$$eval('#sidebar-menu a', links => links.map(a => a.textContent.trim()));
        const expectedOrder = ['Dashboard', 'My Classes', 'Mark Attendance', 'Attendance History', 'Reports', 'Profile'];
        const orderMatches = JSON.stringify(sidebarLinks) === JSON.stringify(expectedOrder);

        // 1d. Panel I2 visible when 0 sections assigned
        const panelI2Visible = await page.$eval('#grid-inline-panel', el => el && el.style.display !== 'none').catch(() => false);
        const panelI2Text = await page.$eval('#grid-inline-message', el => el ? el.textContent.trim() : '').catch(() => '');
        const panelI2Matches = panelI2Visible && panelI2Text.includes('No sections are assigned to your account. Ask the admin to assign sections.');

        record('4.1', 'Teacher Header Full Name, Single Logout, and Exact Sidebar Order', hasValidName && singleLogout && orderMatches, `Name: "${headerName}", SingleLogout: ${singleLogout}, Sidebar: [${sidebarLinks.join(', ')}]`);
        record('4.2', 'Teacher with 0 sections displays Panel I2 with exact guidance', panelI2Matches, `Panel I2 text: "${panelI2Text.substring(0, 50)}..."`);

        // =========================================================================
        // TEST 2: My Classes View Empty State
        // =========================================================================
        await page.evaluate(() => document.getElementById('nav-my-classes').click());
        await new Promise(r => setTimeout(r, 600));
        const emptyMyClassesVisible = await page.$eval('#my-classes-empty', el => el && el.style.display !== 'none').catch(() => false);
        record('4.3', 'My Classes displays empty state card when 0 classes assigned', emptyMyClassesVisible);

        // =========================================================================
        // TEST 3: Admin Multi-Tab Assignments (Sections, Batches, Departments) & Tooltip
        // =========================================================================
        const adminContext = await browser.createBrowserContext();
        const adminPage = await adminContext.newPage();
        await adminPage.setViewport({ width: 1280, height: 850 });
        await adminPage.goto(`${BASE_URL}/login.html`, { waitUntil: 'networkidle2' });
        await adminPage.evaluate(token => {
            localStorage.setItem('authToken', token);
            localStorage.setItem('userRole', 'ADMIN');
            localStorage.setItem('userId', 'ADMIN001');
            localStorage.setItem('tokenExpire', (Date.now() + 86400000).toString());
        }, adminToken);
        await adminPage.goto(`${BASE_URL}/admin-dashboard.html#manage-teachers`, { waitUntil: 'networkidle2' });
        await adminPage.waitForSelector('#teachers-crud-table tbody button', { timeout: 15000 });
        await new Promise(r => setTimeout(r, 600));

        // Verify "Assignments" column header and "Assign" button
        const assignHeader = await adminPage.$eval('#teachers-crud-table th:nth-child(5)', th => th ? th.textContent.trim() : '').catch(() => '');
        const hasAssignBtn = await adminPage.$$eval('#teachers-crud-table tbody button', btns => btns.some(b => b.textContent.trim() === 'Assign'));
        record('4.4', 'Admin Teachers table displays Assignments header and Assign button', assignHeader === 'Assignments' && hasAssignBtn, `Header: "${assignHeader}", HasAssignBtn: ${hasAssignBtn}`);

        // Open Assign Modal for Teacher 193
        await adminPage.evaluate(() => {
            const rows = Array.from(document.querySelectorAll('#teachers-crud-table tbody tr'));
            const targetRow = rows.find(r => r.textContent.includes('test.teacher') || r.textContent.includes('193') || r.textContent.includes('TEST TEACHER'));
            const assignBtn = targetRow ? Array.from(targetRow.querySelectorAll('button')).find(b => b.textContent.trim() === 'Assign') : null;
            if (assignBtn) {
                assignBtn.click();
            } else if (window.openTeacherSectionsModal) {
                window.openTeacherSectionsModal(193, 'TEST TEACHER');
            }
        });
        await adminPage.waitForSelector('#teacher-sections-modal', { visible: true });

        // Verify 3 tabs exist: Sections, Batches, Departments
        const modalTabs = await adminPage.$$eval('.btn-assign-tab', tabs => tabs.map(t => t.textContent.trim()));
        const hasAllTabs = modalTabs.includes('Sections') && modalTabs.includes('Batches') && modalTabs.includes('Departments');
        record('4.5', 'Admin Assign modal contains Sections, Batches, and Departments tabs', hasAllTabs, `Tabs: [${modalTabs.join(', ')}]`);

        // Check Section 1 checkbox and save
        await adminPage.waitForSelector('.t-section-checkbox[value="1"]');
        const isChecked = await adminPage.$eval('.t-section-checkbox[value="1"]', cb => cb.checked);
        if (!isChecked) {
            await adminPage.click('.t-section-checkbox[value="1"]');
        }
        await adminPage.click('#btn-save-t-sections');
        await new Promise(r => setTimeout(r, 1200));

        // Verify assignment tooltip text on the teacher row
        const tooltipText = await adminPage.evaluate(() => {
            const rows = Array.from(document.querySelectorAll('#teachers-crud-table tbody tr'));
            const targetRow = rows.find(r => r.textContent.includes('test.teacher') || r.textContent.includes('193') || r.textContent.includes('TEST TEACHER'));
            const cell = targetRow ? targetRow.querySelector('td:nth-child(5)') : null;
            return cell ? (cell.getAttribute('title') || cell.textContent.trim()) : '';
        });
        record('4.6', 'Admin Assignments badge renders with source breakdown tooltip', tooltipText.length > 0, `Tooltip: "${tooltipText}"`);
        await adminContext.close();

        // =========================================================================
        // TEST 4: Teacher My Classes Populated & "Open" button navigation
        // =========================================================================
        await page.reload({ waitUntil: 'networkidle2' });
        await new Promise(r => setTimeout(r, 600));
        await page.evaluate(() => document.getElementById('nav-my-classes').click());
        await page.waitForSelector('.btn-open-class', { timeout: 10000 });

        const myClassesRows = await page.$$eval('#my-classes-body tr', rows => rows.length);
        const myClassesSecText = await page.$eval('#my-classes-body tr:first-child', tr => tr.textContent).catch(() => '');
        const hasClassRow = myClassesRows >= 1 && (myClassesSecText.includes('Section A') || myClassesSecText.includes('Section 1') || myClassesSecText.includes('ECE') || myClassesSecText.includes('TEST-CSE') || myClassesSecText.includes('A'));

        // Click "Open" button
        await page.evaluate(() => document.querySelector('.btn-open-class').click());
        await new Promise(r => setTimeout(r, 600));

        // Should switch to #mark-attendance with section 1 pre-selected
        const currentHashAfterOpen = await page.evaluate(() => window.location.hash);
        const selectedSecVal = await page.$eval('#filter-section', el => el.value);
        record('4.7', 'My Classes table displays assigned section and Open button switches to Mark Attendance', hasClassRow && currentHashAfterOpen === '#mark-attendance' && selectedSecVal === '1', `Rows: ${myClassesRows}, Hash: ${currentHashAfterOpen}, SelectedSec: ${selectedSecVal}`);

        // =========================================================================
        // TEST 5: Clean Dashboard Top, Rules Line, Session Cards (No "(Hostel)")
        // =========================================================================
        const rulesLineText = await page.$eval('#rules-line', el => el ? el.textContent.trim() : '').catch(() => '');
        const rulesLineItalic = await page.$eval('#rules-line', el => window.getComputedStyle(el).fontStyle === 'italic').catch(() => false);
        const sessionCardTexts = await page.$$eval('.session-card', cards => cards.map(c => c.textContent.trim().replace(/\s+/g, ' ')));
        const noHostelSuffix = sessionCardTexts.every(txt => !txt.includes('(Hostel)'));

        record('4.8', 'Dashboard top is clean with single italic rules line and no "(Hostel)" suffix in session cards', rulesLineText.startsWith('Rules:') && rulesLineItalic && noHostelSuffix, `Rules text: "${rulesLineText}", Cards: [${sessionCardTexts.join(' | ')}]`);

        // =========================================================================
        // TEST 6: Evening Class Rule (Exemptions & Hidden Count Notice)
        // =========================================================================
        await page.select('#filter-session', 'EV');
        await new Promise(r => setTimeout(r, 600));

        const evNoticeDisplay = await page.$eval('#ev-hidden-notice', el => el && el.style.display !== 'none').catch(() => false);
        const evNoticeText = await page.$eval('#ev-hidden-notice', el => el ? el.textContent.trim() : '').catch(() => '');
        const evStudentRows = await page.$$eval('#student-grid-body tr.grid-row', rows => rows.length);

        const evPassed = evNoticeDisplay && evNoticeText.includes('Hidden for evening session:') && evNoticeText.includes('with Evening Class set to No.') && evStudentRows === 11;
        record('4.9', 'EV session hides non-eligible students and displays exact notice banner', evPassed, `Notice: "${evNoticeText}", Visible students: ${evStudentRows}`);

        // =========================================================================
        // TEST 7: Open Session Window, Student Grid Rows (No Name Chip), and 4-State Cycling
        // =========================================================================
        // Open FN session window by extending to 23:59
        await fetch(`${BASE_URL}/api/admin/settings/SESSION_FN_END`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({ value: '23:59' })
        });

        // Clear any previous attendance records for Section 1 on today to ensure clean slate
        const todayStr = new Date().toISOString().split('T')[0];
        const gridPreRes = await fetch(`${BASE_URL}/api/teacher/students/grid?date=${todayStr}&session=FN&sectionId=1`, {
            headers: { 'Authorization': `Bearer ${teacherToken}` }
        });
        const gridPreData = await gridPreRes.json();
        const unmarkList = (gridPreData.data || []).filter(s => s.status !== null).map(s => ({
            studentId: s.id,
            session: 'FN',
            date: todayStr,
            status: null
        }));
        if (unmarkList.length > 0) {
            await fetch(`${BASE_URL}/api/teacher/attendance/bulk`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${teacherToken}` },
                body: JSON.stringify(unmarkList)
            });
        }

        // Reload page to get clean FN grid
        await page.reload({ waitUntil: 'networkidle2' });
        await new Promise(r => setTimeout(r, 600));
        await page.evaluate(() => document.getElementById('nav-mark-attendance').click());
        await new Promise(r => setTimeout(r, 600));
        await page.select('#filter-section', '1');
        await page.select('#filter-session', 'FN');
        await new Promise(r => setTimeout(r, 800));

        // 7a. Check no chip next to name, row color yellow, Mark State "Not marked"
        const student1NameHtml = await page.$eval('#student-grid-body tr.grid-row:first-child td:nth-child(3)', el => el.innerHTML);
        const hasNoChip = !student1NameHtml.includes('chip-marked') && !student1NameHtml.includes('chip-unmarked');
        const row1ClassInit = await page.$eval('#student-grid-body tr.grid-row:first-child', el => el.className);
        const markStateInit = await page.$eval('#student-grid-body tr.grid-row:first-child td:nth-child(6)', el => el.textContent.trim());

        const test7aPassed = hasNoChip && row1ClassInit.includes('row-unmarked') && markStateInit === 'Not marked';
        record('4.10', 'Student grid has no name chips, unmarked rows are yellow, Mark State is "Not marked"', test7aPassed, `HTML: "${student1NameHtml.trim()}", Class: ${row1ClassInit}, State: "${markStateInit}"`);

        // 7b. Cycle 1: Click -> Present (P), row green, Mark State "Marked"
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));
        const statusBtn1 = await page.$eval('#student-grid-body tr.grid-row:first-child .status-btn', el => el.textContent.trim());
        const row1Class1 = await page.$eval('#student-grid-body tr.grid-row:first-child', el => el.className);
        const markState1 = await page.$eval('#student-grid-body tr.grid-row:first-child td:nth-child(6)', el => el.textContent.trim());
        const counter1 = await page.$eval('#counter-bar', el => el.textContent.trim().replace(/\s+/g, ' '));
        const cycle1Passed = statusBtn1 === 'Present' && row1Class1.includes('row-present') && markState1 === 'Marked' && counter1.includes('Present 1') && counter1.includes('Unmarked 11');

        // 7c. Cycle 2: Click -> Absent (A), row red, Mark State "Marked"
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));
        const statusBtn2 = await page.$eval('#student-grid-body tr.grid-row:first-child .status-btn', el => el.textContent.trim());
        const row1Class2 = await page.$eval('#student-grid-body tr.grid-row:first-child', el => el.className);
        const cycle2Passed = statusBtn2 === 'Absent' && row1Class2.includes('row-absent');

        // 7d. Cycle 3: Click -> On Duty (OD), row blue, Mark State "Marked"
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));
        const statusBtn3 = await page.$eval('#student-grid-body tr.grid-row:first-child .status-btn', el => el.textContent.trim());
        const row1Class3 = await page.$eval('#student-grid-body tr.grid-row:first-child', el => el.className);
        const cycle3Passed = statusBtn3 === 'On Duty' && row1Class3.includes('row-od');

        // 7e. Cycle 4: Click -> Unmarked (null), row yellow, Mark State "Not marked"
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));
        const statusBtn4 = await page.$eval('#student-grid-body tr.grid-row:first-child .status-btn', el => el.textContent.trim());
        const row1Class4 = await page.$eval('#student-grid-body tr.grid-row:first-child', el => el.className);
        const markState4 = await page.$eval('#student-grid-body tr.grid-row:first-child td:nth-child(6)', el => el.textContent.trim());
        const counter4 = await page.$eval('#counter-bar', el => el.textContent.trim().replace(/\s+/g, ' '));
        const cycle4Passed = statusBtn4 === 'Unmarked' && row1Class4.includes('row-unmarked') && markState4 === 'Not marked' && counter4.includes('Unmarked 12');

        const fullCyclePassed = cycle1Passed && cycle2Passed && cycle3Passed && cycle4Passed;
        record('4.11', '4-State cycling: Unmarked -> P -> A -> OD -> Unmarked with real-time row colors & counter update', fullCyclePassed, `Steps passed: P=${cycle1Passed}, A=${cycle2Passed}, OD=${cycle3Passed}, Unmarked=${cycle4Passed}`);

        // =========================================================================
        // TEST 8: Save Attendance, Unmark Flow, and Confirmation C2 / Alert A1
        // =========================================================================
        // Mark student 1 as Present
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));

        // Click Save
        await page.click('#btn-save-attendance');
        await page.waitForSelector('.confirm-dialog-overlay', { visible: true });
        const confirmText = await page.$eval('.confirm-dialog-box', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const hasC2 = confirmText.includes('Save 1 present, 0 absent, 0 on duty?') && (confirmText.includes('11 students stay unmarked') || confirmText.includes('11 student(s) stay(s) unmarked'));

        // Confirm
        await page.click('#confirm-btn-ok');
        await new Promise(r => setTimeout(r, 600));

        // Verify Alert A1
        const alertA1Text = await page.$eval('.alert-box .alert-text', el => el ? el.textContent.trim() : '').catch(() => '');
        const hasA1 = alertA1Text.includes('Saved 1 student') && alertA1Text.includes('11 student');
        record('4.12', 'Save attendance displays exact C2 confirmation dialog and top-centre A1 alert', hasC2 && hasA1, `Confirm: "${confirmText}", Alert: "${alertA1Text}"`);

        // Now Unmark student 1: click 3 times (P -> A -> OD -> Unmarked) and save
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 100));
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 100));
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));

        // Save unmark
        await page.click('#btn-save-attendance');
        await page.waitForSelector('.confirm-dialog-overlay', { visible: true });
        await page.click('#confirm-btn-ok');
        await new Promise(r => setTimeout(r, 800));

        // Reload page to verify unmarking persisted to database
        await page.reload({ waitUntil: 'networkidle2' });
        await page.click('a[href="#mark-attendance"]');
        await new Promise(r => setTimeout(r, 500));
        await page.select('#filter-section', '1');
        await page.select('#filter-session', 'FN');
        await new Promise(r => setTimeout(r, 500));

        const counterAfterUnmarkReload = await page.$eval('#counter-bar', el => el.textContent.trim().replace(/\s+/g, ' '));
        const statusBtnAfterReload = await page.$eval('#student-grid-body tr.grid-row:first-child .status-btn', el => el.textContent.trim());
        const unmarkPersisted = counterAfterUnmarkReload.includes('Unmarked 12') && statusBtnAfterReload === 'Unmarked';
        record('4.13', 'Unmarked state correctly deletes database record and persists across reload', unmarkPersisted, `Counter: "${counterAfterUnmarkReload}", Button: "${statusBtnAfterReload}"`);

        // =========================================================================
        // TEST 9: Admin Read-Only Attendance Logs & Filtered Mark Attendance
        // =========================================================================
        const adminContext2 = await browser.createBrowserContext();
        const adminPage2 = await adminContext2.newPage();
        await adminPage2.setViewport({ width: 1280, height: 850 });
        await adminPage2.goto(`${BASE_URL}/login.html`, { waitUntil: 'networkidle2' });
        await adminPage2.evaluate(token => {
            localStorage.setItem('authToken', token);
            localStorage.setItem('userRole', 'ADMIN');
            localStorage.setItem('userId', 'ADMIN001');
            localStorage.setItem('tokenExpire', (Date.now() + 86400000).toString());
        }, adminToken);
        await adminPage2.goto(`${BASE_URL}/admin-dashboard.html#attendance-reports`, { waitUntil: 'networkidle2' });
        await adminPage2.waitForSelector('#search-filter-form button[type="submit"]', { timeout: 15000 });
        await new Promise(r => setTimeout(r, 500));
        await adminPage2.click('#search-filter-form button[type="submit"]');
        await new Promise(r => setTimeout(r, 800));

        const logsHeader = await adminPage2.$eval('#search-results-header', el => el ? el.textContent.trim() : '').catch(() => '');
        const hasLogsHeader = logsHeader.includes('Showing') && logsHeader.includes('records');
        const editButtonsCount = await adminPage2.$$eval('#search-results-table button.btn-edit-attendance', btns => btns.length);
        record('4.14', 'Admin Attendance Logs displays search results header and 0 edit buttons (read-only)', hasLogsHeader && editButtonsCount === 0, `Header: "${logsHeader}", Edit buttons: ${editButtonsCount}`);

        // 9b. Direct PUT and DELETE blocked with 403 Forbidden
        const directPutRes = await fetch(`${BASE_URL}/api/admin/attendance/999`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({ status: 'P' })
        });
        const directDeleteRes = await fetch(`${BASE_URL}/api/admin/attendance/999`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${adminToken}` }
        });
        const put403 = directPutRes.status === 403;
        const delete403 = directDeleteRes.status === 403;
        record('4.15', 'Direct PUT and DELETE to attendance endpoints strictly rejected with HTTP 403 Forbidden', put403 && delete403, `PUT: ${directPutRes.status}, DELETE: ${directDeleteRes.status}`);

        // 9c. Admin Mark Attendance View: Status filter & Mark Status column, counter covers filtered set
        await adminPage2.click('a[href="#attendance-marking"]');
        await new Promise(r => setTimeout(r, 500));
        await adminPage2.select('#att-mark-dept', '1');
        await new Promise(r => setTimeout(r, 300));
        await adminPage2.select('#att-mark-section', '1');
        await adminPage2.select('#att-mark-session', 'FN');
        await adminPage2.click('#attendance-mark-form button[type="submit"]');
        await new Promise(r => setTimeout(r, 800));

        const markStatusCol = await adminPage2.$eval('#attendance-mark-table th:nth-child(5)', th => th ? th.textContent.trim() : '').catch(() => '');
        const noNotYetMarkedPanel = (await adminPage2.$('#not-yet-marked-panel')) === null;

        // Filter by Status: UNMARKED
        await adminPage2.select('#att-mark-status-filter', 'UNMARKED');
        await new Promise(r => setTimeout(r, 300));
        const filteredAdminRows = await adminPage2.$$eval('#attendance-mark-table tbody tr', rows => rows.length);
        const adminCounter = await adminPage2.$eval('#att-mark-counter-bar', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');

        const adminMarkPassed = markStatusCol === 'Mark Status' && noNotYetMarkedPanel && filteredAdminRows === 12 && adminCounter.includes('Total 12');
        record('4.16', 'Admin Mark Attendance has Mark Status column, Status filter, counter bar covering filtered set, and no Not Yet Marked panel', adminMarkPassed, `Header: "${markStatusCol}", Rows: ${filteredAdminRows}, Counter: "${adminCounter}"`);

        await adminContext2.close();

        // =========================================================================
        // TEST 10: Attendance Corrections Approval Flow
        // =========================================================================
        // First, mark student 1 as Present
        const markRes = await fetch(`${BASE_URL}/api/teacher/attendance/bulk`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${teacherToken}` },
            body: JSON.stringify([
                { studentId: studentsList[0].id, session: 'FN', status: 'P', date: new Date().toISOString().split('T')[0] }
            ])
        });
        const markJson = await markRes.json();

        // Find attendance ID
        const gridRes = await fetch(`${BASE_URL}/api/teacher/students/grid?date=${todayStr}&session=FN&sectionId=1`, {
            headers: { 'Authorization': `Bearer ${teacherToken}` }
        });
        const gridData = await gridRes.json();
        const student1Record = (gridData.data || []).find(s => s.id === studentsList[0].id);

        if (student1Record && student1Record.attendanceId) {
            // Teacher requests correction from P to OD
            const requestRes = await fetch(`${BASE_URL}/api/corrections`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${teacherToken}` },
                body: JSON.stringify({
                    attendanceRecordId: student1Record.attendanceId,
                    requestedStatus: 'OD',
                    reason: 'Student was attending Inter-College Symposium'
                })
            });
            const requestData = await requestRes.json();
            const correctionId = requestData.data ? requestData.data.id : null;

            // Admin approves correction
            const approveRes = await fetch(`${BASE_URL}/api/corrections/${correctionId}/approve`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
                body: JSON.stringify({ reviewComment: 'Approved by HoD' })
            });
            const approveData = await approveRes.json();

            // Verify attendance record is now updated to OD
            const verifyGridRes = await fetch(`${BASE_URL}/api/teacher/students/grid?date=${todayStr}&session=FN&sectionId=1`, {
                headers: { 'Authorization': `Bearer ${teacherToken}` }
            });
            const verifyGridData = await verifyGridRes.json();
            const updatedRecord = (verifyGridData.data || []).find(s => s.id === studentsList[0].id);

            const correctionPassed = approveRes.status === 200 && updatedRecord && updatedRecord.status === 'OD';
            record('4.17', 'Attendance Correction flow (Teacher Request -> Admin Approval -> DB Update) functions end-to-end', correctionPassed, `Status after approval: ${updatedRecord ? updatedRecord.status : 'null'}`);
        } else {
            record('4.17', 'Attendance Correction flow', false, 'Could not find attendance record to correct');
        }

        // =========================================================================
        // TEST 11: Zero Browser Console Errors
        // =========================================================================
        const noErrors = errorsLogged.length === 0;
        record('4.18', 'Zero browser console errors throughout all tests', noErrors, `Errors logged: ${errorsLogged.length}`);

    } finally {
        // Institutional reset
        await fetch(`${BASE_URL}/api/admin/settings/SESSION_FN_END`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({ value: '12:30' })
        }).catch(() => {});

        await browser.close();
    }

    console.log('\n=== VERIFICATION SUMMARY ===');
    const allPassed = testResults.every(t => t.passed);
    console.log(`Total Tests: ${testResults.length} | Passed: ${testResults.filter(t => t.passed).length} | Failed: ${testResults.filter(t => !t.passed).length}`);
    if (!allPassed) {
        process.exit(1);
    }
}

runTests().catch(err => {
    console.error('Test execution failed with unhandled exception:', err);
    process.exit(1);
});
