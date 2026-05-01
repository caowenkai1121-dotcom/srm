const { chromium } = require('playwright');
const fs = require('fs');

const BASE_URL = 'http://localhost:3003';
const logFile = '/opt/code/docker/performance_detail_test.log';

function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

async function main() {
    log('测试绩效评估查看详情');

    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-dev-shm-usage']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        locale: 'zh-CN'
    });

    const page = await context.newPage();

    page.on('console', msg => {
        if (msg.type() === 'error') {
            log(`Console错误: ${msg.text()}`);
        }
    });

    try {
        // 登录
        log('登录...');
        await page.goto(BASE_URL, { waitUntil: 'domcontentloaded' });
        await page.waitForTimeout(2000);
        await page.locator('.el-input__inner').first().fill('admin');
        await page.locator('input[type="password"]').first().fill('admin123');
        await page.keyboard.press('Enter');
        await page.waitForTimeout(3000);
        log('登录成功');

        // 导航到绩效评估
        log('导航到绩效评估...');
        await page.locator('.el-sub-menu:has-text("供应商管理")').click();
        await page.waitForTimeout(800);
        await page.locator('.el-menu-item:has-text("绩效评估")').click();
        await page.waitForTimeout(3000);

        // 检查表格数据
        const rows = await page.locator('.el-table__row').count();
        log(`表格行数: ${rows}`);

        if (rows > 0) {
            // 点击查看详情
            log('点击查看详情...');
            await page.locator('button:has-text("查看详情")').first().click();
            await page.waitForTimeout(2000);

            // 检查是否有错误
            const errorCount = await page.locator('.el-message--error').count();
            if (errorCount > 0) {
                const errorText = await page.locator('.el-message--error').first().textContent();
                log(`❌ 错误: ${errorText}`);
            } else {
                log('✓ 查看详情成功，无错误');

                // 检查对话框是否打开
                const dialog = await page.locator('.el-dialog').count();
                if (dialog > 0) {
                    log('✓ 详情对话框已打开');

                    // 检查内容
                    const content = await page.locator('.el-dialog').first().textContent();
                    log(`对话框内容长度: ${content.length}`);
                }
            }

            await page.keyboard.press('Escape');
            await page.waitForTimeout(500);
        }

        log('测试完成');

    } catch (error) {
        log(`错误: ${error.message}`);
    } finally {
        await browser.close();
    }
}

main().catch(console.error);
