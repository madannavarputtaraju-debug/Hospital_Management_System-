const puppeteer = require('puppeteer');
const path = require('path');

const BASE_URL = 'http://localhost:8080';
const SCREENSHOTS_DIR = path.join(__dirname, 'screenshots');

async function login(page, username, password) {
    await page.goto(BASE_URL + '/login', { waitUntil: 'domcontentloaded', timeout: 15000 });
    await page.waitForSelector('input[name="username"]', { timeout: 10000 });
    await page.$eval('input[name="username"]', el => el.value = '');
    await page.type('input[name="username"]', username);
    await page.$eval('input[name="password"]', el => el.value = '');
    await page.type('input[name="password"]', password);
    await page.click('button[type="submit"]');
    await page.waitForNavigation({ waitUntil: 'domcontentloaded', timeout: 15000 });
}

async function screenshot(page, name) {
    await new Promise(r => setTimeout(r, 1000));
    const file = path.join(SCREENSHOTS_DIR, name);
    await page.screenshot({ path: file, fullPage: true });
    console.log('✅ Saved:', name);
}

(async () => {
    const browser = await puppeteer.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-setuid-sandbox'],
        defaultViewport: { width: 1440, height: 900 }
    });
    const page = await browser.newPage();

    try {
        // Patient pages
        await login(page, 'rahul.verma', 'password');
        await screenshot(page, '14_patient_dashboard.png');

        await page.goto(BASE_URL + '/patient/prescriptions', { waitUntil: 'domcontentloaded', timeout: 15000 });
        await screenshot(page, '15_patient_prescriptions.png');

        await page.goto(BASE_URL + '/patient/medical-records', { waitUntil: 'domcontentloaded', timeout: 15000 });
        await screenshot(page, '16_patient_medical_records.png');

        console.log('\n🎉 Done!');
    } catch (err) {
        console.error('❌ Error:', err.message);
    } finally {
        await browser.close();
    }
})();
