(() => {
  const $ = (s) => document.querySelector(s);
  const state = { patients: [], transfers: [], hospitals: [], teams: [], staff: [], editing: null, reportTimer: null };
  const csrf = () => ({ [document.querySelector('meta[name="csrf-header"]').content]: document.querySelector('meta[name="csrf-token"]').content });
  const esc = (v) => String(v ?? '—').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const toast = (msg, error=false) => { const el=$('#toast'); el.textContent=msg; el.className='toast show'+(error?' error':''); setTimeout(()=>el.classList.remove('show'),3600); };
  async function api(url, options={}) {
    const headers = { ...(options.body ? {'Content-Type':'application/json'} : {}), ...csrf(), ...(options.headers||{}) };
    const response = await fetch(url, { credentials:'same-origin', ...options, headers });
    if (response.status === 204) return null;
    const type = response.headers.get('content-type') || '';
    const data = type.includes('json') ? await response.json() : await response.text();
    if (!response.ok && response.status !== 202) {
      const message = data?.message || data?.detail || data?.title || (typeof data === 'string' ? data : `Ошибка ${response.status}`);
      throw new Error(message);
    }
    return data;
  }
  function normalizeRecord(record) {
    if (!record || typeof record !== 'object') return record;
    let id = record.id;
    if ((id === undefined || id === null) && record._links?.self?.href) {
      try {
        const pathname = new URL(record._links.self.href, window.location.origin).pathname;
        const match = pathname.match(/\/(\d+)\/?$/);
        if (match) id = Number(match[1]);
      } catch (_) { /* Ignore malformed links; unsafe actions are disabled below. */ }
    }
    return { ...record, id };
  }
  async function collection(path) {
    const data = await api('/'+path);
    if (Array.isArray(data)) return data.map(normalizeRecord);
    const embedded = data?._embedded || {};
    const key = Object.keys(embedded)[0];
    return key ? embedded[key].map(normalizeRecord) : [];
  }
  const date = v => v ? esc(v) : '—';
  const statusClass = s => /передан|завершен|completed/i.test(s||'') ? 'status-ok' : /отмен/i.test(s||'') ? 'status-off' : /пути|создан/i.test(s||'') ? 'status-wait' : 'status-neutral';
  async function loadAll() {
    try {
      const [patients, transfers, hospitals, teams, staff] = await Promise.all([
        collection('patients'), collection('custom/patient-transfers'), collection('hospitals'), collection('ambulance-teams'), collection('medical-staff')
      ]);
      Object.assign(state,{patients,transfers,hospitals,teams,staff});
      renderAll();
    } catch(e) { toast('Не удалось загрузить данные: '+e.message,true); }
  }
  function renderAll(){
    $('#stat-patients').textContent=state.patients.length; $('#stat-transfers').textContent=state.transfers.length;
    $('#stat-hospitals').textContent=state.hospitals.length; $('#stat-teams').textContent=state.teams.length;
    renderPatients(); renderTransfers(); renderHospitals(); renderTeams(); renderStaff(); renderRecent();
  }
  function rowEmpty(cols,msg='Нет записей'){return `<tr><td colspan="${cols}" class="empty-state">${msg}</td></tr>`;}
  function renderPatients(){
    const q=($('#patient-search')?.value||'').toLowerCase(); const rows=state.patients.filter(p=>[p.fullName,p.insuranceNumber,p.bloodType].join(' ').toLowerCase().includes(q));
    $('#patients-count').textContent=`Найдено: ${rows.length}`;
    $('#patients-table').innerHTML=rows.map(p=>`<tr><td>${esc(p.id)}</td><td class="patient-name">${esc(p.fullName)}</td><td>${date(p.birthDate)}</td><td>${esc(p.insuranceNumber)}</td><td><span class="blood-type">${esc(p.bloodType)}</span></td><td>${actions('patient',p.id)}</td></tr>`).join('')||rowEmpty(6,'Пациенты не найдены');
  }
  function renderTransfers(){
    const q=($('#transfer-search')?.value||'').toLowerCase(), st=$('#transfer-status')?.value||'';
    const rows=state.transfers.filter(t=>[t.patientId,t.ambulanceNumber,t.hospitalName,t.status].join(' ').toLowerCase().includes(q)&&(!st||t.status===st));
    $('#transfers-count').textContent=`Найдено: ${rows.length}`;
    $('#transfers-table').innerHTML=rows.map(t=>`<tr><td>${esc(t.id)}</td><td>${esc(t.patientId)}</td><td>${esc(t.ambulanceNumber)}</td><td>${esc(t.hospitalName)}</td><td><span class="status ${statusClass(t.status)}">${esc(t.status)}</span></td><td>${t.transferTimeMinutes}</td><td>${t.transferTimeMinutes>10?'<span class="delay-flag">Задержка</span>':'<span class="muted">В норме</span>'}</td><td>${actions('transfer',t.id)}</td></tr>`).join('')||rowEmpty(8,'Передачи не найдены');
  }
  function actions(type,id){
    if (id === undefined || id === null || id === '') return '<span class="muted">ID недоступен</span>';
    return `<div class="actions"><button class="action-link" data-edit="${type}" data-id="${esc(id)}">Изменить</button><button class="action-delete" data-delete="${type}" data-id="${esc(id)}">Удалить</button></div>`;
  }
  function renderHospitals(){const q=($('#hospital-search')?.value||'').toLowerCase(); const rows=state.hospitals.filter(x=>[x.name,x.address,x.specialization].join(' ').toLowerCase().includes(q));$('#hospitals-table').innerHTML=rows.map(x=>`<tr><td>${esc(x.id)}</td><td class="patient-name">${esc(x.name)}</td><td>${esc(x.address)}</td><td>${esc(x.phone)}</td><td>${esc(x.specialization)}</td><td>${actions('hospital',x.id)}</td></tr>`).join('')||rowEmpty(6);}
  function renderTeams(){const q=($('#team-search')?.value||'').toLowerCase();const rows=state.teams.filter(x=>[x.teamCode,x.vehicleNumber,x.shift,x.phone].join(' ').toLowerCase().includes(q));$('#teams-table').innerHTML=rows.map(x=>`<tr><td>${esc(x.id)}</td><td class="patient-name">${esc(x.teamCode)}</td><td>${esc(x.vehicleNumber)}</td><td>${esc(x.shift)}</td><td>${esc(x.phone)}</td><td>${actions('team',x.id)}</td></tr>`).join('')||rowEmpty(6);}
  function renderStaff(){const q=($('#staff-search')?.value||'').toLowerCase();const rows=state.staff.filter(x=>[x.fullName,x.position,x.qualification,x.phone].join(' ').toLowerCase().includes(q));$('#staff-table').innerHTML=rows.map(x=>`<tr><td>${esc(x.id)}</td><td class="patient-name">${esc(x.fullName)}</td><td>${esc(x.position)}</td><td>${esc(x.qualification)}</td><td>${esc(x.phone)}</td><td>${actions('staff',x.id)}</td></tr>`).join('')||rowEmpty(6);}
  function renderRecent(){const rows=[...state.transfers].sort((a,b)=>b.id-a.id).slice(0,6);$('#recent-transfers').innerHTML=rows.map(t=>`<tr><td>${esc(t.id)}</td><td>${esc(t.patientId)}</td><td>${esc(t.hospitalName)}</td><td><span class="status ${statusClass(t.status)}">${esc(t.status)}</span></td><td>${t.transferTimeMinutes} мин.</td></tr>`).join('')||rowEmpty(5,'Пока нет передач');}
  const configs={
    patient:{title:'Карточка пациента',path:'patients',fields:[['fullName','ФИО пациента','text',true],['birthDate','Дата рождения','date'],['insuranceNumber','Номер страхового полиса','text'],['bloodType','Группа крови','text']]},
    hospital:{title:'Больница',path:'hospitals',fields:[['name','Название учреждения','text',true],['address','Адрес','text',true],['phone','Телефон','tel'],['specialization','Специализация','text']]},
    team:{title:'Бригада СМП',path:'ambulance-teams',fields:[['teamCode','Код бригады','text',true],['vehicleNumber','Номер автомобиля','text',true],['shift','Смена','text',true],['phone','Телефон','tel']]},
    staff:{title:'Медицинский сотрудник',path:'medical-staff',fields:[['fullName','ФИО','text',true],['position','Должность','text',true],['qualification','Квалификация','text'],['phone','Телефон','tel']]}
  };
  function openModal(type,record=null){
    state.editing={type,id:record?.id||null}; const cfg=configs[type]; $('#modal-title').textContent=(record?'Редактирование: ':'Добавление: ')+cfg.title;
    $('#modal-fields').innerHTML=cfg.fields.map(([name,label,input,required])=>`<label class="field"><span>${label}${required?' *':''}</span><input name="${name}" type="${input}" ${required?'required':''} value="${esc(record?.[name]??'').replaceAll('—','')}"></label>`).join('');
    $('#modal').classList.add('open');
  }
  function transferModal(record=null){
    state.editing={type:'transfer',id:record?.id||null}; $('#modal-title').textContent=record?'Изменить передачу':'Оформить передачу пациента';
    const select=(name,label,items,key,text)=>`<label class="field"><span>${label} *</span><select name="${name}" required><option value="">Выберите...</option>${items.map(x=>`<option value="${x.id}" ${Number(record?.[key])===x.id?'selected':''}>${esc(text(x))}</option>`).join('')}</select></label>`;
    $('#modal-fields').innerHTML=`${select('patientId','Пациент',state.patients,'patientId',x=>`${x.fullName} (ID ${x.id})`)}${select('ambulanceTeamId','Бригада СМП',state.teams,'ambulanceTeamId',x=>`${x.teamCode} — ${x.vehicleNumber}`)}${select('hospitalId','Больница',state.hospitals,'hospitalId',x=>x.name)}${select('medicalStaffId','Ответственный медработник',state.staff,'medicalStaffId',x=>`${x.fullName} — ${x.position}`)}<label class="field"><span>Статус *</span><select name="status" required>${['Создана','В пути','Передан','Завершена','Отменена'].map(s=>`<option ${record?.status===s?'selected':''}>${s}</option>`).join('')}</select></label><label class="field"><span>Время передачи, минут *</span><input name="transferTimeMinutes" type="number" min="0" required value="${record?.transferTimeMinutes??0}"></label><p class="field-note">При времени более 10 минут система отметит передачу как задержанную.</p>`;
    $('#modal').classList.add('open');
  }
  function newHospitalTransferModal(){
    state.editing={type:'transfer-new-hospital',id:null}; $('#modal-title').textContent='Передача в новую больницу';
    const select=(name,label,items,text)=>`<label class="field"><span>${label} *</span><select name="${name}" required><option value="">Выберите...</option>${items.map(x=>`<option value="${x.id}">${esc(text(x))}</option>`).join('')}</select></label>`;
    $('#modal-fields').innerHTML=`${select('patientId','Пациент',state.patients,x=>`${x.fullName} (ID ${x.id})`)}${select('ambulanceTeamId','Бригада СМП',state.teams,x=>`${x.teamCode} — ${x.vehicleNumber}`)}${select('medicalStaffId','Ответственный медработник',state.staff,x=>`${x.fullName} — ${x.position}`)}<label class="field"><span>Название больницы *</span><input name="hospitalName" required></label><label class="field"><span>Адрес больницы *</span><input name="hospitalAddress" required></label><label class="field"><span>Телефон</span><input name="phone" type="tel"></label><label class="field"><span>Специализация</span><input name="specialization"></label><label class="field"><span>Статус *</span><select name="status" required><option>Создана</option><option>В пути</option><option>Передан</option><option>Завершена</option></select></label><label class="field"><span>Время передачи, минут *</span><input name="transferTimeMinutes" type="number" min="0" value="0" required></label><p class="field-note">Больница будет создана в справочнике в рамках одной транзакции с передачей.</p>`;
    $('#modal').classList.add('open');
  }
  function closeModal(){ $('#modal').classList.remove('open'); state.editing=null; }
  $('#entity-form').addEventListener('submit',async e=>{
    e.preventDefault(); if(!state.editing)return; const {type,id}=state.editing;
    if (id !== null && (!Number.isInteger(Number(id)) || Number(id) <= 0)) { toast('Не удалось определить ID записи. Обновите страницу.', true); return; }
    const data=Object.fromEntries(new FormData(e.target).entries());
    try{
      if(type==='transfer-new-hospital') await api('/custom/patient-transfers/with-new-hospital',{method:'POST',body:JSON.stringify({...data,patientId:+data.patientId,ambulanceTeamId:+data.ambulanceTeamId,medicalStaffId:+data.medicalStaffId,transferTimeMinutes:+data.transferTimeMinutes})});
      else if(type==='transfer') await api('/custom/patient-transfers'+(id?'/'+id:''),{method:id?'PUT':'POST',body:JSON.stringify({...data,patientId:+data.patientId,ambulanceTeamId:+data.ambulanceTeamId,hospitalId:+data.hospitalId,medicalStaffId:+data.medicalStaffId,transferTimeMinutes:+data.transferTimeMinutes})});
      else await api('/'+configs[type].path+(id?'/'+id:''),{method:id?'PUT':'POST',body:JSON.stringify(data)});
      closeModal(); toast('Изменения сохранены.'); await loadAll();
    }catch(err){toast(err.message,true);}
  });
  async function remove(type,id){
    if (!Number.isInteger(Number(id)) || Number(id) <= 0) { toast('Некорректный ID записи. Обновите список.', true); return; }
    if(!confirm('Удалить выбранную запись?'))return;
    try {
      if(type==='transfer') await api('/custom/patient-transfers/'+encodeURIComponent(id),{method:'DELETE'});
      else await api('/'+configs[type].path+'/'+encodeURIComponent(id),{method:'DELETE'});
      toast('Запись удалена.'); await loadAll();
    } catch(e) {
      const message = /целостности|связ|constraint|foreign key/i.test(e.message)
        ? 'Нельзя удалить запись: с ней связаны другие данные. Сначала удалите или переназначьте связанные передачи.'
        : e.message;
      toast(message,true);
    }
  }
  document.addEventListener('click',e=>{
    const nav=e.target.closest('[data-view]'); if(nav){showView(nav.dataset.view);return;}
    const action=e.target.closest('[data-action]')?.dataset.action;
    if(action==='new-patient')openModal('patient'); if(action==='new-hospital')openModal('hospital');if(action==='new-team')openModal('team');if(action==='new-staff')openModal('staff');if(action==='new-transfer-hospital'){if(!state.patients.length||!state.teams.length||!state.staff.length){toast('Для передачи сначала добавьте пациента, бригаду и медработника.',true);return;}newHospitalTransferModal();} if(action==='new-transfer'){if(!state.patients.length||!state.teams.length||!state.hospitals.length||!state.staff.length){toast('Для передачи сначала добавьте пациента, бригаду, больницу и медработника.',true);return;}transferModal();}
    const edit=e.target.closest('[data-edit]'); if(edit){const type=edit.dataset.edit,id=+edit.dataset.id,rec=state[type==='team'?'teams':type==='staff'?'staff':type==='hospital'?'hospitals':type==='patient'?'patients':'transfers'].find(x=>x.id===id);type==='transfer'?transferModal(rec):openModal(type,rec);}
    const del=e.target.closest('[data-delete]'); if(del)remove(del.dataset.delete,+del.dataset.id);
  });
  function showView(name){document.querySelectorAll('.view').forEach(x=>x.classList.toggle('active',x.id==='view-'+name));document.querySelectorAll('.nav-link').forEach(x=>x.classList.toggle('active',x.dataset.view===name));const labels={overview:'Обзор',patients:'Пациенты',transfers:'Передачи пациентов',hospitals:'Больницы',teams:'Бригады СМП',staff:'Медицинский персонал',reports:'Отчёты'};$('#crumb').textContent=labels[name];$('#page-title').textContent=name==='overview'?'Обзор системы':labels[name];}
  ['patient-search','transfer-search','transfer-status','hospital-search','team-search','staff-search'].forEach(id=>$('#'+id)?.addEventListener('input',()=>({ 'patient-search':renderPatients,'transfer-search':renderTransfers,'transfer-status':renderTransfers,'hospital-search':renderHospitals,'team-search':renderTeams,'staff-search':renderStaff}[id])()));
  $('#modal-close').onclick=closeModal;$('#modal-cancel').onclick=closeModal;$('#modal').addEventListener('click',e=>{if(e.target.id==='modal')closeModal();});$('#refresh-btn').onclick=loadAll;
  $('#create-report').onclick=async()=>{try{const r=await api('/custom/reports',{method:'POST'});$('#report-result').innerHTML=`<div class="report-progress"><span class="spinner"></span><div><b>Отчёт №${r.id} формируется</b><p>Можно продолжать работу — отчёт создаётся в фоновом режиме.</p></div></div>`;pollReport(r.id);}catch(e){toast(e.message,true);}};
  async function pollReport(id){clearInterval(state.reportTimer);let attempts=0;const check=async()=>{try{const r=await api('/custom/reports/'+id);if(typeof r==='string'){clearInterval(state.reportTimer);$('#report-result').innerHTML=`<div class="report-ready"><div><b>Отчёт №${id} готов</b><p>Формирование завершено успешно.</p></div><button class="button button-primary" id="open-report">Открыть отчёт</button></div>`;$('#open-report').onclick=()=>{const w=window.open('','_blank');w.document.open();w.document.write(r);w.document.close();};}else if(r.status==='ERROR'){clearInterval(state.reportTimer);toast(r.message,true);}else if(++attempts>30){clearInterval(state.reportTimer);toast('Отчёт всё ещё формируется. Попробуйте обновить позже.');}}catch(e){if(++attempts>30)clearInterval(state.reportTimer);}};await check();state.reportTimer=setInterval(check,1500);}
  loadAll();
})();
