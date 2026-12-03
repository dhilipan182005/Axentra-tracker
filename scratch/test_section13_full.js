const puppeteer = require('puppeteer-core');

const CHROME_PATH = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const BASE_URL = 'http://localhost:8080';

async function runTests() {
    console.log('=== SECTION 13 FULL BROWSER & API AUTOMATED VERIFICATION ===\n');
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

    // 0. Ensure target teacher 193 has 0 sections initially
    await fetch(`${BASE_URL}/api/admin/teachers/193/sections`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
        body: JSON.stringify({ sectionIds: [] })
    });

    // Reset FN end time to institutional default (12:30) initially
    await fetch(`${BASE_URL}/api/admin/settings/SESSION_FN_END`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
        body: JSON.stringify({ value: '12:30' })
    });

    // Ensure all 12 students in Section 1 have eveningClassEnabled: true
    const sec1Res = await fetch(`${BASE_URL}/api/admin/students?sectionId=1`, {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    });
    const sec1Data = await sec1Res.json();
    for (const s of sec1Data.data || []) {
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
                eveningClassEnabled: true,
                active: true
            })
        });
    }

    const browser = await puppeteer.launch({
        executablePath: CHROME_PATH,
        headless: 'new',
        args: ['--no-sandbox', '--disable-setuid-sandbox', '--window-size=1280,800']
    });

    const page = await browser.newPage();
    await page.setViewport({ width: 1280, height: 800 });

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
        // ==========================================
        // TEST 13.1: Teacher with 0 Sections Assigned
        // ==========================================
        await page.goto(`${BASE_URL}/login.html`, { waitUntil: 'networkidle2' });
        await page.type('#userId', 'test.teacher@jjcet.ac.in');
        await page.type('#password', 'Teacher@123');
        await Promise.all([
            page.waitForNavigation({ waitUntil: 'networkidle2' }),
            page.click('#login-btn')
        ]);

        await page.waitForSelector('#grid-inline-panel');

        // Verify no alert on load
        const alertVisibleOnLoad = await page.$eval('.alert-box', el => el ? el.style.display !== 'none' && el.innerHTML.trim().length > 0 : false).catch(() => false);
        const panelI2Visible = await page.$eval('#grid-inline-panel', el => el && el.style.display !== 'none').catch(() => false);
        const panelI2Text = await page.$eval('#grid-inline-message', el => el ? el.textContent.trim() : '').catch(() => '');
        const saveBtnDisplay = await page.$eval('#btn-save-attendance', el => el ? el.style.display : 'none').catch(() => 'none');
        const saveBtnVisible131 = saveBtnDisplay !== 'none';

        const test131Passed = !alertVisibleOnLoad && panelI2Visible && panelI2Text.includes('No sections are assigned to your account. Ask the admin to assign sections.') && !saveBtnVisible131;
        record('13.1', 'Teacher with 0 sections assigned shows Panel I2, no alert on load, save button hidden', test131Passed, `I2 text: "${panelI2Text.substring(0, 45)}...", SaveBtn: ${saveBtnDisplay}, Alert on load: ${alertVisibleOnLoad}`);

        // ==========================================
        // TEST 13.2: Admin assigns section, teacher sees it after reload
        // ==========================================
        await fetch(`${BASE_URL}/api/admin/teachers/193/sections`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({ sectionIds: [1] })
        });

        await page.reload({ waitUntil: 'networkidle2' });
        await page.waitForSelector('#filter-section');
        await page.select('#filter-session', 'FN');
        await page.waitForSelector('#student-grid-body tr.grid-row');
        await new Promise(r => setTimeout(r, 400));

        const sectionOptions = await page.$$eval('#filter-section option', opts => opts.map(o => ({ value: o.value, text: o.textContent.trim() })));
        const panelI2TextAfter = await page.$eval('#grid-inline-message', el => el ? el.textContent.trim() : '').catch(() => '');
        const panelI2After = panelI2TextAfter.includes('No sections are assigned to your account. Ask the admin to assign sections.');
        const hasSection = sectionOptions.some(o => o.value === '1');

        record('13.2', 'Assigned section appears in teacher portal after reload, Panel I2 hidden', hasSection && !panelI2After, `Options: ${JSON.stringify(sectionOptions)}`);

        // ==========================================
        // TEST 13.3: Sidebar navigation items switch views cleanly
        // ==========================================
        const views = [
            { linkId: 'nav-my-classes', viewId: 'view-my-classes', hash: '#my-classes' },
            { linkId: 'nav-mark-attendance', viewId: 'view-mark-attendance', hash: '#mark-attendance' },
            { linkId: 'nav-attendance-history', viewId: 'view-attendance-history', hash: '#attendance-history' },
            { linkId: 'nav-reports', viewId: 'view-reports', hash: '#reports' },
            { linkId: 'nav-analysis', viewId: 'view-analysis', hash: '#analysis' },
            { linkId: 'nav-profile', viewId: 'view-profile', hash: '#profile' },
            { linkId: 'nav-dashboard', viewId: 'view-dashboard', hash: '#dashboard' }
        ];

        let navPassed = true;
        for (const v of views) {
            await page.click(`#${v.linkId}`);
            await new Promise(r => setTimeout(r, 200));
            const currentHash = await page.evaluate(() => window.location.hash);
            const isVisible = await page.$eval(`#${v.viewId}`, el => el && el.style.display !== 'none').catch(() => false);
            if (currentHash !== v.hash || !isVisible) {
                navPassed = false;
                console.error(`Nav failure for ${v.linkId}: hash=${currentHash}, visible=${isVisible}`);
            }
        }
        record('13.3', 'All sidebar navigation links toggle views cleanly without blank screen', navPassed);

        // Switch to Mark Attendance view
        await page.click('#nav-mark-attendance');
        await new Promise(r => setTimeout(r, 300));

        // ==========================================
        // TEST 13.4 & 13.5: Session Cards, Closed Session Save Gate and Closed Session Student View
        // ==========================================
        // Currently, FN is 09:00 - 12:30, and current time is 17:40 -> FN is CLOSED
        const sessionCards = await page.$$eval('.session-card', cards => cards.map(c => ({
            id: c.id,
            text: c.textContent.trim().replace(/\s+/g, ' ')
        })));
        console.log('Session cards detected:', sessionCards);

        // Select FN session in filter
        await page.select('#filter-session', 'FN');
        await new Promise(r => setTimeout(r, 500));

        // Save gate check: save button should be disabled with A7 text
        const saveBtnDisabled = await page.$eval('#btn-save-attendance', btn => btn.disabled);
        const saveGateText = await page.$eval('#save-blocked-reason', el => el ? el.textContent.trim() : '');
        const studentRowsCount = await page.$$eval('#student-grid-body tr.grid-row', rows => rows.length);

        const test134Passed = saveBtnDisabled && saveGateText.includes('FN is closed. Saving is allowed from 09:00 to 12:30.');
        record('13.4', 'Closed session disables Save button with exact A7 format', test134Passed, `Gate text: "${saveGateText}", Disabled: ${saveBtnDisabled}`);

        // Test 13.5: Viewing student list is permitted; clicking student triggers A5
        let alertA5Text = '';
        if (studentRowsCount > 0) {
            // Click the first student row
            await page.click('#student-grid-body tr.grid-row:first-child');
            await new Promise(r => setTimeout(r, 300));
            alertA5Text = await page.$eval('.alert-box .alert-text', el => el ? el.textContent.trim() : '').catch(() => '');
        }
        const test135Passed = studentRowsCount === 12 && (alertA5Text.includes('FN closed at 12:30.') || alertA5Text.includes('Marking for FN is closed. It opens at 09:00.'));
        record('13.5', 'Closed session allows viewing student list, clicking triggers exact A5 alert', test135Passed, `Rows: ${studentRowsCount}, Alert: "${alertA5Text}"`);

        // ==========================================
        // TEST 13.6, 13.7, 13.8, 13.9, 13.10: Open Session Marking and Saving
        // ==========================================
        // Enable FN session window by setting SESSION_FN_END to 23:59
        await fetch(`${BASE_URL}/api/admin/settings/SESSION_FN_END`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` },
            body: JSON.stringify({ value: '23:59' })
        });

        // Clear any previous attendance records for Section 1 on today
        const tToken = await getTeacherToken();
        const todayStr = new Date().toISOString().split('T')[0];
        const gridRes = await fetch(`${BASE_URL}/api/teacher/students/grid?date=${todayStr}&session=FN&sectionId=1`, {
            headers: { 'Authorization': `Bearer ${tToken}` }
        });
        const gridData = await gridRes.json();
        if (gridData.data && Array.isArray(gridData.data)) {
            for (const student of gridData.data) {
                if (student.attendanceId) {
                    await fetch(`${BASE_URL}/api/teacher/attendance/${student.attendanceId}`, {
                        method: 'DELETE',
                        headers: { 'Authorization': `Bearer ${tToken}` }
                    });
                }
            }
        }

        // Reload to let teacher dashboard pick up the active FN session
        await page.reload({ waitUntil: 'networkidle2' });
        await page.click('#nav-mark-attendance');
        await new Promise(r => setTimeout(r, 500));
        await page.select('#filter-section', '1');
        await page.select('#filter-session', 'FN');
        await new Promise(r => setTimeout(r, 500));

        // 13.6: Verify 12 students unmarked, yellow rows, counter Total 12 · Present 0 · Absent 0 · Unmarked 12
        const counterBar136 = await page.$eval('#counter-bar', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const yellowRowsCount = await page.$$eval('#student-grid-body tr.row-unmarked', rows => rows.length);
        const test136Passed = yellowRowsCount === 12 && counterBar136.includes('Total 12') && counterBar136.includes('Present 0') && counterBar136.includes('Unmarked 12');
        record('13.6', 'Grid loads 12 students unmarked with yellow rows and accurate counter bar', test136Passed, `Counter: "${counterBar136}", Yellow rows: ${yellowRowsCount}`);

        // 13.7: Click first student -> status cycles to Present, row green, chip Marked, counter updates immediately
        await page.click('#student-grid-body tr.grid-row:first-child');
        await new Promise(r => setTimeout(r, 200));

        const counterBar137 = await page.$eval('#counter-bar', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const greenRowsCount = await page.$$eval('#student-grid-body tr.row-marked', rows => rows.length);
        const firstChip = await page.$eval('#student-grid-body tr.grid-row:first-child .chip-marked', el => el ? el.textContent.trim() : '').catch(() => '');

        const test137Passed = greenRowsCount === 1 && firstChip === 'Marked' && counterBar137.includes('Present 1') && counterBar137.includes('Unmarked 11');
        record('13.7', 'Click student cycles to Present, row turns green, chip displays Marked, counter updates', test137Passed, `Counter: "${counterBar137}", Chip: "${firstChip}"`);

        // 13.8: Status filter "Unmarked" -> shows only 11 unmarked students
        await page.select('#filter-status', 'UNMARKED');
        await new Promise(r => setTimeout(r, 300));
        const filteredUnmarkedRows = await page.$$eval('#student-grid-body tr.grid-row', rows => rows.length);
        const test138Passed = filteredUnmarkedRows === 11;
        record('13.8', 'Status filter "Unmarked" filters grid to only unmarked students', test138Passed, `Filtered rows: ${filteredUnmarkedRows}`);

        // Reset filter to ALL
        await page.select('#filter-status', 'ALL');
        await new Promise(r => setTimeout(r, 300));

        // 13.9: Click Save -> Confirm dialog C2 -> Confirm -> Alert A1 shows correct counts
        await page.click('#btn-save-attendance');
        await page.waitForSelector('.confirm-dialog-overlay', { visible: true });
        const confirmDialogText = await page.$eval('.confirm-dialog-box', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const testC2Passed = confirmDialogText.includes('Save 1 present, 0 absent, 0 on duty?') && (confirmDialogText.includes('11 students stay unmarked') || confirmDialogText.includes('11 student(s) stay(s) unmarked'));

        // Click confirm in modal
        await page.click('#confirm-btn-ok');
        await new Promise(r => setTimeout(r, 600));

        const alertA1Text = await page.$eval('.alert-box .alert-text', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '').catch(() => '');
        const testA1Passed = alertA1Text.includes('Saved 1 student') && alertA1Text.includes('11 student');
        record('13.9', 'Save 1 student displays exact C2 confirm dialog and A1 alert message', testC2Passed && testA1Passed, `Confirm: "${confirmDialogText}", Alert: "${alertA1Text}"`);

        // 13.10: Mark 10 Present, 1 Absent, leave 1 Unmarked -> Save -> Counter bar: Total 12 · Present 10 · Absent 1 · Unmarked 1
        // Row 1 is already Present. Let's click rows 2 to 10 once (Present). Row 11: click twice (Absent: P -> A). Row 12: left unmarked.
        const rowHandles = await page.$$('#student-grid-body tr.grid-row');
        for (let i = 1; i < 10; i++) {
            await rowHandles[i].click();
            await new Promise(r => setTimeout(r, 100));
        }
        // Row 10 (index 10 is the 11th student): click twice (P then A)
        await rowHandles[10].click();
        await new Promise(r => setTimeout(r, 100));
        await rowHandles[10].click();
        await new Promise(r => setTimeout(r, 100));

        // Click Save
        await page.click('#btn-save-attendance');
        await page.waitForSelector('.confirm-dialog-overlay', { visible: true });
        const confirmDialog10 = await page.$eval('.confirm-dialog-box', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        await page.click('#confirm-btn-ok');
        await new Promise(r => setTimeout(r, 800));

        const counterBar1310 = await page.$eval('#counter-bar', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const test1310CounterPassed = counterBar1310.includes('Total 12') && counterBar1310.includes('Present 10') && counterBar1310.includes('Absent 1') && counterBar1310.includes('Unmarked 1');

        // Reload page to verify persistence
        await page.reload({ waitUntil: 'networkidle2' });
        await page.click('#nav-mark-attendance');
        await new Promise(r => setTimeout(r, 500));
        await page.select('#filter-section', '1');
        await page.select('#filter-session', 'FN');
        await new Promise(r => setTimeout(r, 500));

        const counterBarAfterReload = await page.$eval('#counter-bar', el => el ? el.textContent.trim().replace(/\s+/g, ' ') : '');
        const greenAfterReload = await page.$$eval('#student-grid-body tr.row-present', rows => rows.length);
        const redAfterReload = await page.$$eval('#student-grid-body tr.row-absent', rows => rows.length);
        const yellowAfterReload = await page.$$eval('#student-grid-body tr.row-unmarked', rows => rows.length);

        const test1310Passed = test1310CounterPassed &&
            counterBarAfterReload.includes('Total 12') && counterBarAfterReload.includes('Present 10') && counterBarAfterReload.includes('Absent 1') && counterBarAfterReload.includes('Unmarked 1') &&
            greenAfterReload === 10 && redAfterReload === 1 && yellowAfterReload === 1;

        record('13.10', '10 Present, 1 Absent, 1 Unmarked persists accurately after full reload with correct colors', test1310Passed, `Reload Counter: "${counterBarAfterReload}", Green: ${greenAfterReload}, Red: ${redAfterReload}, Yellow: ${yellowAfterReload}`);

        // ==========================================
        // TEST 13.12: Partial Save Alert A2
        // ==========================================
        // Post via API 1 valid student (id 1) and 1 student from unassigned section (id 34)
        const partialRes = await fetch(`${BASE_URL}/api/teacher/attendance/bulk`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${tToken}` },
            body: JSON.stringify([
                { studentId: 1, session: 'FN', status: 'P', date: todayStr },
                { studentId: 34, session: 'FN', status: 'P', date: todayStr }
            ])
        });
        const partialData = await partialRes.json();
        const test1312Passed = partialData.data.savedCount === 1 && partialData.data.totalSubmitted === 2 && partialData.data.rejected.length === 1 && partialData.data.rejected[0].registerNo === '811323901278';
        record('13.12', 'Partial save returns accurate counts and rejected student list for A2', test1312Passed, `Saved: ${partialData.data.savedCount}/${partialData.data.totalSubmitted}, Rejected: ${JSON.stringify(partialData.data.rejected)}`);

        // ==========================================
        // TEST 13.14: Submitting only unassigned student rejected with 403 Forbidden
        // ==========================================
        const unauthRes = await fetch(`${BASE_URL}/api/teacher/attendance/bulk`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${tToken}` },
            body: JSON.stringify([
                { studentId: 34, session: 'FN', status: 'P', date: todayStr }
            ])
        });
        const test1314Passed = unauthRes.status === 403;
        record('13.14', 'Direct API submission of unassigned section student rejected with 403 Forbidden', test1314Passed, `HTTP Status: ${unauthRes.status}`);

        // ==========================================
        // TEST 13.16: Admin dashboard loads and charts render
        // ==========================================
        // Clear auth tokens before navigating to login as admin
        await page.evaluate(() => { localStorage.clear(); sessionStorage.clear(); });
        await page.goto(`${BASE_URL}/login.html`, { waitUntil: 'networkidle2' });
        await page.waitForSelector('#userId');
        await page.type('#userId', 'ADMIN001');
        await page.type('#password', 'Jjcet@PlacementCell');
        await Promise.all([
            page.waitForNavigation({ waitUntil: 'networkidle2' }),
            page.click('#login-btn')
        ]);

        await new Promise(r => setTimeout(r, 1000));
        const chartsPresent = await page.$$eval('canvas', canvases => canvases.length);
        const test1316Passed = windowLocationMatches(page.url(), 'admin-dashboard.html') && chartsPresent >= 1;
        record('13.16', 'Admin dashboard loads and charts display without regression', test1316Passed, `Canvas count: ${chartsPresent}, URL: ${page.url()}`);

        function windowLocationMatches(url, fragment) {
            return url.includes(fragment);
        }

        // ==========================================
        // TEST 13.17: Console errors = 0
        // ==========================================
        const test1317Passed = errorsLogged.length === 0;
        record('13.17', 'Zero browser console errors logged during all user workflows', test1317Passed, `Errors count: ${errorsLogged.length}`);

    } finally {
        // Reset SESSION_FN_END back to 12:30 institutional default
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
