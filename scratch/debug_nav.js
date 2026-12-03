const puppeteer = require('puppeteer-core');
const CHROME_PATH = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';

async function debug() {
    const browser = await puppeteer.launch({
        executablePath: CHROME_PATH,
        headless: 'new',
        args: ['--no-sandbox', '--window-size=1280,850']
    });
    const page = await browser.newPage();
    await page.setViewport({ width: 1280, height: 850 });

    page.on('console', msg => console.log('PAGE LOG:', msg.type(), msg.text()));
    page.on('pageerror', err => console.log('PAGE ERROR:', err.message));

    await page.goto('http://localhost:8080/login.html');
    await page.type('#userId', 'test.teacher@jjcet.ac.in');
    await page.type('#password', 'Teacher@123');
    await Promise.all([
        page.waitForNavigation(),
        page.click('#login-btn')
    ]);

    await page.waitForSelector('#sidebar-menu');

    const navInfo = await page.$eval('#nav-my-classes', el => ({
        text: el.textContent,
        offsetParent: el.offsetParent !== null,
        clientRect: el.getBoundingClientRect()
    }));
    console.log('NAV INFO:', navInfo);

    // Click it via evaluate or click
    await page.evaluate(() => document.getElementById('nav-my-classes').click());
    await new Promise(r => setTimeout(r, 1500));

    const html = await page.$eval('#view-my-classes', el => el.outerHTML);
    console.log('MY CLASSES HTML AFTER CLICK:\n', html);

    const btnCount = await page.$$eval('.btn-open-class', btns => btns.length);
    console.log('BUTTON COUNT:', btnCount);

    await browser.close();
}
debug().catch(console.error);
