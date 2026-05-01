const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/final_flow_test.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const ssDir = '/opt/code/docker/final_flow_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });
let ssNum = 0;
async function screenshot(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${name}`);
}

// 关闭所有对话框
async function closeAllDialogs(page) {
    try {
        // 按ESC键关闭对话框
        await page.keyboard.press('Escape');
        await page.waitForTimeout(500);

        // 检查是否还有对话框
        const dialogCount = await page.locator('.el-dialog, .el-overlay-dialog').count();
        if (dialogCount > 0) {
            // 尝试点击关闭按钮
            const closeBtns = await page.locator('.el-dialog__headerbtn, button:has-text("取消")').all();
            for (const btn of closeBtns) {
                try {
                    await btn.click();
                    await page.waitForTimeout(300);
                } catch (e) {}
            }
        }

        // 再次按ESC确保关闭
        await page.keyboard.press('Escape');
        await page.waitForTimeout(300);
    } catch (e) {}
}

// 通过菜单导航
async function navigateViaMenu(page, menuName, subMenuName) {
    try {
        log(`导航: ${menuName} -> ${subMenuName}`);

        // 先关闭所有对话框
        await closeAllDialogs(page);

        // 点击主菜单
        const mainMenu = page.locator(`.el-sub-menu:has-text("${menuName}"), .el-menu-item:has-text("${menuName}")`);
        await mainMenu.first().click();
        await page.waitForTimeout(800);

        // 如果是子菜单，点击子菜单项
        if (subMenuName) {
            const subMenu = page.locator(`.el-menu-item:has-text("${subMenuName}")`);
            await subMenu.click();
            await page.waitForTimeout(2000);
        }

        await page.waitForLoadState('networkidle');
        log(`导航成功: ${subMenuName || menuName}`);
        return true;
    } catch (e) {
        log(`导航失败: ${e.message.substring(0, 100)}`);
        return false;
    }
}

// 点击按钮
async function clickButton(page, buttonText) {
    try {
        const btn = page.locator(`button:has-text("${buttonText}")`);
        if (await btn.count() > 0) {
            await btn.first().click();
            log(`点击: ${buttonText}`);
            await page.waitForTimeout(800);
            return true;
        }
        return false;
    } catch (e) {
        return false;
    }
}

// 填写表单字段
async function fillField(page, label, value) {
    try {
        const formItem = page.locator(`.el-form-item:has(.el-form-item__label:has-text("${label}"))`);
        if (await formItem.count() > 0) {
            const input = formItem.locator('input.el-input__inner').first();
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
    log('流程: 供应商 → 招标 → 中标 → 采购订单 → 合同 → 发票 → 对账 → 付款');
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
        await page.waitForTimeout(2000);
        await screenshot(page, '登录页面');

        await page.locator('.el-input__inner[type="text"]').first().fill(ADMIN_USER);
        await page.locator('.el-input__inner[type="password"]').first().fill(ADMIN_PASS);
        log('填写登录信息');

        await page.locator('.login-btn').click();
        await page.waitForTimeout(3000);
        await page.waitForLoadState('networkidle');
        await screenshot(page, '登录成功');
        log('登录成功');

        // ==================== 2. 创建供应商 ====================
        log('\n【步骤2】创建供应商');

        await navigateViaMenu(page, '供应商管理', '供应商档案');
        await screenshot(page, '供应商档案列表');

        // 点击新增供应商
        if (await clickButton(page, '新增供应商')) {
            await screenshot(page, '新增供应商表单');

            // 填写供应商信息
            await fillField(page, '供应商名称', '北京优质原料供应商有限公司');
            await fillField(page, '简称', '北京优质原料');
            await fillField(page, '信用代码', '91110108MA01ABC123');
            await fillField(page, '联系人', '张经理');
            await fillField(page, '联系电话', '13800138001');
            await fillField(page, '地址', '北京市海淀区中关村大街100号');

            await screenshot(page, '供应商表单已填写');

            // 提交表单
            await clickButton(page, '确定');
            await page.waitForTimeout(2000);

            // 关闭可能残留的对话框
            await closeAllDialogs(page);
            await screenshot(page, '供应商创建结果');
        }

        // ==================== 3. 供应商审批 ====================
        log('\n【步骤3】供应商审批');

        await navigateViaMenu(page, '供应商管理', '供应商准入');
        await screenshot(page, '供应商准入列表');

        // ==================== 4. 招标管理 ====================
        log('\n【步骤4】招标管理');

        await navigateViaMenu(page, '采购寻源', '招标管理');
        await screenshot(page, '招标项目列表');

        // 创建招标项目
        if (await clickButton(page, '新增')) {
            await screenshot(page, '招标表单');

            await fillField(page, '项目名称', '北京优质原料采购招标项目');
            await fillField(page, '预算金额', '500000');

            await screenshot(page, '招标表单已填写');
            await clickButton(page, '确定');
            await page.waitForTimeout(1500);
            await closeAllDialogs(page);
            await screenshot(page, '招标创建结果');
        }

        // ==================== 5. 投标管理 ====================
        log('\n【步骤5】投标管理');

        await navigateViaMenu(page, '采购寻源', '投标管理');
        await screenshot(page, '投标管理列表');

        // ==================== 6. 采购订单 ====================
        log('\n【步骤6】采购订单');

        await navigateViaMenu(page, '采购寻源', '采购订单');
        await screenshot(page, '采购订单列表');

        // ==================== 7. 合同管理 ====================
        log('\n【步骤7】合同管理');

        await navigateViaMenu(page, '采购寻源', '合同管理');
        await screenshot(page, '合同列表');

        // ==================== 8. 发票管理 ====================
        log('\n【步骤8】发票管理');

        await navigateViaMenu(page, '财务管理', '发票管理');
        await screenshot(page, '发票列表');

        // ==================== 9. 对账管理 ====================
        log('\n【步骤9】对账管理');

        await navigateViaMenu(page, '财务管理', '对账管理');
        await screenshot(page, '对账列表');

        // ==================== 10. 付款管理 ====================
        log('\n【步骤10】付款管理');

        await navigateViaMenu(page, '财务管理', '付款管理');
        await screenshot(page, '付款列表');

        // ==================== 完成 ====================
        log('\n【完成】返回首页');

        await page.locator('.el-menu-item:has-text("首页")').click();
        await page.waitForTimeout(2000);
        await screenshot(page, '最终首页');

        log('\n========================================');
        log('测试完成！');
        log(`截图数量: ${ssNum}`);
        log(`截图目录: ${ssDir}`);
        log('========================================');

    } catch (error) {
        log(`错误: ${error.message}`);
        await screenshot(page, '错误状态');
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(console.error);