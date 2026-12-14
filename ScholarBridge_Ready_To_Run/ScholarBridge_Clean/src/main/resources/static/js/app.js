const API = '';
const state = { profile: null, all: [], matches: [], saved: [], page: 'discover', admin: false };
const $ = (id) => document.getElementById(id);

async function request(path, options = {}) {
  const response = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  const raw = await response.text();
  let data;
  try { data = raw ? JSON.parse(raw) : null; } catch { data = raw; }
  if (!response.ok) throw new Error(data?.error || `Request failed (${response.status})`);
  return data;
}
function showNotice(message, isError = false) {
  const box = $('notice'); box.textContent = message; box.classList.remove('hidden');
  box.style.background = isError ? '#fff0f0' : '#fff6e4';
  box.style.color = isError ? '#a33' : '#87621c';
}
function clearNotice() { $('notice').classList.add('hidden'); }
function enterApp(profile, admin = false) {
  // Admin sessions do not have student marks/income; keep profile null for admins.
  state.profile = admin ? null : profile; state.admin = admin;
  $('loginView').classList.add('hidden'); $('appView').classList.remove('hidden');
  const name = admin ? 'Administrator' : profile.name;
  $('sideName').textContent = name; $('sideEmail').textContent = admin ? 'Admin access' : profile.email;
  $('avatar').textContent = name.charAt(0).toUpperCase(); $('topAvatar').textContent = name.charAt(0).toUpperCase();
  $('welcomeTitle').textContent = admin ? 'Welcome, Administrator. Manage opportunities.' : `Welcome, ${profile.name}. Find your next opportunity.`;
  $('adminNav').classList.toggle('hidden', !admin);
  $('searchBox').classList.toggle('hidden', admin);
  loadDashboard().catch(err => showNotice(err.message, true));
}
async function loadDashboard() {
  clearNotice();
  const [all, saved] = await Promise.all([
    request('/api/scholarships'),
    state.profile?.email ? request('/api/saved?email=' + encodeURIComponent(state.profile.email)) : Promise.resolve([])
  ]);
  state.all = all; state.saved = saved;
  // Eligibility applies only to student profiles. Admins have no marks/income.
  if (!state.admin && state.profile) {
    state.matches = await request('/api/eligible', { method: 'POST', body: JSON.stringify(state.profile) });
  } else {
    state.matches = [];
  }
  $('totalCount').textContent = all.length;
  $('matchCount').textContent = state.profile ? state.matches.length : '—';
  $('savedCount').textContent = saved.length;
  renderCurrentPage();
}
function renderCards(items) {
  const list = $('scholarshipList'); list.innerHTML = '';
  if (!items.length) {
    list.innerHTML = '<div class="empty">No scholarships found. Try another search or check your profile details.</div>'; return;
  }
  const savedIds = new Set(state.saved.map(s => s.id));
  items.forEach(s => {
    const isSaved = savedIds.has(s.id);
    const card = document.createElement('article'); card.className = 'scholarship-card';
    card.innerHTML = `<div class="card-top"><div><h4></h4><div class="provider"></div></div><div class="amount"></div></div>
      <div class="details"><span class="pill"></span><span class="pill"></span><span class="pill"></span></div>
      <div class="card-actions"><span class="deadline"></span><div class="actions"></div></div>`;
    card.querySelector('h4').textContent = s.name;
    card.querySelector('.provider').textContent = s.provider || 'Scholarship provider';
    card.querySelector('.amount').textContent = `₹${Number(s.amount).toLocaleString('en-IN')}`;
    const pills = card.querySelectorAll('.pill');
    pills[0].textContent = `Minimum ${s.minimumMarks}%`;
    pills[1].textContent = `Income ≤ ₹${Number(s.maximumIncome).toLocaleString('en-IN')}`;
    pills[2].textContent = s.eligibleCourse || 'Any course';
    card.querySelector('.deadline').textContent = `Deadline: ${s.deadline || 'Not specified'}`;
    const actions = card.querySelector('.actions');
    if (state.admin) {
      const del = document.createElement('button'); del.className = 'delete-btn'; del.textContent = 'Delete';
      del.onclick = async () => { if (!confirm(`Delete ${s.name}?`)) return; try { await request(`/api/admin/scholarships/${s.id}`, { method: 'DELETE' }); await loadDashboard(); showNotice('Scholarship deleted.'); } catch(e) { showNotice(e.message, true); } };
      actions.append(del);
    } else {
      const save = document.createElement('button'); save.className = 'save-btn' + (isSaved ? ' saved' : ''); save.textContent = isSaved ? '♥ Saved' : '♡ Save';
      save.onclick = async () => { try { if (isSaved) await request(`/api/saved?email=${encodeURIComponent(state.profile.email)}&id=${s.id}`, { method: 'DELETE' }); else await request('/api/saved', { method: 'POST', body: JSON.stringify({ email: state.profile.email, id: s.id }) }); await loadDashboard(); } catch(e) { showNotice(e.message, true); } };
      actions.append(save);
    }
    list.append(card);
  });
}
function renderCurrentPage() {
  const page = state.page;
  $('adminPanel').classList.toggle('hidden', page !== 'admin');
  $('searchBox').classList.toggle('hidden', page === 'admin');
  const titles = { discover: ['Explore opportunities', 'Explore scholarships', 'Find opportunities from different providers.'], forMe: ['Scholarships for me', 'Matching scholarships', 'Based on your marks, family income and course.'], saved: ['Your saved scholarships', 'Saved scholarships', 'Opportunities you bookmarked for later.'], admin: ['Admin workspace', 'Manage scholarships', 'Add or remove scholarship records.'] };
  $('pageTitle').textContent = titles[page][0]; $('sectionTitle').textContent = titles[page][1]; $('sectionSubtitle').textContent = titles[page][2];
  let items = page === 'forMe' ? state.matches : page === 'saved' ? state.saved : state.all;
  if (page === 'admin') items = state.all;
  const q = $('searchBox').value.trim().toLowerCase();
  if (q && page !== 'admin') items = items.filter(s => `${s.name} ${s.provider} ${s.eligibleCourse}`.toLowerCase().includes(q));
  renderCards(items);
}
$('profileForm').addEventListener('submit', async (event) => {
  event.preventDefault(); $('loginError').textContent = '';
  const profile = { name: $('studentName').value.trim(), email: $('studentEmail').value.trim(), course: $('course').value,
    marks: Number($('marks').value), income: Number($('income').value) };
  if (!profile.name || !profile.email || !Number.isFinite(profile.marks) || profile.marks < 0 || profile.marks > 100 || profile.income < 0) {
    $('loginError').textContent = 'Please enter valid profile details.'; return;
  }
  try { await request('/api/health'); enterApp(profile); } catch(e) { $('loginError').textContent = e.message; }
});
$('studentTab').onclick = () => { $('studentTab').classList.add('active'); $('adminTab').classList.remove('active'); $('studentFields').classList.remove('hidden'); $('adminFields').classList.add('hidden'); };
$('adminTab').onclick = () => { $('adminTab').classList.add('active'); $('studentTab').classList.remove('active'); $('adminFields').classList.remove('hidden'); $('studentFields').classList.add('hidden'); };
$('adminLogin').onclick = async () => { $('loginError').textContent = ''; try { const result = await request('/api/admin/login', { method: 'POST', body: JSON.stringify({ pin: $('adminPin').value }) }); if (!result.success) throw new Error('Incorrect admin PIN.'); enterApp({ name: 'Administrator', email: '' }, true); } catch(e) { $('loginError').textContent = e.message; } };
document.querySelectorAll('.nav[data-page]').forEach(button => button.addEventListener('click', () => {
  if (button.dataset.page === 'admin' && !state.admin) return;
  state.page = button.dataset.page; document.querySelectorAll('.nav').forEach(n => n.classList.toggle('active', n === button)); renderCurrentPage(); clearNotice();
}));
$('searchBox').addEventListener('input', renderCurrentPage);
$('logout').onclick = () => { state.profile = null; state.admin = false; state.page = 'discover'; $('appView').classList.add('hidden'); $('loginView').classList.remove('hidden'); $('profileForm').reset(); $('studentTab').click(); };
$('addForm').addEventListener('submit', async (event) => {
  event.preventDefault(); const form = new FormData(event.target); const body = Object.fromEntries(form.entries());
  ['minimumMarks','maximumIncome','amount'].forEach(k => body[k] = Number(body[k]));
  try { await request('/api/admin/scholarships', { method: 'POST', body: JSON.stringify(body) }); event.target.reset(); await loadDashboard(); showNotice('Scholarship added successfully.'); }
  catch(e) { showNotice(e.message, true); }
});
