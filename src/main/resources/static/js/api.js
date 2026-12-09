// Misma origen si la página se sirve desde Spring (puerto 8081); si no, apunta al backend.
const API = location.port === '8081' ? '' : 'http://localhost:8081';

const sesion = {
    get token() { return localStorage.getItem('fm_token'); },
    get usuario() { return JSON.parse(localStorage.getItem('fm_usuario') || 'null'); },
    guardar(t) {
        localStorage.setItem('fm_token', t.token);
        if (t.usuario) localStorage.setItem('fm_usuario', JSON.stringify(t.usuario));
        if (t.perfil) localStorage.setItem('fm_perfil', t.perfil);
    },
    cerrar() { localStorage.clear(); location.href = 'login.html'; }
};

// Todas las peticiones a /api/** llevan Authorization: Bearer <JWT>
async function api(ruta, { metodo = 'GET', cuerpo } = {}) {
    const h = { 'Content-Type': 'application/json' };
    if (sesion.token) h.Authorization = 'Bearer ' + sesion.token;
    const r = await fetch(API + ruta, { method: metodo, headers: h, body: cuerpo ? JSON.stringify(cuerpo) : undefined });
    const texto = await r.text();
    const datos = texto ? JSON.parse(texto) : null;
    if (r.status === 401 && !ruta.startsWith('/api/auth')) { sesion.cerrar(); }
    if (!r.ok) throw new Error((datos && datos.error) || 'Error ' + r.status);
    return datos;
}

function esc(s) { return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])); }

function aviso(msg, error) {
    let t = document.getElementById('toast');
    if (!t) { t = document.createElement('div'); t.id = 'toast'; document.body.appendChild(t); }
    t.textContent = msg; t.className = error ? 'err' : ''; t.style.display = 'block';
    setTimeout(() => t.style.display = 'none', 3500);
}

// Exige sesión y pinta la barra de navegación
function iniciar(activa) {
    if (!sesion.token) { location.href = 'login.html'; return; }
    const links = [['catalogo.html', 'Catálogo'], ['moodmatch.html', 'MoodMatch'], ['maratones.html', 'Maratones'], ['perfil.html', 'Perfil']];
    const u = sesion.usuario;
    document.body.insertAdjacentHTML('afterbegin',
        `<nav><b>FlickMind</b>${links.map(([h, t]) => `<a href="${h}" class="${h === activa ? 'on' : ''}">${t}</a>`).join('')}
     <span class="sp"></span><span class="mut">${esc(u ? u.nombres : '')} · ${esc(localStorage.getItem('fm_perfil') || '')}</span>
     <button class="sec mini" onclick="sesion.cerrar()">Salir</button></nav>`);
}

function tarjetaPeli(p) {
    return `<a class="card peli" href="pelicula.html?id=${encodeURIComponent(p.id)}">
    <img src="${esc(p.posterUrl)}" alt="" onerror="this.style.visibility='hidden'">
    <div><b>${esc(p.titulo)}</b><br><small>${p.anio} · ${esc(p.genero)} · ★ ${p.rating}</small></div></a>`;
}