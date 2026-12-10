const tabs = [...document.querySelectorAll('[data-view]')];
const panels = [...document.querySelectorAll('[data-panel]')];
const preview = document.querySelector('.device-screen');
const note = document.querySelector('#preview-note');
const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');

const content = {
  home: {
    title: '首页：先建立品牌，再呈现商品',
    body: '用大幅产品影像与一句核心价值替代信息堆叠。搜索、分类和购物袋保持可见，但不与主视觉争夺注意力。',
    points: ['首屏只保留一个主行动', '商品卡减少边框，以留白分组', '品牌深绿只用于关键行动与状态'],
  },
  detail: {
    title: '详情：让酒瓶、风味与价格成为焦点',
    body: '产品图占据视觉中心，价格和购买行动形成稳定层级。产区、年份与侍酒建议改为轻量信息列表，阅读不再被装饰打断。',
    points: ['产品图使用统一的充足展示面积', '价格与主按钮形成清晰购买路径', '参数信息按阅读优先级渐进展开'],
  },
  reviews: {
    title: '评价：像真实对话，而不是数据列表',
    body: '评分保持一眼可辨，评价内容拥有更舒适的行宽与行距。商家回复通过浅色材质区分，不再依赖厚重边框。',
    points: ['头像、昵称与星级构成单行摘要', '长文使用舒适行距和自然换行', '商家回复弱化背景、强化内容'],
  },
};

function renderNote(key) {
  const item = content[key];
  note.replaceChildren();
  const heading = document.createElement('h3');
  heading.textContent = item.title;
  const body = document.createElement('p');
  body.textContent = item.body;
  const list = document.createElement('ul');
  item.points.forEach((point) => {
    const li = document.createElement('li');
    li.textContent = point;
    list.append(li);
  });
  note.append(heading, body, list);
}

function selectView(key, focus = false) {
  const apply = () => {
    tabs.forEach((tab) => {
      const active = tab.dataset.view === key;
      tab.setAttribute('aria-selected', String(active));
      tab.tabIndex = active ? 0 : -1;
      if (active && focus) tab.focus();
    });
    panels.forEach((panel) => { panel.hidden = panel.dataset.panel !== key; });
    renderNote(key);
    preview.classList.remove('is-switching');
  };
  if (reduceMotion.matches) apply();
  else {
    preview.classList.add('is-switching');
    window.setTimeout(apply, 120);
  }
}

tabs.forEach((tab, index) => {
  tab.addEventListener('click', () => selectView(tab.dataset.view));
  tab.addEventListener('keydown', (event) => {
    let next = index;
    if (event.key === 'ArrowRight') next = (index + 1) % tabs.length;
    else if (event.key === 'ArrowLeft') next = (index - 1 + tabs.length) % tabs.length;
    else if (event.key === 'Home') next = 0;
    else if (event.key === 'End') next = tabs.length - 1;
    else return;
    event.preventDefault();
    selectView(tabs[next].dataset.view, true);
  });
});

renderNote('home');
