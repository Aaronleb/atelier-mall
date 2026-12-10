/**
 * 小程序主流程 UI 冒烟：首页 → 商品详情 → 加购 → 购物车 → 确认订单（→ 支付）
 *
 * 默认只走到「确认订单」页做校验，不落单、不支付，避免污染本地演示库。
 * 需要完整链路时显式打开开关：
 *   MP_ORDER=1  提交订单（会真实创建订单）
 *   MP_PAY=1    继续用「模拟支付」付款（隐含 MP_ORDER）
 *
 * 运行前置：开发者工具已开启服务端口，并执行过
 *   cli auto --project app/dist/dev/mp-weixin --auto-port 9421
 * 用法：node tools/v2/mp_ui_audit/run-happy-path.js
 */
const L = require('./lib');

const DO_ORDER = process.env.MP_ORDER === '1' || process.env.MP_PAY === '1';
const DO_PAY = process.env.MP_PAY === '1';
const GOODS = process.env.MP_GOODS || null; // 不指定时自动点首页第一个商品

const amount = (text, label = '合计') => {
  const m = text.match(new RegExp(`${label}：\\s*￥?\\s*([\\d.]+)`));
  return m ? parseFloat(m[1]) : null;
};

(async () => {
  await L.openSession();
  const mp = L.mp();
  let page;

  // ---------- 1. 首页 ----------
  await mp.reLaunch('/pages/index/index');
  await L.sleep(4500);
  page = await L.current();
  await L.shot('01-home');
  L.check('首页加载', page.path === 'pages/index/index', page.path);
  L.check('首页装修内容渲染', await L.hasText(page, '杯间酒里'), '品牌标题');

  // ---------- 2. 商品详情 ----------
  // 默认点首页第一个商品；商品名随演示数据变化，所以按标题类名定位而不是写死文案
  let goodsName = GOODS;
  if (!goodsName) {
    const titleEl = await L.visible(page, '//*[contains(@class,"goods-title")]');
    if (titleEl) goodsName = (await titleEl.text()).trim();
  }
  L.log('target goods:', goodsName || '(not found)');
  if (goodsName) await L.tapLabel(page, goodsName);
  await L.sleep(3500);
  page = await L.current();
  await L.shot('02-goods-detail');
  L.check('进入商品详情', page.path === 'pages/goods/index', page.path);
  L.check('详情页展示价格', await L.hasText(page, '￥'));

  // ---------- 3. 加购 ----------
  await L.tapClass(page, 'add-btn', '详情页加入购物车');
  await L.sleep(2500);
  page = await L.current();
  await L.shot('03-sku-popup');
  L.check('SKU 弹窗打开', await L.exists(page, '//view[contains(@class,"ss-modal-box")]'));
  await L.tap(page, '//view[contains(@class,"ss-modal-box")]//*[contains(@class,"add-btn")]', '弹窗确认加购');
  await L.sleep(2500);
  await L.shot('04-after-add-cart');

  // ---------- 4. 购物车 ----------
  await mp.switchTab('/pages/index/cart');
  await L.sleep(3500);
  page = await L.current();
  await L.shot('05-cart');
  let text = await L.pageText(page);
  L.check('购物车非空', !text.includes('购物车空空如也'), text.slice(0, 40));

  const total0 = amount(text);
  const plus = await L.visible(page, '//text[contains(@class,"cicon-add-round")]');
  L.check('购物车数量+按钮存在', !!plus);
  if (plus) {
    await plus.tap();
    await L.sleep(1800);
    page = await L.current();
    text = await L.pageText(page);
  }
  const total1 = amount(text);
  L.check('数量+ 后合计增加', total0 !== null && total1 !== null && total1 > total0, `${total0} -> ${total1}`);

  const minus = await L.visible(page, '//text[contains(@class,"cicon-move-round")]');
  if (minus) {
    await minus.tap();
    await L.sleep(1800);
    page = await L.current();
    text = await L.pageText(page);
  }
  const total2 = amount(text);
  L.check('数量- 后合计回落', total1 !== null && total2 !== null && total2 < total1, `${total1} -> ${total2}`);

  // 「修改规格」按钮溢出检测（历史缺陷：left + width > 视口宽）
  const size = await page.size();
  const skuButtons = await L.all(page, '//button[contains(@class,"sku-edit-btn")]', 4);
  for (const btn of skuButtons) {
    if (!(await L.isVisible(btn))) continue;
    const off = await btn.offset();
    const box = await btn.size();
    const right = off.left + parseFloat(box.width);
    const viewport = parseFloat(size.width);
    L.check(
      '修改规格按钮未溢出屏幕右侧',
      right <= viewport + 1,
      `right=${right.toFixed(1)} viewport=${viewport.toFixed(1)}`,
    );
    break;
  }

  // 编辑模式
  await L.tap(page, '//button[contains(., "编辑")]', '购物车编辑');
  await L.sleep(2000);
  page = await L.current();
  await L.shot('06-cart-edit');
  L.check('进入购物车编辑模式', await L.exists(page, '//button[contains(., "取消")]'));
  await L.tap(page, '//button[contains(., "取消")]', '退出编辑');
  await L.sleep(1500);

  // ---------- 5. 确认订单 ----------
  page = await L.current();
  await L.tap(page, '//button[contains(@class,"pay-btn")]', '去结算');
  await L.sleep(4500);
  page = await L.current();
  await L.shot('07-order-confirm');
  L.check('进入确认订单页', page.path === 'pages/order/confirm', page.path);
  text = await L.pageText(page);
  L.check('收货地址已带出', /1\d{10}/.test(text), text.slice(0, 40));

  // 积分抵扣：勾选后要么金额下降，要么出现「安全态暂不生效」提示
  page = await L.current();
  const totalBefore = amount(await L.pageText(page));
  const pointBox = await L.visible(page, '//checkbox');
  L.check('积分抵扣勾选框存在', !!pointBox);
  if (pointBox) {
    await pointBox.tap();
    await L.sleep(2500);
    page = await L.current();
    await L.shot('07b-point-deduct');
    const totalAfter = amount(await L.pageText(page));
    const tip = await L.visible(page, '//*[contains(text(),"积分抵扣待运营确认")]');
    L.check(
      '积分抵扣有反馈（扣减或安全态提示）',
      !!tip || (totalAfter !== null && totalBefore !== null && totalAfter < totalBefore),
      `total ${totalBefore} -> ${totalAfter}, tip=${!!tip}`,
    );
  }

  // 优惠券弹窗
  const couponRow = await L.visible(page, '//*[text()="暂无可用优惠券"]/..');
  if (couponRow) {
    await couponRow.tap();
    await L.sleep(2000);
    page = await L.current();
    await L.shot('08-coupon-popup');
    L.check('优惠券弹窗可打开', await L.exists(page, '//*[contains(text(),"可使用优惠券")]'));
    await L.tapLabel(page, '确认');
    await L.sleep(1500);
  }

  // 礼赠开关
  page = await L.current();
  await L.tap(page, '//switch', '礼赠开关');
  await L.sleep(2200);
  page = await L.current();
  await L.shot('09-gift-on');
  L.check('礼赠开关展开祝福语', await L.exists(page, '//*[contains(text(),"礼物卡片")]'));
  await L.tap(page, '//switch', '关闭礼赠');
  await L.sleep(2200);
  await L.shot('10-gift-off');

  // 成年确认拦截
  page = await L.current();
  const submit = await L.visible(page, '//button[contains(@class,"submit-btn")]');
  L.check('提交订单按钮存在', !!submit);
  if (submit) {
    await submit.tap();
    await L.sleep(2500);
    page = await L.current();
    await L.shot('11-adult-blocked');
    L.check('未确认成年时拦截提交', page.path === 'pages/order/confirm' && (await L.hasText(page, '周岁')));
  }

  // 勾选成年确认
  await L.tapClass(page, 'guard-checkbox', '成年确认');
  await L.sleep(1500);
  page = await L.current();
  await L.shot('12-adult-checked');

  if (!DO_ORDER) {
    L.log('跳过提交订单（设置 MP_ORDER=1 可继续）');
    L.summary('小程序 UI 冒烟');
    await L.close();
    process.exit(0);
  }

  // ---------- 6. 提交订单 ----------
  await L.tap(page, '//button[contains(@class,"submit-btn")]', '提交订单');
  await L.sleep(6000);
  page = await L.current();
  await L.shot('13-cashier');
  L.check('提交订单进入收银台', page.path === 'pages/pay/index', page.path);

  if (!DO_PAY) {
    L.summary('小程序 UI 冒烟');
    await L.close();
    process.exit(0);
  }

  // ---------- 7. 模拟支付 ----------
  await L.tapLabel(page, '模拟支付');
  await L.sleep(1500);
  page = await L.current();
  await L.tap(page, '//button[contains(@class,"save-btn")]', '立即支付');
  await L.sleep(9000);
  page = await L.current();
  await L.shot('14-pay-result');
  L.check('支付成功', page.path === 'pages/pay/result' && (await L.hasText(page, '支付成功')), page.path);

  L.summary('小程序 UI 冒烟');
  await L.close();
  process.exit(0);
})().catch(async (e) => {
  console.error('RUN FAILED', e && e.stack);
  try {
    await L.close();
  } catch (ignore) {
    /* noop */
  }
  process.exit(1);
});
