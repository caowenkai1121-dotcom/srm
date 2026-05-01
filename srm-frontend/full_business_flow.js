const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/business_flow.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图
const ssDir = '/opt/code/docker/business_flow_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });
let ssNum = 0;
async function ss(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${name}`);
}

// 安全点击
async function safeClick(page, selectors, desc, timeout = 5000) {
    for (const sel of selectors) {
        try {
            const el = page.locator(sel);
            if (await el.count() > 0) {
                await el.first().click({ timeout });
                log(`点击成功: ${desc}`);
                return true;
            }
        } catch (e) {
            // 继续尝试下一个选择器
        }
    }
    log(`未找到: ${desc}`);
    return false;
}

// 安全填写
async function safeFill(page, label, value) {
    try {
        // 通过标签找输入框
        const formItem = page.locator(`.el-form-item:has(.el-form-item__label:has-text("${label}"))`);
        if (await formItem.count() > 0) {
            const input = formItem.locator('.el-input__inner, input').first();
            await input.fill(value);
            log(`填写 ${label}: ${value}`);
            return true;
        }
    } catch (e) {}
    return false;
}

async function main() {
    log('========================================');
    log('SRM完整业务流程浏览器自动化测试');
    log('========================================');

    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-dev-shm-usage']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        locale: 'zh-CN'
    });

    const page = await context.newPage();

    // 监听API
    page.on('request', req => {
        if (req.url().includes('/api/')) {
            const apiPath = req.url().split('/api')[1]?.split('?')[0];
            log(`API: ${req.method()} ${apiPath}`);
        }
    });

    try {
        // ==================== 1. 登录 ====================
        log('\n【步骤1】登录系统');
        await page.goto(BASE_URL);
        await page.waitForLoadState('domcontentloaded');
        await page.waitForTimeout(2000);
        await ss(page, '登录页面');

        // 填写登录表单
        await page.locator('.el-input__inner[type="text"]').first().fill(ADMIN_USER);
        await page.locator('.el-input__inner[type="password"]').first().fill(ADMIN_PASS);
        log('填写登录信息');

        // 点击登录
        await page.locator('.login-btn').click();
        log('点击登录');

        await page.waitForTimeout(3000);
        await page.waitForLoadState('networkidle');
        await ss(page, '登录成功');

        // ==================== 2. 供应商管理 ====================
        log('\n【步骤2】供应商管理');

        await page.goto(`${BASE_URL}/#/supplier/archive`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(3000);
        await ss(page, '供应商档案列表');

        // 尝试点击新增供应商
        const addSupplierSelectors = [
            'button:has-text("新增供应商")',
            '.header-right button.el-button--primary',
            'button:has-text("新增")'
        ];

        if (await safeClick(page, addSupplierSelectors, '新增供应商按钮')) {
            await page.waitForTimeout(1500);
            await ss(page, '新增供应商表单');

            // 检查是否有对话框
            const dialogVisible = await page.locator('.el-dialog').count() > 0;
            if (dialogVisible) {
                log('检测到供应商表单对话框');

                // 填写表单
                await safeFill(page, '供应商名称', '北京优质原料供应商有限公司');
                await safeFill(page, '简称', '北京优质原料');
                await safeFill(page, '信用代码', '91110108MA01ABC123');
                await safeFill(page, '联系人', '张经理');
                await safeFill(page, '联系电话', '13800138001');

                await ss(page, '供应商表单已填写');

                // 提交
                await safeClick(page, ['.el-dialog .el-button--primary:has-text("确定")', '.el-dialog button:has-text("提交")'], '提交按钮');
                await page.waitForTimeout(2000);
                await ss(page, '供应商创建结果');
            }
        }

        // ==================== 3. 供应商准入审批 ====================
        log('\n【步骤3】供应商准入审批');

        await page.goto(`${BASE_URL}/#/supplier/entry`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '供应商准入列表');

        // ==================== 4. 招标管理 ====================
        log('\n【步骤4】招标管理');

        await page.goto(`${BASE_URL}/#/procurement/bidding`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '招标项目列表');

        // 尝试创建招标项目
        if (await safeClick(page, ['button:has-text("新增")', 'button:has-text("新建招标")'], '新建招标按钮')) {
            await page.waitForTimeout(1000);
            await ss(page, '招标表单');

            await safeFill(page, '项目名称', '北京优质原料采购招标项目');
            await safeFill(page, '预算金额', '500000');

            await safeClick(page, ['.el-dialog .el-button--primary'], '提交招标');
            await page.waitForTimeout(1500);
            await ss(page, '招标创建结果');
        }

        // ==================== 5. 投标管理 ====================
        log('\n【步骤5】投标管理');

        await page.goto(`${BASE_URL}/#/procurement/tender`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '投标管理列表');

        // ==================== 6. 采购订单 ====================
        log('\n【步骤6】采购订单');

        await page.goto(`${BASE_URL}/#/procurement/order`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '采购订单列表');

        // ==================== 7. 合同管理 ====================
        log('\n【步骤7】合同管理');

        await page.goto(`${BASE_URL}/#/procurement/contract`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '合同列表');

        // ==================== 8. 发票管理 ====================
        log('\n【步骤8】发票管理');

        await page.goto(`${BASE_URL}/#/finance/invoice`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '发票列表');

        // ==================== 9. 对账管理 ====================
        log('\n【步骤9】对账管理');

        await page.goto(`${BASE_URL}/#/finance/reconciliation`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '对账列表');

        // ==================== 10. 付款管理 ====================
        log('\n【步骤10】付款管理');

        await page.goto(`${BASE_URL}/#/finance/payment`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        await ss(page, '付款列表');

        // ==================== 完成 ====================
        log('\n【完成】测试结束');

        await page.goto(`${BASE_URL}/#/dashboard`);
        await page.waitForLoadState('networkidle');
        await ss(page, '最终首页');

        log('\n========================================');
        log('测试完成！');
        log(`截图数量: ${ssNum}`);
        log(`截图目录: ${ssDir}`);
        log('========================================');

    } catch (error) {
        log(`错误: ${error.message}`);
        try {
            await ss(page, '错误状态');
        } catch (e) {}
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(console.error);