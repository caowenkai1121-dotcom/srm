const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/comprehensive_module_test.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const ssDir = '/opt/code/docker/comprehensive_module_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });
let ssNum = 0;
async function screenshot(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${name}`);
}

// 关闭对话框
async function closeDialog(page) {
    try {
        await page.keyboard.press('Escape');
        await page.waitForTimeout(500);
    } catch (e) {}
}

// 导航到菜单
async function navigateTo(page, menu, submenu) {
    try {
        log(`导航: ${menu} -> ${submenu}`);
        await closeDialog(page);

        // 点击主菜单
        const mainMenu = page.locator(`.el-sub-menu:has-text("${menu}")`);
        if (await mainMenu.count() > 0) {
            await mainMenu.first().click();
            await page.waitForTimeout(800);
        }

        // 点击子菜单
        const subMenu = page.locator(`.el-menu-item:has-text("${submenu}")`);
        if (await subMenu.count() > 0) {
            await subMenu.click();
            await page.waitForTimeout(2000);
        }

        return true;
    } catch (e) {
        log(`导航失败: ${e.message}`);
        return false;
    }
}

// 等待并检查错误
async function checkForErrors(page) {
    const errorCount = await page.locator('.el-message--error').count();
    if (errorCount > 0) {
        const errorText = await page.locator('.el-message--error').first().textContent();
        return { hasError: true, message: errorText };
    }
    return { hasError: false, message: '' };
}

// 选择下拉选项
async function selectDropdownOption(page, selector, waitTime = 1000) {
    try {
        // 点击下拉框
        const dropdown = page.locator(selector);
        await dropdown.click({ force: true });
        await page.waitForTimeout(waitTime);

        // 等待下拉面板出现
        await page.waitForSelector('.el-select-dropdown', { state: 'visible', timeout: 5000 });
        await page.waitForTimeout(500);

        // 点击第一个选项
        const option = page.locator('.el-select-dropdown__item').first();
        await option.click({ force: true });
        await page.waitForTimeout(300);

        return true;
    } catch (e) {
        log(`选择下拉选项失败: ${e.message}`);
        return false;
    }
}

async function main() {
    log('========================================');
    log('供应商管理模块全面功能测试');
    log('测试: 绩效评估、风险监控、黑名单管理');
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

    // 监听控制台错误
    page.on('console', msg => {
        if (msg.type() === 'error') {
            log(`Console错误: ${msg.text()}`);
        }
    });

    page.on('pageerror', error => {
        log(`页面错误: ${error.message}`);
    });

    // 监听API请求
    page.on('response', async response => {
        if (response.url().includes('/api/')) {
            const status = response.status();
            if (status >= 400) {
                log(`API错误: ${response.url()} - ${status}`);
                try {
                    const body = await response.text();
                    log(`响应内容: ${body.substring(0, 200)}`);
                } catch (e) {}
            }
        }
    });

    const testResults = {
        performance: { passed: 0, failed: 0, errors: [] },
        risk: { passed: 0, failed: 0, errors: [] },
        blacklist: { passed: 0, failed: 0, errors: [] }
    };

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

        await navigateTo(page, '供应商管理', '绩效评估');
        await screenshot(page, '绩效评估列表');

        let error = await checkForErrors(page);
        if (error.hasError) {
            log(`❌ 绩效评估页面错误: ${error.message}`);
            testResults.performance.errors.push(error.message);
        } else {
            log('✓ 绩效评估页面加载正常');
            testResults.performance.passed++;
        }

        // 测试发起评估
        log('测试发起评估...');
        const evaluateBtn = page.locator('button:has-text("发起评估")');
        if (await evaluateBtn.count() > 0) {
            await evaluateBtn.click();
            await page.waitForTimeout(1500);
            await screenshot(page, '绩效评估表单');

            // 检查表单是否打开
            const dialog = page.locator('.el-dialog');
            if (await dialog.count() > 0) {
                log('✓ 评估表单已打开');
                testResults.performance.passed++;

                // 选择供应商
                await selectDropdownOption(page, '.el-dialog .el-select');

                // 选择年度
                try {
                    const yearPicker = page.locator('.el-dialog .el-date-editor').first();
                    await yearPicker.click();
                    await page.waitForTimeout(500);
                    // 点击当前年份
                    await page.keyboard.press('Enter');
                    await page.waitForTimeout(300);
                    log('选择年度');
                } catch (e) {
                    log(`选择年度失败: ${e.message}`);
                }

                await screenshot(page, '绩效评估已填写');

                // 提交
                const submitBtn = page.locator('.el-dialog button:has-text("提交评估")');
                if (await submitBtn.count() > 0) {
                    await submitBtn.click();
                    await page.waitForTimeout(2000);

                    error = await checkForErrors(page);
                    if (error.hasError) {
                        log(`❌ 提交评估失败: ${error.message}`);
                        testResults.performance.failed++;
                        testResults.performance.errors.push(error.message);
                    } else {
                        log('✓ 提交评估成功');
                        testResults.performance.passed++;
                    }
                }
            }
            await closeDialog(page);
        } else {
            log('⚠ 未找到发起评估按钮');
        }

        await screenshot(page, '绩效评估结果');

        // ==================== 2. 风险监控模块 ====================
        log('\n===== 风险监控模块 =====');

        await navigateTo(page, '供应商管理', '风险监控');
        await screenshot(page, '风险监控列表');

        error = await checkForErrors(page);
        if (error.hasError) {
            log(`❌ 风险监控页面错误: ${error.message}`);
            testResults.risk.errors.push(error.message);
        } else {
            log('✓ 风险监控页面加载正常');
            testResults.risk.passed++;
        }

        // 检查风险概览
        const riskCards = await page.locator('.risk-card').count();
        log(`风险概览卡片: ${riskCards}个`);

        // 测试添加预警
        log('测试添加预警...');
        const addRiskBtn = page.locator('button:has-text("添加预警")');
        if (await addRiskBtn.count() > 0) {
            await addRiskBtn.click();
            await page.waitForTimeout(1500);
            await screenshot(page, '添加预警表单');

            const dialog = page.locator('.el-dialog');
            if (await dialog.count() > 0) {
                log('✓ 预警表单已打开');
                testResults.risk.passed++;

                // 选择供应商
                await selectDropdownOption(page, '.el-dialog .el-select');

                // 选择风险类型
                try {
                    const riskTypeSelect = page.locator('.el-dialog .el-select').nth(1);
                    await riskTypeSelect.click({ force: true });
                    await page.waitForTimeout(1000);
                    await page.waitForSelector('.el-select-dropdown', { state: 'visible', timeout: 5000 });
                    await page.waitForTimeout(500);
                    const option = page.locator('.el-select-dropdown__item').first();
                    await option.click({ force: true });
                    await page.waitForTimeout(300);
                    log('选择风险类型');
                } catch (e) {
                    log(`选择风险类型失败: ${e.message}`);
                }

                // 填写风险描述
                try {
                    const riskContent = page.locator('.el-dialog textarea').first();
                    await riskContent.fill('测试风险预警描述');
                    log('填写风险描述');
                } catch (e) {
                    log(`填写风险描述失败: ${e.message}`);
                }

                await screenshot(page, '预警表单已填写');

                // 提交
                const submitBtn = page.locator('.el-dialog button:has-text("确定")');
                if (await submitBtn.count() > 0) {
                    await submitBtn.click();
                    await page.waitForTimeout(2000);

                    error = await checkForErrors(page);
                    if (error.hasError) {
                        log(`❌ 添加预警失败: ${error.message}`);
                        testResults.risk.failed++;
                        testResults.risk.errors.push(error.message);
                    } else {
                        log('✓ 添加预警成功');
                        testResults.risk.passed++;
                    }
                }
            }
            await closeDialog(page);
        }

        // 测试查看详情
        log('测试查看风险详情...');
        const viewRiskBtn = page.locator('button:has-text("详情")').first();
        if (await viewRiskBtn.count() > 0) {
            await viewRiskBtn.click();
            await page.waitForTimeout(1500);
            await screenshot(page, '风险详情');

            error = await checkForErrors(page);
            if (error.hasError) {
                log(`❌ 查看详情失败: ${error.message}`);
                testResults.risk.failed++;
            } else {
                log('✓ 查看详情成功');
                testResults.risk.passed++;
            }
            await closeDialog(page);
        }

        await screenshot(page, '风险监控结果');

        // ==================== 3. 黑名单管理模块 ====================
        log('\n===== 黑名单管理模块 =====');

        await navigateTo(page, '供应商管理', '黑名单管理');
        await screenshot(page, '黑名单管理列表');

        error = await checkForErrors(page);
        if (error.hasError) {
            log(`❌ 黑名单管理页面错误: ${error.message}`);
            testResults.blacklist.errors.push(error.message);
        } else {
            log('✓ 黑名单管理页面加载正常');
            testResults.blacklist.passed++;
        }

        // 测试添加到黑名单
        log('测试添加到黑名单...');
        const addBlacklistBtn = page.locator('button:has-text("添加到黑名单")');
        if (await addBlacklistBtn.count() > 0) {
            await addBlacklistBtn.click();
            await page.waitForTimeout(1500);
            await screenshot(page, '添加黑名单表单');

            const dialog = page.locator('.el-dialog');
            if (await dialog.count() > 0) {
                log('✓ 黑名单表单已打开');
                testResults.blacklist.passed++;

                // 选择供应商
                await selectDropdownOption(page, '.el-dialog .el-select');

                // 填写拉黑原因
                try {
                    const reasonInput = page.locator('.el-dialog textarea').first();
                    await reasonInput.fill('测试拉黑原因 - 产品质量问题');
                    log('填写拉黑原因');
                } catch (e) {
                    log(`填写拉黑原因失败: ${e.message}`);
                }

                // 选择开始日期
                try {
                    const datePickers = page.locator('.el-dialog .el-date-editor');
                    if (await datePickers.count() > 0) {
                        await datePickers.first().click();
                        await page.waitForTimeout(500);
                        await page.keyboard.press('Enter');
                        await page.waitForTimeout(300);
                        log('选择开始日期');
                    }
                } catch (e) {
                    log(`选择日期失败: ${e.message}`);
                }

                await screenshot(page, '黑名单表单已填写');

                // 提交
                const submitBtn = page.locator('.el-dialog button:has-text("确定")');
                if (await submitBtn.count() > 0) {
                    await submitBtn.click();
                    await page.waitForTimeout(2000);

                    error = await checkForErrors(page);
                    if (error.hasError) {
                        log(`❌ 添加黑名单失败: ${error.message}`);
                        testResults.blacklist.failed++;
                        testResults.blacklist.errors.push(error.message);
                    } else {
                        log('✓ 添加黑名单成功');
                        testResults.blacklist.passed++;
                    }
                }
            }
            await closeDialog(page);
        }

        await screenshot(page, '黑名单管理结果');

        // ==================== 4. 供应商全景模块 ====================
        log('\n===== 供应商全景模块 =====');

        await navigateTo(page, '供应商管理', '供应商全景');
        await screenshot(page, '供应商全景');

        error = await checkForErrors(page);
        if (error.hasError) {
            log(`❌ 供应商全景页面错误: ${error.message}`);
        } else {
            log('✓ 供应商全景页面加载正常');
        }

        // ==================== 结果汇总 ====================
        log('\n========================================');
        log('测试结果汇总');
        log('========================================');

        for (const [module, result] of Object.entries(testResults)) {
            const total = result.passed + result.failed;
            const passRate = total > 0 ? ((result.passed / total) * 100).toFixed(1) : 0;
            log(`\n${module}:`);
            log(`  通过: ${result.passed}`);
            log(`  失败: ${result.failed}`);
            log(`  通过率: ${passRate}%`);
            if (result.errors.length > 0) {
                log(`  错误:`);
                result.errors.forEach(e => log(`    - ${e}`));
            }
        }

        log(`\n截图数量: ${ssNum}`);
        log(`截图目录: ${ssDir}`);
        log('========================================');

    } catch (error) {
        log(`错误: ${error.message}`);
        log(error.stack);
        await screenshot(page, '错误状态');
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(console.error);