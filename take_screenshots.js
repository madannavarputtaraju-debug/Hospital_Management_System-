const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');

const BASE_URL = 'http://localhost:8080';
const SCREENSHOTS_DIR = path.join(__dirname, 'screenshots');

if (!fs.existsSync(SCREENSHOTS_DIR)) fs.mkdirSync(SCREENSHOTS_DIR, { recursive: true });

async function login(page, username, password) {
    await page.goto(BASE_URL + '/login', { waitUntil: 'networkidle2' });
    await page.waitForSelector('input[name="username"]', { timeout: 10000 });
    await page.$eval('input[name="username"]', el => el.value = '');
    await page.type('input[name="username"]', username);
    await page.$eval('input[name="password"]', el => el.value = '');
    await page.type('input[name="password"]', password);
    await page.click('button[type="submit"]');
    await page.waitForNavigation({ waitUntil: 'networkidle2', timeout: 10000 });
}

async function logout(page) {
    try {
        await page.goto(BASE_URL + '/logout', { waitUntil: 'networkidle2', timeout: 8000 });
    } catch (e) { /* ignore */ }
}

async function screenshot(page, name) {
    // wait a bit for animations
    await new Promise(r => setTimeout(r, 800));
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
        // 1. Login Page
        await page.goto(BASE_URL + '/login', { waitUntil: 'networkidle2' });
        await screenshot(page, '01_login.png');

        // 2. Register Page
        await page.goto(BASE_URL + '/register', { waitUntil: 'networkidle2' });
        await screenshot(page, '02_register.png');

        // 3. Admin Dashboard
        await login(page, 'admin', 'password');
        await screenshot(page, '03_admin_dashboard.png');

        await page.goto(BASE_URL + '/admin/doctors', { waitUntil: 'networkidle2' });
        await screenshot(page, '04_admin_doctors.png');

        await page.goto(BASE_URL + '/admin/patients', { waitUntil: 'networkidle2' });
        await screenshot(page, '05_admin_patients.png');

        await page.goto(BASE_URL + '/admin/appointments', { waitUntil: 'networkidle2' });
        await screenshot(page, '06_admin_appointments.png');

        await page.goto(BASE_URL + '/admin/departments', { waitUntil: 'networkidle2' });
        await screenshot(page, '07_admin_departments.png');

        await page.goto(BASE_URL + '/admin/receptionists', { waitUntil: 'networkidle2' });
        await screenshot(page, '08_admin_receptionists.png');

        await logout(page);

        // 4. Doctor Dashboard
        await login(page, 'dr.arjun', 'password');
        await screenshot(page, '09_doctor_dashboard.png');

        await page.goto(BASE_URL + '/doctor/patients', { waitUntil: 'networkidle2' });
        await screenshot(page, '10_doctor_patients.png');

        await page.goto(BASE_URL + '/doctor/schedule', { waitUntil: 'networkidle2' });
        await screenshot(page, '11_doctor_schedule.png');

        await logout(page);

        // 5. Receptionist Dashboard
        await login(page, 'priya.sharma', 'password');
        await screenshot(page, '12_receptionist_dashboard.png');

        await page.goto(BASE_URL + '/receptionist/appointments', { waitUntil: 'networkidle2' });
        await screenshot(page, '13_receptionist_appointments.png');

        await logout(page);

        // 6. Patient Dashboard
        await login(page, 'rahul.verma', 'password');
        await screenshot(page, '14_patient_dashboard.png');

        await page.goto(BASE_URL + '/patient/prescriptions', { waitUntil: 'networkidle2' });
        await screenshot(page, '15_patient_prescriptions.png');

        await page.goto(BASE_URL + '/patient/medical-records', { waitUntil: 'networkidle2' });
        await screenshot(page, '16_patient_medical_records.png');

        await logout(page);

        console.log('\n🎉 All screenshots saved to:', SCREENSHOTS_DIR);
    } catch (err) {
        console.error('❌ Error:', err.message);
    } finally {
        await browser.close();
    }
})();
