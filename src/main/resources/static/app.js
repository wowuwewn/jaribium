const $ = (selector) => document.querySelector(selector);
const loginRequired = ['apply', 'mine'];
let me = null;

function csrfToken() {
  return document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1];
}

async function api(path, { method = 'GET', body } = {}) {
  const headers = {};
  if (method !== 'GET') {
    // 로그아웃하면 토큰이 지워지므로, 없으면 조회 요청으로 새로 받는다.
    if (!csrfToken()) await fetch('/api/v1/slots');
    headers['X-XSRF-TOKEN'] = csrfToken() ?? '';
  }
  // 로그인은 폼 형식, 나머지는 JSON으로 보낸다.
  if (body && !(body instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(body);
  }

  const response = await fetch(`/api/v1${path}`, { method, headers, body });
  const result = await response.json();
  if (!response.ok) {
    throw Object.assign(new Error(result.msg), { status: response.status });
  }
  return result;
}

function showMessage(text, isError = false) {
  const message = $('#message');
  message.textContent = text;
  message.classList.toggle('error', isError);
  message.hidden = !text;
}

function element(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function info(title, description) {
  const node = element('div', 'info');
  node.append(element('strong', '', title), element('span', '', description));
  return node;
}

function formatDate(value) {
  return new Date(`${value}T00:00:00`)
    .toLocaleDateString('ko-KR', { month: 'long', day: 'numeric', weekday: 'short' });
}

function toDateValue(date) {
  const pad = (number) => String(number).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function setMember(member) {
  me = member;
  $('#login-link').hidden = Boolean(me);
  $('#logout').hidden = !me;
  $('#nickname').hidden = !me;
  $('#nickname').textContent = me ? `${me.nickname}님` : '';
}

async function loadMember() {
  try {
    setMember((await api('/members/me')).data);
  } catch (error) {
    if (error.status !== 401) throw error;
    setMember(null);
  }
}

async function loadSlots() {
  const { data } = await api('/slots');
  const items = data.map((slot) => {
    const item = element('li', slot.candidate ? 'candidate' : '');
    const count = element('span', 'count');
    count.append(element('b', '', slot.requestCount), ` / ${slot.requiredCount}건`);
    item.append(
      info(slot.areaLabel, `${formatDate(slot.removalDate)} ${slot.timeSlotLabel}`),
      count,
      element('span', 'badge', slot.candidate ? '공동 작업 후보' : '대기'),
    );
    return item;
  });
  $('#slot-list').replaceChildren(...(items.length ? items : [element('li', 'empty', '아직 신청이 없습니다.')]));
}

async function loadRequests() {
  const { data } = await api('/requests/me');
  const items = data.map((request) => {
    const canceled = request.status === 'CANCELED';
    const item = element('li', canceled ? 'canceled' : '');
    item.append(info(request.furniture,
      `${request.areaLabel}, ${formatDate(request.removalDate)} ${request.timeSlotLabel}`));
    if (canceled) {
      item.append(element('span', 'badge', '취소됨'));
    } else {
      const button = element('button', 'cancel', '신청 취소');
      button.type = 'button';
      button.addEventListener('click', () => run(button, async () => {
        const { msg } = await api(`/requests/${request.id}`, { method: 'DELETE' });
        await loadRequests();
        showMessage(msg);
      }));
      item.append(button);
    }
    return item;
  });
  $('#request-list').replaceChildren(...(items.length ? items : [element('li', 'empty', '신청 내역이 없습니다.')]));
}

// 처리 중에는 버튼을 막고, 실패하면 이유를 보여준다.
async function run(button, action) {
  button.disabled = true;
  try {
    await action();
  } catch (error) {
    if (error.status === 401 && me) {
      setMember(null);
      go('login');
    }
    showMessage(error.status ? error.message : '서버에 연결할 수 없습니다. 잠시 후 다시 시도해주세요.', true);
  } finally {
    button.disabled = false;
  }
}

function onSubmit(selector, action) {
  const form = $(selector);
  form.addEventListener('submit', (event) => {
    event.preventDefault();
    run(form.querySelector('button'), () => action(new FormData(form), form));
  });
}

async function go(view) {
  if (location.hash !== `#${view}`) history.pushState(null, '', `#${view}`);
  await render();
}

async function render() {
  let view = location.hash.slice(1);
  if (!document.getElementById(view)?.classList.contains('view')) view = 'slots';
  const blocked = loginRequired.includes(view) && !me;
  if (blocked) view = 'login';

  showMessage(blocked ? '로그인 후 이용할 수 있습니다.' : '');
  document.querySelectorAll('.view').forEach((section) => { section.hidden = section.id !== view; });
  document.querySelectorAll('nav a').forEach((link) => {
    link.toggleAttribute('aria-current', link.hash === `#${view}`);
  });

  try {
    if (view === 'slots') await loadSlots();
    if (view === 'mine') await loadRequests();
  } catch (error) {
    showMessage(error.status ? error.message : '서버에 연결할 수 없습니다. 잠시 후 다시 시도해주세요.', true);
  }
}

async function login(username, password) {
  await api('/auth/login', { method: 'POST', body: new URLSearchParams({ username, password }) });
  await loadMember();
}

onSubmit('#login-form', async (data, form) => {
  await login(data.get('username'), data.get('password'));
  form.reset();
  await go('slots');
});

onSubmit('#join-form', async (data, form) => {
  const { msg } = await api('/members', { method: 'POST', body: Object.fromEntries(data) });
  await login(data.get('username'), data.get('password'));
  form.reset();
  await go('slots');
  showMessage(msg);
});

onSubmit('#apply-form', async (data, form) => {
  const { msg } = await api('/requests', { method: 'POST', body: Object.fromEntries(data) });
  form.elements.furniture.value = '';
  await go('slots');
  showMessage(msg);
});

$('#logout').addEventListener('click', (event) => run(event.target, async () => {
  await api('/auth/logout', { method: 'POST' });
  setMember(null);
  await go('slots');
}));

window.addEventListener('hashchange', render);
window.addEventListener('popstate', render);

const today = new Date();
const dateInput = $('#apply-form').elements.removalDate;
dateInput.min = toDateValue(today);
// 시연용 신청과 같은 3일 뒤를 기본값으로 둔다.
dateInput.value = toDateValue(new Date(today.getFullYear(), today.getMonth(), today.getDate() + 3));
$('#apply-form').elements.timeSlot.value = 'AFTERNOON';

loadMember().catch(() => {}).then(render);
