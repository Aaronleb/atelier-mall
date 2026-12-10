/**
 * 小程序导航/入口巡检：首页装修菜单、分类页、我的页面各入口。
 *
 * 与 run-happy-path.js 互补：本脚本不产生订单，也不改购物车，可随时重复执行。
 * 用法：node tools/v2/mp_ui_audit/run-nav-probe.js
 */
const L = require('./lib');

const home = async (mp) => {
  await mp.reLaunch('/pages/index/index');
  await L.sleep(4000);
  return L.current();
};

(async () => {
  await L.openSession();
  const mp = L.mp();
  let page;

  // ---------- 1. 首页装修菜单 ----------
  page = await home(mp);
  await L.shot('nav-01-home');
  L.check('首页加载', page.path === 'pages/index/index', page.path);
  L.check('首页轮播存在', await L.exists(page, '//swiper'));

  const menus = [
    ['新品首发', 'pages/goods/list'],
    ['礼赠臻选', 'pages/gift/index'],
    ['会员中心', 'pages/index/user'],
    ['全部分类', 'pages/index/category'],
  ];
  for (const [label, expect] of menus) {
    page = await home(mp);
    await L.tapLabel(page, label);
    await L.sleep(3500);
    page = await L.current();
    L.check(`首页菜单「${label}」跳转`, page.path === expect, page.path);
  }

  // 首页优惠券领取（幂等：领过之后按钮会变成“已领取”，不重复断言）
  page = await home(mp);
  const claim = await L.visible(page, '//*[text()="领取"]');
  if (claim) {
    await claim.tap();
    await L.sleep(2500);
    page = await L.current();
    await L.shot('nav-02-coupon');
    L.check('优惠券领取有反馈', await L.exists(page, '//*[text()="已领取"]'));
  } else {
    L.log('优惠券均为已领取状态，跳过');
  }

  // ---------- 2. 分类页 ----------
  await mp.switchTab('/pages/index/category');
  await L.sleep(4000);
  page = await L.current();
  await L.shot('nav-03-category');
  const menuItems = await L.all(page, '//view[contains(@class,"menu-item")]', 8);
  L.check('分类页左侧菜单渲染', menuItems.length >= 2, `items=${menuItems.length}`);

  // 首屏：进入分类 tab 后不点任何菜单，右侧应当已有商品或空态
  const firstGoods = await L.visible(page, '//*[contains(text(),"￥")]');
  const firstEmpty = await L.visible(page, '//*[text()="该分类暂无在售商品"]');
  L.check(
    '分类页首屏有商品或空态',
    !!firstGoods || !!firstEmpty,
    `goods=${!!firstGoods} emptyTip=${!!firstEmpty}`,
  );

  if (menuItems.length) {
    await menuItems[0].tap();
    await L.sleep(2500);
    page = await L.current();
    await L.shot('nav-04-category-selected');
    const goodsVisible = await L.visible(page, '//*[contains(text(),"￥")]');
    const emptyTip = await L.visible(page, '//*[text()="该分类暂无在售商品"]');
    L.check(
      '切换分类后展示商品或空态',
      !!goodsVisible || !!emptyTip,
      `goods=${!!goodsVisible} emptyTip=${!!emptyTip}`,
    );
  }

  // ---------- 3. 我的页面入口 ----------
  const entries = [
    ['我的订单', 'pages/order/list'],
    ['售后记录', 'pages/order/aftersale/list'],
    ['我的积分', 'pages/user/wallet/score'],
    ['礼赠服务', 'pages/gift/index'],
    ['品鉴偏好', 'pages/user/profile/index'],
  ];
  for (const [label, expect] of entries) {
    await mp.switchTab('/pages/index/user');
    await L.sleep(3000);
    page = await L.current();
    await L.tapLabel(page, label);
    await L.sleep(3500);
    page = await L.current();
    await L.shot(`nav-user-${expect.split('/').slice(-2).join('-')}`);
    L.check(`我的「${label}」入口`, page.path === expect, page.path);
    if (page.path !== 'pages/index/user') {
      try {
        await mp.navigateBack();
      } catch (e) {
        await mp.switchTab('/pages/index/user');
      }
      await L.sleep(2000);
    }
  }

  L.summary('小程序导航巡检');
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
