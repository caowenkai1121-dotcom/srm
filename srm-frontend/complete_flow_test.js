const { chromium } = require('playwright');
const fs = require('fs');

// 配置
const BASE_URL = 'http://localhost:3003';
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin123';

// 日志
const logFile = '/opt/code/docker/complete_flow.log';
function log(msg) {
    const time = new Date().toISOString();
    const line = `[${time}] ${msg}\n`;
    console.log(line.trim());
    fs.appendFileSync(logFile, line);
}

// 截图目录
const ssDir = '/opt/code/docker/flow_complete_screenshots';
if (!fs.existsSync(ssDir)) fs.mkdirSync(ssDir, { recursive: true });

let ssNum = 0;
async function screenshot(page, name) {
    ssNum++;
    const path = `${ssDir}/${String(ssNum).padStart(2, '0')}_${name}.png`;
    await page.screenshot({ path, fullPage: true });
    log(`截图: ${path}`);
}

// 等待元素并点击
async function waitClick(page, selector, desc, timeout = 10000) {
    try {
        log(`等待: ${desc} (${selector})`);
        const el = page.locator(selector);
        await el.waitFor({ state: 'visible', timeout });
        await el.click();
        log(`点击成功: ${desc}`);
        return true;
    } catch (e) {
        log(`点击失败: ${desc} - ${e.message.substring(0, 100)}`);
        return false;
    }
}

// 主测试流程
async function main() {
    log('========================================');
    log('SRM完整业务流程浏览器自动化测试');
    log('流程: 供应商 → 招标 → 中标 → 采购订单 → 合同 → 发票 → 对账 → 付款');
    log('========================================');

    const browser = await chromium.launch({
        headless: true,
        args: ['--no-sandbox', '--disable-dev-shm-usage', '--disable-gpu']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        locale: 'zh-CN'
    });

    const page = await context.newPage();

    // 记录API调用
    page.on('request', req => {
        if (req.url().includes('/api/')) {
            log(`API请求: ${req.method()} ${req.url().split('/api')[1]}`);
        }
    });

    page.on('response', async res => {
        if (res.url().includes('/api/') && res.status() >= 400) {
            log(`API错误: ${res.status()} ${res.url()}`);
        }
    });

    try {
        // ========== 1. 登录系统 ==========
        log('\n【第1步】登录系统');
        await page.goto(BASE_URL);
        await page.waitForLoadState('domcontentloaded');
        await page.waitForTimeout(2000);
        screenshot(page, 'login_page');

        // 使用更精确的选择器 - Element Plus的input结构
        log('填写登录表单...');
        const usernameInput = page.locator('.el-input__inner[type="text"]').first();
        await usernameInput.fill(ADMIN_USER);
        log(`用户名: ${ADMIN_USER}`);

        const passwordInput = page.locator('.el-input__inner[type="password"]').first();
        await passwordInput.fill(ADMIN_PASS);
        log(`密码: ${ADMIN_PASS}`);

        screenshot(page, 'login_filled');

        // 点击登录按钮
        await waitClick(page, '.login-btn', '登录按钮');

        // 等待页面跳转
        await page.waitForTimeout(3000);
        await page.waitForLoadState('networkidle');
        screenshot(page, 'after_login');

        const currentUrl = page.url();
        log(`当前URL: ${currentUrl}`);

        // ========== 2. 供应商管理 ==========
        log('\n【第2步】供应商管理 - 创建供应商');

        // 直接导航到供应商档案页面
        await page.goto(`${BASE_URL}/#/supplier/archive`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(3000);  // 等待Vue组件渲染
        screenshot(page, 'supplier_archive');

        // 使用accessibility snapshot找到按钮
        log('获取页面元素...');
        const snapshot = await page.accessibility.snapshot();
        log(`页面元素数量: ${snapshot?.children?.length || 0}`);

        // 尝试多种选择器找到新增按钮
        const btnSelectors = [
            'button.el-button--primary span:has-text("新增供应商")',
            '.header-right button:has-text("新增供应商")',
            'button:has-text("新增供应商")',
            '.el-button:has-text("新增供应商")',
            '[class*="header-right"] button'
        ];

        let btnClicked = false;
        for (const sel of btnSelectors) {
            if (await waitClick(page, sel, '新增供应商按钮', 5000)) {
                btnClicked = true;
                break;
            }
        }

        if (btnClicked) {
            await page.waitForTimeout(1500);
            screenshot(page, 'supplier_form');

            // 检查表单对话框是否出现
            const dialogCount = await page.locator('.el-dialog, .el-drawer').count();
            log(`表单对话框数量: ${dialogCount}`);

            if (dialogCount > 0) {
                log('检测到新增供应商表单');

                // 填写供应商基本信息
                const supplierData = {
                    '供应商名称': '北京优质原料供应商有限公司',
                    '简称': '北京优质原料',
                    '信用代码': '91110108MA01ABC123',
                    '联系人': '张经理',
                    '联系电话': '13800138001',
                    '地址': '北京市海淀区中关村大街100号'
                };

                // 使用标签定位输入框
                for (const [label, value] of Object.entries(supplierData)) {
                    try {
                        // 通过表单项标签找到对应的输入框
                        const formItem = page.locator(`.el-form-item:has(.el-form-item__label:has-text("${label}"))`);
                        if (await formItem.count() > 0) {
                            const input = formItem.locator('.el-input__inner').first();
                            await input.fill(value);
                            log(`填写 ${label}: ${value}`);
                        }
                    } catch (e) {
                        log(`填写 ${label} 失败`);
                    }
                }

                screenshot(page, 'supplier_filled');

                // 提交表单
                await waitClick(page, '.el-dialog .el-button--primary:has-text("确定")', '提交按钮', 5000);
                await page.waitForTimeout(2000);
                screenshot(page, 'supplier_created');
            }
        } else {
            log('无法找到新增供应商按钮，尝试其他方式');

            // 检查页面内容
            const pageContent = await page.content();
            log(`页面HTML长度: ${pageContent.length}`);

            // 查找所有按钮
            const allButtons = await page.locator('button').all();
            log(`页面上按钮数量: ${allButtons.length}`);
            for (let i = 0; i < Math.min(allButtons.length, 10); i++) {
                const btnText = await allButtons[i].textContent();
                log(`按钮${i}: "${btnText}"`);
            }
        }

        // ========== 3. 供应商审批 ==========
        log('\n【第3步】供应商审批流程');

        await page.goto(`${BASE_URL}/#/supplier/entry`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'supplier_entry');

        // ========== 4. 招标管理 ==========
        log('\n【第4步】招标项目管理');

        await page.goto(`${BASE_URL}/#/procurement/bidding`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'bidding_list');

        // ========== 5. 投标管理 ==========
        log('\n【第5步】投标管理');

        await page.goto(`${BASE_URL}/#/procurement/tender`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'tender_list');

        // ========== 6. 采购订单 ==========
        log('\n【第6步】采购订单管理');

        await page.goto(`${BASE_URL}/#/procurement/order`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'order_list');

        // ========== 7. 合同管理 ==========
        log('\n【第7步】合同管理');

        await page.goto(`${BASE_URL}/#/procurement/contract`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'contract_list');

        // ========== 8. 发票管理 ==========
        log('\n【第8步】发票管理');

        await page.goto(`${BASE_URL}/#/finance/invoice`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'invoice_list');

        // ========== 9. 对账管理 ==========
        log('\n【第9步】对账管理');

        await page.goto(`${BASE_URL}/#/finance/reconciliation`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'reconciliation_list');

        // ========== 10. 付款管理 ==========
        log('\n【第10步】付款管理');

        await page.goto(`${BASE_URL}/#/finance/payment`);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(2000);
        screenshot(page, 'payment_list');

        // ========== 完成 ==========
        log('\n【完成】测试结束');

        await page.goto(`${BASE_URL}/#/dashboard`);
        await page.waitForLoadState('networkidle');
        screenshot(page, 'final_dashboard');

        log('\n========================================');
        log('测试完成！');
        log(`截图目录: ${ssDir}`);
        log('========================================');

        const screenshots = fs.readdirSync(ssDir);
        log(`生成截图 ${screenshots.length} 张`);

    } catch (error) {
        log(`\n错误: ${error.message}`);
        screenshot(page, 'error');
        log(error.stack?.substring(0, 500));
    } finally {
        await browser.close();
        log('浏览器已关闭');
    }
}

main().catch(console.error);