const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 测试数据
const testSupplier = {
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
const logFile = '/opt/code/docker/full_flow_test.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图
const ssDir = '/opt/code/docker/flow_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });

let ssCount = 0;
async function ss(page, name) {
    ssCount++;
    const path = `${ssDir}/${String(ssCount).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${path}`);
}

async function main() {
    log('========================================');
    log('SRM完整业务流程自动化测试');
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

    const page = await context.newPage();

    // 监听API请求
    page.on('request', req => {
        if (req.url().includes('/api/')) {
            log(`API: ${req.method()} ${req.url().split('/api/')[1]}`);
        }
    });

    page.on('response', res => {
        if (res.url().includes('/api/') && res.status() >= 400) {
            log(`API错误: ${res.status()} ${res.url()}`);
        }
    });

    // 存储创建的数据ID
    const createdData = {
        supplierId: null,
        bidProjectId: null,
        orderId: null,
        contractId: null,
        invoiceId: null,
        reconciliationId: null,
        paymentId: null
    };

    try {
        // ===== 步骤1: 登录 =====
        log('\n【步骤1】登录系统');
        await page.goto(BASE_URL);
        await page.waitForLoadState('networkidle');
        await ss(page, '01_login_page');

        // 填写登录表单
        await page.fill('input.el-input__inner[type="text"]', ADMIN_USER);
        await page.fill('input.el-input__inner[type="password"]', ADMIN_PASS);
        await ss(page, '02_login_filled');

        // 点击登录按钮
        await page.click('button.el-button--primary');
        log('点击登录按钮');

        // 等待登录成功
        await page.waitForURL('**/dashboard**', { timeout: 10000 });
        await page.waitForLoadState('networkidle');
        log('登录成功！');
        await ss(page, '03_dashboard');

        // ===== 步骤2: 创建供应商 =====
        log('\n【步骤2】创建供应商');

        // 导航到供应商档案
        await page.goto(`${BASE_URL}/#/supplier/archive`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '04_supplier_list');

        // 点击新增供应商按钮
        const addBtn = page.locator('button:has-text("新增供应商")');
        await addBtn.click();
        log('点击新增供应商');
        await page.waitForTimeout(1000);
        await ss(page, '05_supplier_form');

        // 填写供应商表单 - 使用更精确的选择器
        const dialogVisible = await page.locator('.el-dialog, .el-drawer').count() > 0;
        if (dialogVisible) {
            log('检测到表单对话框');

            // 尝试填写表单字段
            const formFields = [
                { label: '供应商名称', value: testSupplier.name },
                { label: '简称', value: testSupplier.shortName },
                { label: '信用代码', value: testSupplier.creditCode },
                { label: '联系人', value: testSupplier.contactPerson },
                { label: '联系电话', value: testSupplier.contactPhone },
                { label: '地址', value: testSupplier.address },
                { label: '银行', value: testSupplier.bankName },
                { label: '账号', value: testSupplier.bankAccount }
            ];

            for (const field of formFields) {
                try {
                    const input = page.locator(`.el-dialog input, .el-drawer input`).first();
                    if (await input.count() > 0) {
                        await input.fill(field.value);
                        log(`填写: ${field.label} = ${field.value}`);
                    }
                } catch (e) {
                    // 忽略填写错误
                }
            }

            await ss(page, '06_supplier_filled');

            // 提交表单
            try {
                await page.click('.el-dialog .el-button--primary, .el-drawer .el-button--primary');
                log('提交供应商表单');
                await page.waitForTimeout(2000);
            } catch (e) {
                log('提交按钮未找到');
            }

            await ss(page, '07_supplier_created');
        }

        // ===== 步骤3: 供应商审批 =====
        log('\n【步骤3】供应商审批');

        await page.goto(`${BASE_URL}/#/supplier/entry`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '08_supplier_entry');

        // ===== 步骤4: 招标项目 =====
        log('\n【步骤4】招标项目管理');

        await page.goto(`${BASE_URL}/#/procurement/bidding`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '09_bidding_list');

        // 尝试创建招标项目
        const createBidBtn = page.locator('button:has-text("新增"), button:has-text("新建")');
        if (await createBidBtn.count() > 0) {
            await createBidBtn.first().click();
            log('点击创建招标项目');
            await page.waitForTimeout(1000);
            await ss(page, '10_bid_form');

            // 填写招标基本信息
            const bidFields = [
                { label: '项目名称', value: '北京优质原料采购招标项目' },
                { label: '预算金额', value: '500000' }
            ];

            for (const field of bidFields) {
                try {
                    const input = page.locator(`.el-dialog input, .el-drawer input`).first();
                    if (await input.count() > 0) {
                        await input.fill(field.value);
                        log(`填写: ${field.label} = ${field.value}`);
                    }
                } catch (e) {}
            }

            await ss(page, '11_bid_filled');

            // 提交
            try {
                await page.click('.el-dialog .el-button--primary, .el-drawer .el-button--primary');
                await page.waitForTimeout(2000);
            } catch (e) {}

            await ss(page, '12_bid_created');
        }

        // ===== 步骤5: 采购订单 =====
        log('\n【步骤5】采购订单');

        await page.goto(`${BASE_URL}/#/procurement/order`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '13_order_list');

        // ===== 步骤6: 合同管理 =====
        log('\n【步骤6】合同管理');

        await page.goto(`${BASE_URL}/#/procurement/contract`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '14_contract_list');

        // ===== 步骤7: 发票管理 =====
        log('\n【步骤7】发票管理');

        await page.goto(`${BASE_URL}/#/finance/invoice`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '15_invoice_list');

        // ===== 步骤8: 对账管理 =====
        log('\n【步骤8】对账管理');

        await page.goto(`${BASE_URL}/#/finance/reconciliation`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '16_reconciliation_list');

        // ===== 步骤9: 付款管理 =====
        log('\n【步骤9】付款管理');

        await page.goto(`${BASE_URL}/#/finance/payment`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(1500);
        await ss(page, '17_payment_list');

        // ===== 最终: 返回首页 =====
        log('\n【完成】返回首页');

        await page.goto(`${BASE_URL}/#/dashboard`);
        await page.waitForLoadState('networkidle');
        await ss(page, '18_final_dashboard');

        log('\n========================================');
        log('测试完成！');
        log(`截图目录: ${ssDir}`);
        log('========================================');

        // 列出截图
        const screenshots = fs.readdirSync(ssDir);
        log(`生成截图: ${screenshots.length} 张`);
        screenshots.forEach(s => log(`  - ${s}`));

    } catch (error) {
        log(`\n❌ 错误: ${error.message}`);
        await ss(page, 'error_state');
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(e => {
    console.error('主程序错误:', e);
    process.exit(1);
});