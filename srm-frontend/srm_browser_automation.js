const { chromium } = require('playwright');
const fs = require('fs');

// 测试配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 测试数据
const supplierData = {
    name: '北京优质原料供应商有限公司',
    shortName: '北京优质原料',
    creditCode: '91110108MA01ABC123',
    contactPerson: '张经理',
    contactPhone: '13800138001',
    address: '北京市海淀区中关村大街100号',
    bankName: '中国工商银行北京分行',
    bankAccount: '0200001234567890'
};

// 日志
const logFile = '/opt/code/docker/browser_automation.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const screenshotDir = '/opt/code/docker/screenshots';
if (!fs.existsSync(screenshotDir)) {
    fs.mkdirSync(screenshotDir, { recursive: true });
}

async function saveScreenshot(page, name) {
    const path = `${screenshotDir}/${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图保存: ${path}`);
}

// 等待并查找元素
async function waitAndClick(page, selector, timeout = 5000) {
    try {
        await page.waitForSelector(selector, { timeout });
        await page.click(selector);
        return true;
    } catch (e) {
        log(`点击失败: ${selector} - ${e.message}`);
        return false;
    }
}

async function waitAndFill(page, selector, value, timeout = 5000) {
    try {
        await page.waitForSelector(selector, { timeout });
        await page.fill(selector, value);
        return true;
    } catch (e) {
        log(`填写失败: ${selector} - ${e.message}`);
        return false;
    }
}

// 主测试流程
async function main() {
    log('========================================');
    log('SRM系统浏览器自动化测试开始');
    log('========================================');

    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-dev-shm-usage', '--disable-gpu']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        locale: 'zh-CN',
        acceptDownloads: true
    });

    // 监听网络请求
    context.on('request', req => {
        if (req.url().includes('/api/')) {
            log(`API请求: ${req.method()} ${req.url()}`);
        }
    });

    context.on('response', res => {
        if (res.url().includes('/api/') && res.status() >= 400) {
            log(`API错误: ${res.status()} ${res.url()}`);
        }
    });

    const page = await context.newPage();

    try {
        // ====== 第1步：登录 ======
        log('\n【步骤1】登录系统');
        await page.goto(BASE_URL);
        await page.waitForLoadState('networkidle');
        log(`访问首页: ${BASE_URL}`);
        await saveScreenshot(page, '01_home');

        // 检查是否需要登录
        const currentUrl = page.url();
        log(`当前URL: ${currentUrl}`);

        if (currentUrl.includes('/login') || !currentUrl.includes('/dashboard')) {
            log('需要登录...');

            // 查找登录表单
            await page.waitForTimeout(1000);

            // 尝试多种方式找到用户名输入框
            const usernameSelectors = [
                'input[placeholder*="用户名"]',
                'input[placeholder*="账号"]',
                'input[name="username"]',
                'input[type="text"]',
                '.login-container input[type="text"]'
            ];

            let filled = false;
            for (const sel of usernameSelectors) {
                if (await waitAndFill(page, sel, ADMIN_USER)) {
                    log(`用户名输入框: ${sel}`);
                    filled = true;
                    break;
                }
            }

            // 输入密码
            const passwordSelectors = [
                'input[placeholder*="密码"]',
                'input[name="password"]',
                'input[type="password"]',
                '.login-container input[type="password"]'
            ];

            for (const sel of passwordSelectors) {
                if (await waitAndFill(page, sel, ADMIN_PASS)) {
                    log(`密码输入框: ${sel}`);
                    break;
                }
            }

            await saveScreenshot(page, '02_login_filled');

            // 点击登录
            const loginSelectors = [
                'button[type="submit"]',
                'button:has-text("登录")',
                'button:has-text("Login")',
                '.login-btn',
                '.login-container button'
            ];

            for (const sel of loginSelectors) {
                if (await waitAndClick(page, sel)) {
                    log(`点击登录按钮: ${sel}`);
                    break;
                }
            }

            // 等待登录成功
            await page.waitForTimeout(3000);
            await page.waitForLoadState('networkidle');

            const newUrl = page.url();
            log(`登录后URL: ${newUrl}`);
            await saveScreenshot(page, '03_after_login');

            if (newUrl.includes('/dashboard') || newUrl.includes('/#/')) {
                log('登录成功！');
            } else {
                log('登录可能失败，继续尝试...');
            }
        }

        // ====== 第2步：供应商管理 ======
        log('\n【步骤2】供应商管理');

        // 导航到供应商档案页面
        log('导航到供应商档案...');
        await page.goto(`${BASE_URL}/#/supplier/archive`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        await saveScreenshot(page, '04_supplier_archive');

        // 查找新增按钮
        const addBtnSelectors = [
            'button:has-text("新增")',
            'button:has-text("新建")',
            'button:has-text("添加")',
            '.el-button--primary',
            '[data-action="add"]'
        ];

        let clickedAdd = false;
        for (const sel of addBtnSelectors) {
            if (await waitAndClick(page, sel)) {
                log(`点击新增按钮: ${sel}`);
                clickedAdd = true;
                break;
            }
        }

        if (clickedAdd) {
            await page.waitForTimeout(1500);
            await saveScreenshot(page, '05_supplier_form');

            // 填写供应商表单
            log('填写供应商信息...');

            const formFields = {
                'input[placeholder*="供应商名称"]': supplierData.name,
                'input[placeholder*="简称"]': supplierData.shortName,
                'input[placeholder*="信用代码"]': supplierData.creditCode,
                'input[placeholder*="联系人"]': supplierData.contactPerson,
                'input[placeholder*="联系电话"]': supplierData.contactPhone,
                'input[placeholder*="地址"]': supplierData.address,
                'input[placeholder*="银行"]': supplierData.bankName,
                'input[placeholder*="账号"]': supplierData.bankAccount
            };

            for (const [sel, val] of Object.entries(formFields)) {
                await waitAndFill(page, sel, val);
            }

            await saveScreenshot(page, '06_supplier_filled');

            // 点击提交
            const submitSelectors = [
                'button:has-text("提交")',
                'button:has-text("保存")',
                'button:has-text("确定")',
                '.el-dialog button.el-button--primary'
            ];

            for (const sel of submitSelectors) {
                if (await waitAndClick(page, sel)) {
                    log(`点击提交按钮: ${sel}`);
                    break;
                }
            }

            await page.waitForTimeout(2000);
            await saveScreenshot(page, '07_supplier_created');
        }

        // ====== 第3步：招标管理 ======
        log('\n【步骤3】招标管理');

        await page.goto(`${BASE_URL}/#/procurement/bidding`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到招标管理');
        await saveScreenshot(page, '08_bidding_list');

        // ====== 第4步：采购订单 ======
        log('\n【步骤4】采购订单');

        await page.goto(`${BASE_URL}/#/procurement/order`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到采购订单');
        await saveScreenshot(page, '09_order_list');

        // ====== 第5步：合同管理 ======
        log('\n【步骤5】合同管理');

        await page.goto(`${BASE_URL}/#/procurement/contract`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到合同管理');
        await saveScreenshot(page, '10_contract_list');

        // ====== 第6步：财务管理 ======
        log('\n【步骤6】财务管理');

        await page.goto(`${BASE_URL}/#/finance/invoice`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到发票管理');
        await saveScreenshot(page, '11_invoice_list');

        await page.goto(`${BASE_URL}/#/finance/reconciliation`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到对账管理');
        await saveScreenshot(page, '12_reconciliation_list');

        await page.goto(`${BASE_URL}/#/finance/payment`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        log('导航到付款管理');
        await saveScreenshot(page, '13_payment_list');

        // ====== 第7步：返回首页 ======
        log('\n【步骤7】返回首页');

        await page.goto(`${BASE_URL}/#/dashboard`);
        await page.waitForTimeout(2000);
        await page.waitForLoadState('networkidle');
        await saveScreenshot(page, '14_dashboard_final');

        log('\n========================================');
        log('测试完成！所有截图已保存');
        log(`截图目录: ${screenshotDir}`);
        log('========================================');

        // 列出所有截图
        const screenshots = fs.readdirSync(screenshotDir);
        log(`生成截图数量: ${screenshots.length}`);
        screenshots.forEach(s => log(`  - ${s}`));

    } catch (error) {
        log(`\n❌ 错误: ${error.message}`);
        log(error.stack);
        await saveScreenshot(page, 'error_final');
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(e => {
    console.error('主程序错误:', e);
    process.exit(1);
});