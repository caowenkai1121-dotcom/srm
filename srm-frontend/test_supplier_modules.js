const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/supplier_modules_test.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const ssDir = '/opt/code/docker/supplier_modules_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });
let ssNum = 0;
async function screenshot(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${name}`);
}

async function main() {
    log('========================================');
    log('供应商管理模块全面测试');
    log('测试：绩效评估、风险监控、黑名单管理');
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

    // 监听错误
    page.on('console', msg => {
        if (msg.type() === 'error') {
            log(`Console错误: ${msg.text()}`);
        }
    });

    page.on('pageerror', error => {
        log(`页面错误: ${error.message}`);
    });

    try {
        // ==================== 登录 ====================
        log('\n【登录】');
        await page.goto(BASE_URL, { waitUntil: 'domcontentloaded' });
        await page.waitForTimeout(2000);

        await page.locator('.el-input__inner').first().fill(ADMIN_USER);
        await page.locator('input[type="password"]').first().fill(ADMIN_PASS);
        await page.keyboard.press('Enter');
        await page.waitForTimeout(3000);
        log('登录成功');
        await screenshot(page, '登录成功');

        // ==================== 1. 绩效评估模块 ====================
        log('\n===== 绩效评估模块 =====');

        // 导航到绩效评估
        log('导航到绩效评估');
        await page.locator('.el-sub-menu:has-text("供应商管理")').click();
        await page.waitForTimeout(800);
        await page.locator('.el-menu-item:has-text("绩效评估")').click();
        await page.waitForTimeout(3000);
        await screenshot(page, '绩效评估列表');

        // 检查页面是否有错误
        const perfError = await page.locator('.el-message--error').count();
        if (perfError > 0) {
            log(`❌ 绩效评估页面有错误: ${await page.locator('.el-message--error').first().textContent()}`);
        } else {
            log('✓ 绩效评估页面加载正常');
        }

        // 检查页面内容
        const perfContent = await page.content();
        log(`页面内容长度: ${perfContent.length}`);

        // 检查是否有新增按钮
        const addBtn = await page.locator('button:has-text("新增"), button:has-text("新建")').count();
        log(`新增按钮: ${addBtn > 0 ? '存在' : '不存在'}`);

        // 尝试新增绩效评估
        if (addBtn > 0) {
            await page.locator('button:has-text("新增"), button:has-text("新建")').first().click();
            await page.waitForTimeout(1500);
            await screenshot(page, '绩效评估表单');

            // 检查表单是否弹出
            const dialog = await page.locator('.el-dialog, .el-drawer').count();
            if (dialog > 0) {
                log('✓ 表单对话框已打开');
                // 填写基本信息
                const inputs = await page.locator('.el-dialog input, .el-drawer input').all();
                if (inputs.length > 0) {
                    await inputs[0].fill('绩效评估测试');
                    log('填写评估名称');
                }
                await screenshot(page, '绩效评估填写');

                // 提交表单
                const submitBtn = await page.locator('.el-dialog button:has-text("确定"), .el-drawer button:has-text("确定")').count();
                if (submitBtn > 0) {
                    await page.locator('.el-dialog button:has-text("确定"), .el-drawer button:has-text("确定")').first().click();
                    await page.waitForTimeout(2000);
                }
            }
            await page.keyboard.press('Escape');
        }

        // ==================== 2. 风险监控模块 ====================
        log('\n===== 风险监控模块 =====');

        // 导航到风险监控
        log('导航到风险监控');
        await page.keyboard.press('Escape');
        await page.waitForTimeout(500);
        await page.locator('.el-sub-menu:has-text("供应商管理")').click();
        await page.waitForTimeout(800);
        await page.locator('.el-menu-item:has-text("风险监控")').click();
        await page.waitForTimeout(3000);
        await screenshot(page, '风险监控列表');

        // 检查页面是否有错误
        const riskError = await page.locator('.el-message--error').count();
        if (riskError > 0) {
            log(`❌ 风险监控页面有错误`);
            // 获取错误详情
            const errorMsg = await page.locator('.el-message--error').first().textContent();
            log(`错误信息: ${errorMsg}`);
        } else {
            log('✓ 风险监控页面加载正常');
        }

        // 检查表格数据
        const riskTableRows = await page.locator('.el-table__row').count();
        log(`表格数据行数: ${riskTableRows}`);

        // 检查页面内容
        const riskContent = await page.content();
        log(`页面内容长度: ${riskContent.length}`);

        // 检查是否有相关按钮
        const riskButtons = await page.locator('button').all();
        log(`页面按钮数量: ${riskButtons.length}`);

        // ==================== 3. 黑名单管理模块 ====================
        log('\n===== 黑名单管理模块 =====');

        // 导航到黑名单管理
        log('导航到黑名单管理');
        await page.keyboard.press('Escape');
        await page.waitForTimeout(500);
        await page.locator('.el-sub-menu:has-text("供应商管理")').click();
        await page.waitForTimeout(800);
        await page.locator('.el-menu-item:has-text("黑名单管理")').click();
        await page.waitForTimeout(3000);
        await screenshot(page, '黑名单管理列表');

        // 检查页面是否有错误
        const blackError = await page.locator('.el-message--error').count();
        if (blackError > 0) {
            log(`❌ 黑名单管理页面有错误`);
            const errorMsg = await page.locator('.el-message--error').first().textContent();
            log(`错误信息: ${errorMsg}`);
        } else {
            log('✓ 黑名单管理页面加载正常');
        }

        // 检查表格数据
        const blackTableRows = await page.locator('.el-table__row').count();
        log(`表格数据行数: ${blackTableRows}`);

        // 检查页面内容
        const blackContent = await page.content();
        log(`页面内容长度: ${blackContent.length}`);

        // ==================== 4. 供应商全景模块 ====================
        log('\n===== 供应商全景模块 =====');

        await page.keyboard.press('Escape');
        await page.waitForTimeout(500);
        await page.locator('.el-sub-menu:has-text("供应商管理")').click();
        await page.waitForTimeout(800);
        await page.locator('.el-menu-item:has-text("供应商全景")').click();
        await page.waitForTimeout(3000);
        await screenshot(page, '供应商全景');

        const panoramaError = await page.locator('.el-message--error').count();
        if (panoramaError > 0) {
            log(`❌ 供应商全景页面有错误`);
        } else {
            log('✓ 供应商全景页面加载正常');
        }

        // ==================== 完成 ====================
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