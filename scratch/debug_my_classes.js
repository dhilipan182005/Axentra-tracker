const puppeteer = require('puppeteer-core');
const CHROME_PATH = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';

async function debug() {
    const browser = await puppeteer.launch({
        executablePath: CHROME_PATH,
        headless: 'new',
        args: ['--no-sandbox']
    });
    const page = await browser.newPage();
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
    await page.click('a[href="#my-classes"]');
    await new Promise(r => setTimeout(r, 2000));

    const html = await page.$eval('#view-my-classes', el => el.outerHTML);
    console.log('MY CLASSES HTML:\n', html);
    await browser.close();
}
debug().catch(console.error);
