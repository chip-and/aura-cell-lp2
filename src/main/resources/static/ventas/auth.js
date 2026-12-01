(() => {
  const tokenKey = 'ventas.jwt';
  const loginPath = '/ventas/login/index.html';
  const isLogin = window.location.pathname.startsWith('/ventas/login/');
  if ('serviceWorker' in navigator && window.isSecureContext) {
    navigator.serviceWorker.register('/service-worker.js', { updateViaCache: 'none' }).catch(() => {});
  }
  if (isLogin) return;

  const token = localStorage.getItem(tokenKey);
  if (!token) {
    window.location.replace(loginPath);
    return;
  }

  const digitOnlySelector = 'input[type="tel"], input[data-digits-only="true"]';
  const digitLimit = (input) => {
    const configured = Number(input.dataset.digitsMax || input.maxLength || 15);
    return Number.isFinite(configured) && configured > 0 ? configured : 15;
  };
  const sanitizeDigitInput = (input) => {
    if (!(input instanceof HTMLInputElement) || !input.matches(digitOnlySelector)) return;
    const oldValue = input.value;
    const oldCursor = input.selectionStart ?? oldValue.length;
    const maxDigits = digitLimit(input);
    const cleanValue = oldValue.replace(/[^0-9]/g, '').slice(0, maxDigits);
    if (oldValue === cleanValue) return;
    const cursor = oldValue.slice(0, oldCursor).replace(/[^0-9]/g, '').length;
    input.value = cleanValue;
    try { input.setSelectionRange(Math.min(cursor, cleanValue.length), Math.min(cursor, cleanValue.length)); } catch {}
  };
  document.addEventListener('beforeinput', (event) => {
    const input = event.target;
    if (!(input instanceof HTMLInputElement) || !input.matches(digitOnlySelector)) return;
    if (event.inputType === 'insertText' && event.data && /[^0-9]/.test(event.data)) event.preventDefault();
    if (event.inputType === 'insertText' && event.data) {
      const selected = (input.selectionEnd ?? input.value.length) - (input.selectionStart ?? input.value.length);
      if (input.value.length - selected + event.data.length > digitLimit(input)) event.preventDefault();
    }
  }, true);
  document.addEventListener('input', (event) => sanitizeDigitInput(event.target), true);
  document.addEventListener('focusin', (event) => sanitizeDigitInput(event.target), true);
  document.addEventListener('click', (event) => {
    const submitter = event.target.closest?.('button[type="submit"], input[type="submit"], button:not([type])');
    const form = submitter?.form;
    form?.querySelectorAll(digitOnlySelector).forEach(sanitizeDigitInput);
  }, true);
  document.addEventListener('keydown', (event) => {
    if (event.key !== 'Enter') return;
    const form = event.target.closest?.('form');
    form?.querySelectorAll(digitOnlySelector).forEach(sanitizeDigitInput);
  }, true);
  document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll(digitOnlySelector).forEach((input) => {
      input.inputMode = 'numeric';
      sanitizeDigitInput(input);
    });
  });

  const nativeFetch = window.fetch.bind(window);
  window.fetch = (input, options = {}) => {
    const headers = new Headers(options.headers || (input instanceof Request ? input.headers : undefined));
    const requestUrl = input instanceof Request ? input.url : input;
    const resolvedUrl = new URL(requestUrl, window.location.href);
    const requestMethod = (options.method || (input instanceof Request ? input.method : 'GET')).toUpperCase();
    const publicDocumentCatalog = resolvedUrl.pathname === '/api/clientes/tipos-documento' && requestMethod === 'GET';
    if (resolvedUrl.origin === window.location.origin && !publicDocumentCatalog) {
      headers.set('Authorization', `Bearer ${token}`);
    }
    return nativeFetch(input, { ...options, headers }).then(response => {
      if (response.status === 401) {
        localStorage.removeItem(tokenKey);
        window.location.replace(loginPath);
      }
      return response;
    });
  };

  window.showAppToast = (message, type = 'success') => {
    let viewport = document.querySelector('.app-toast-viewport');
    if (!viewport) {
      viewport = document.createElement('div');
      viewport.className = 'app-toast-viewport';
      viewport.setAttribute('aria-live', 'polite');
      viewport.setAttribute('aria-atomic', 'false');
      document.body.appendChild(viewport);
    }
    const toast = document.createElement('div');
    toast.className = `app-toast app-toast-${type}`;
    toast.setAttribute('role', type === 'danger' ? 'alert' : 'status');
    const text = document.createElement('span');
    text.textContent = message;
    const close = document.createElement('button');
    close.type = 'button';
    close.className = 'app-toast-close';
    close.setAttribute('aria-label', 'Cerrar aviso');
    close.innerHTML = '&times;';
    close.addEventListener('click', () => toast.remove());
    toast.append(text, close);
    viewport.appendChild(toast);
    window.setTimeout(() => toast.remove(), 5000);
  };

  document.addEventListener('DOMContentLoaded', () => {
    let sidebarMenu = null;
    const originalHeader = document.querySelector('.app-header, header.navbar');
    if (originalHeader) {
      const header = document.createElement('header');
      header.className = 'app-header app-unified-header';
      const inner = document.createElement('div');
      inner.className = 'container-fluid app-unified-header-inner';
      const toggle = document.createElement('button');
      toggle.className = 'app-shell-toggle';
      toggle.type = 'button';
      toggle.setAttribute('aria-label', 'Abrir o contraer el menú lateral');
      toggle.setAttribute('aria-controls', 'app-shell-sidebar');
      toggle.setAttribute('aria-expanded', 'true');
      toggle.innerHTML = '<i class="bi bi-list" aria-hidden="true"></i>';
      const brand = document.createElement('a');
      brand.className = 'app-shell-brand';
      brand.href = '/ventas/dashboard/index.html';
      brand.innerHTML = '<i class="bi bi-phone-fill" aria-hidden="true"></i><span>Sistema de ventas</span>';
      inner.append(toggle, brand);
      header.appendChild(inner);
      originalHeader.replaceWith(header);
      document.querySelectorAll('.app-sidebar').forEach(sidebar => sidebar.remove());
      document.body.classList.add('app-unified-layout');

      const mainContent = document.querySelector('.app-main') || document.querySelector('main');
      if (mainContent) {
        const sidebar = document.createElement('aside');
        sidebar.id = 'app-shell-sidebar';
        sidebar.className = 'app-shell-sidebar';
        const nav = document.createElement('nav');
        nav.className = 'app-shell-nav';
        nav.setAttribute('aria-label', 'Módulos del sistema');
        const heading = document.createElement('div');
        heading.className = 'app-shell-nav-heading';
        heading.textContent = 'Módulos';
        sidebarMenu = document.createElement('div');
        sidebarMenu.className = 'app-shell-module-list';
        nav.append(heading, sidebarMenu);
        sidebar.appendChild(nav);
        mainContent.parentElement.insertBefore(sidebar, mainContent);

        if (mainContent.parentElement === document.body) document.body.classList.add('app-shell-body-grid');
        if (mainContent.parentElement.closest('.app-wrapper')) document.body.classList.add('app-shell-wrapper-grid');

        const backdrop = document.createElement('button');
        backdrop.type = 'button';
        backdrop.className = 'app-shell-backdrop';
        backdrop.setAttribute('aria-label', 'Cerrar menú lateral');
        document.body.appendChild(backdrop);
        const closeSidebar = () => {
          document.body.classList.remove('sidebar-open');
          toggle.setAttribute('aria-expanded', String(!document.body.classList.contains('sidebar-collapsed')));
        };
        backdrop.addEventListener('click', closeSidebar);
        sidebarMenu.addEventListener('click', event => {
          if (event.target.closest('a[href]') && window.matchMedia('(max-width: 991.98px)').matches) closeSidebar();
        });
        document.addEventListener('keydown', event => { if (event.key === 'Escape') closeSidebar(); });
        toggle.addEventListener('click', () => {
          if (window.matchMedia('(max-width: 991.98px)').matches) {
            const open = document.body.classList.toggle('sidebar-open');
            toggle.setAttribute('aria-expanded', String(open));
          } else {
            const collapsed = document.body.classList.toggle('sidebar-collapsed');
            toggle.setAttribute('aria-expanded', String(!collapsed));
          }
        });
      } else {
        toggle.hidden = true;
      }
    }

    fetch('/auth/me').then(response => response.ok ? response.json() : null).then(user => {
      if (!user) return;
      const brand = document.querySelector('.app-shell-brand');
      if (brand) brand.href = user.rol === 'TECNICO'
        ? '/ventas/reparaciones/index.html'
        : '/ventas/dashboard/index.html';
      if (user.rol === 'ALMACEN') {
        ['registerSaleButton', 'clientsMetricCard', 'salesMetricCard'].forEach(id => {
          document.getElementById(id)?.setAttribute('hidden', '');
        });
      }
      const modules = [
        { label: 'Inicio', href: '/ventas/dashboard/index.html', icon: 'bi-speedometer2', roles: ['ADMIN', 'VENDEDOR', 'ALMACEN'] },
        { label: 'Ventas', href: '/ventas/ventas/index.html', icon: 'bi-receipt', roles: ['ADMIN', 'VENDEDOR'] },
        { label: 'Solicitudes', href: '/ventas/reservas/index.html', icon: 'bi-bookmark-check', roles: ['ADMIN', 'VENDEDOR'] },
        { label: 'Caja diaria', href: '/ventas/caja/index.html', icon: 'bi-cash-coin', roles: ['ADMIN', 'VENDEDOR'] },
        { label: 'Clientes', href: '/ventas/clientes/index.html', icon: 'bi-people', roles: ['ADMIN', 'VENDEDOR'] },
        { label: 'Reparaciones', href: '/ventas/reparaciones/index.html', icon: 'bi-tools', roles: ['ADMIN', 'TECNICO'] },
        { label: 'Productos', href: '/ventas/productos/index.html', icon: 'bi-box-seam', roles: ['ADMIN', 'ALMACEN'] },
        { label: 'Celulares', href: '/ventas/celulares/index.html', icon: 'bi-phone', roles: ['ADMIN', 'ALMACEN'] },
        { label: 'Compras', href: '/ventas/compras/index.html', icon: 'bi-bag', roles: ['ADMIN', 'ALMACEN'] },
        { label: 'Inventario', href: '/ventas/inventario/index.html', icon: 'bi-boxes', roles: ['ADMIN', 'ALMACEN'] },
        { label: 'Proveedores', href: '/ventas/proveedores/index.html', icon: 'bi-truck', roles: ['ADMIN', 'ALMACEN'] },
        { label: 'Reportes', href: '/ventas/reportes/index.html', icon: 'bi-bar-chart', roles: ['ADMIN', 'VENDEDOR', 'ALMACEN'] },
        { label: 'Notas de débito', href: '/ventas/notas-debito/index.html', icon: 'bi-file-earmark-plus', roles: ['ADMIN'] },
        { label: 'Planillas y pagos', href: '/ventas/planillas/index.html', icon: 'bi-wallet2', roles: ['ADMIN'] },
        { label: 'Trabajadores', href: '/ventas/trabajadores/index.html', icon: 'bi-person-badge', roles: ['ADMIN'] },
        { label: 'WhatsApp', href: '/ventas/whatsapp/index.html', icon: 'bi-whatsapp', roles: ['ADMIN'] },
        { label: 'Auditoría', href: '/ventas/auditoria/index.html', icon: 'bi-clock-history', roles: ['ADMIN'] },
        { label: 'Configuración', href: '/ventas/configuracion/index.html', icon: 'bi-gear', roles: ['ADMIN'] },
        { label: 'Usuarios', href: '/ventas/usuarios/index.html', icon: 'bi-person-gear', roles: ['ADMIN'] }
      ];
      const currentPath = window.location.pathname;
      if (sidebarMenu) {
        modules.filter(module => !module.roles || module.roles.includes(user.rol)).forEach(module => {
          const link = document.createElement('a');
          link.className = 'app-shell-module-link';
          link.href = module.href;
          link.title = module.label;
          if (currentPath === module.href) {
            link.classList.add('is-active');
            link.setAttribute('aria-current', 'page');
          }
          const icon = document.createElement('i');
          icon.className = `bi ${module.icon}`;
          icon.setAttribute('aria-hidden', 'true');
          const label = document.createElement('span');
          label.className = 'app-shell-module-label';
          label.textContent = module.label;
          link.append(icon, label);
          sidebarMenu.appendChild(link);
        });
      }
    }).catch(() => {});

    const header = document.querySelector('.app-header .container-fluid, header.navbar');
    if (!header || document.querySelector('.app-session-tools')) return;
    const tools = document.createElement('div');
    tools.className = 'app-session-tools';

    const notifications = document.createElement('div');
    notifications.className = 'session-notifications';
    const bell = document.createElement('button');
    bell.type = 'button';
    bell.className = 'session-bell';
    bell.setAttribute('aria-label', 'Notificaciones');
    bell.setAttribute('aria-expanded', 'false');
    bell.innerHTML = '<i class="bi bi-bell"></i><span class="session-notification-count" hidden>0</span>';
    const panel = document.createElement('section');
    panel.className = 'session-notification-panel';
    panel.hidden = true;
    const panelHeading = document.createElement('div');
    panelHeading.className = 'session-notification-heading';
    const panelTitle = document.createElement('strong');
    panelTitle.textContent = 'Notificaciones';
    const markAll = document.createElement('button');
    markAll.type = 'button';
    markAll.className = 'session-mark-all';
    markAll.textContent = 'Leer todas';
    panelHeading.append(panelTitle, markAll);
    const panelItems = document.createElement('div');
    panelItems.className = 'session-notification-items';
    panel.append(panelHeading, panelItems);
    notifications.append(bell, panel);

    const profile = document.createElement('a');
    profile.className = 'session-profile-link';
    profile.href = '/ventas/perfil/index.html';
    profile.setAttribute('aria-label', 'Abrir mi perfil');
    const profileIcon = document.createElement('i');
    profileIcon.className = 'bi bi-person session-profile-icon';
    profileIcon.setAttribute('aria-hidden', 'true');
    const avatar = document.createElement('img');
    avatar.className = 'session-profile-avatar';
    avatar.alt = '';
    avatar.hidden = true;
    avatar.decoding = 'async';
    avatar.referrerPolicy = 'same-origin';
    const ocultarAvatar = () => {
      avatar.hidden = true;
      avatar.removeAttribute('src');
      profileIcon.hidden = false;
    };
    avatar.addEventListener('error', ocultarAvatar);
    const identity = document.createElement('span');
    identity.className = 'session-profile-identity';
    identity.textContent = 'Mi perfil';
    profile.append(avatar, profileIcon, identity);

    const logout = document.createElement('button');
    logout.type = 'button';
    logout.className = 'btn btn-outline-secondary btn-sm session-logout';
    logout.textContent = 'Cerrar sesión';
    logout.addEventListener('click', () => {
      localStorage.removeItem(tokenKey);
      window.location.replace(loginPath);
    });
    tools.append(notifications, profile, logout);
    header.appendChild(tools);

    let sonidoHabilitado = false;
    let conteoAnterior = null;
    const markAsRead = async id => {
      try {
        await fetch(`/api/notificaciones/${id}/leida`, { method: 'PUT' });
        await refreshNotifications();
      } catch { /* el siguiente refresco vuelve a consultar el estado guardado */ }
    };
    const playTone = () => {
      try {
        const AudioContextType = window.AudioContext || window.webkitAudioContext;
        if (!AudioContextType) return;
        const context = new AudioContextType();
        const oscillator = context.createOscillator();
        const gain = context.createGain();
        oscillator.type = 'sine'; oscillator.frequency.value = 880;
        gain.gain.setValueAtTime(.08, context.currentTime);
        gain.gain.exponentialRampToValueAtTime(.001, context.currentTime + .18);
        oscillator.connect(gain); gain.connect(context.destination);
        oscillator.start(); oscillator.stop(context.currentTime + .18);
        oscillator.onended = () => context.close();
      } catch { /* el navegador puede bloquear audio hasta una interacción */ }
    };
    const refreshNotifications = async () => {
      try {
        const response = await fetch('/api/notificaciones');
        if (!response.ok) return;
        const inbox = await response.json();
        const count = Number(inbox.noLeidas || 0);
        const badge = bell.querySelector('.session-notification-count');
        badge.textContent = count > 99 ? '99+' : String(count);
        badge.hidden = count === 0;
        bell.setAttribute('aria-label', count ? `${count} notificaciones sin leer` : 'Notificaciones');
        if (conteoAnterior !== null && count > conteoAnterior && sonidoHabilitado) playTone();
        conteoAnterior = count;
        panelItems.replaceChildren();
        if (!inbox.items?.length) {
          const empty = document.createElement('div'); empty.className = 'session-notification-empty';
          empty.textContent = 'No tienes notificaciones nuevas.'; panelItems.appendChild(empty); return;
        }
        inbox.items.slice(0, 8).forEach(item => {
          const row = document.createElement('div'); row.className = `session-notification-item${item.leida ? '' : ' is-unread'}`;
          const content = document.createElement(item.url ? 'a' : 'div'); content.className = 'session-notification-content';
          if (item.url?.startsWith('/') && !item.url.startsWith('//')) content.href = item.url;
          const title = document.createElement('strong'); title.textContent = item.titulo || 'Notificación';
          const message = document.createElement('span'); message.textContent = item.mensaje || '';
          const time = document.createElement('small'); time.textContent = item.fechaCreacion ? new Date(item.fechaCreacion).toLocaleString('es-PE') : '';
          content.append(title, message, time); row.appendChild(content);
          if (!item.leida) {
            const read = document.createElement('button'); read.type = 'button'; read.className = 'session-read-one';
            read.setAttribute('aria-label', `Marcar como leída: ${item.titulo}`); read.innerHTML = '<i class="bi bi-check2"></i>';
            read.addEventListener('click', event => { event.stopPropagation(); markAsRead(item.idNotificacion); }); row.appendChild(read);
          }
          panelItems.appendChild(row);
        });
      } catch { /* las notificaciones no bloquean la navegación del resto del sistema */ }
    };

    fetch('/api/perfil').then(response => response.ok ? response.json() : null).then(data => {
      if (!data) return;
      const name = data.nombreCompleto || data.username || 'Mi perfil';
      identity.textContent = name;
      profile.setAttribute('aria-label', `Abrir el perfil de ${name}`);
      if (data.fotoPerfil) {
        try {
          const imageUrl = new URL(data.fotoPerfil, window.location.origin);
          if (imageUrl.origin === window.location.origin) {
            avatar.src = imageUrl.href;
            avatar.hidden = false;
            profileIcon.hidden = true;
          }
        } catch { ocultarAvatar(); }
      } else {
        ocultarAvatar();
      }
    }).catch(() => {});
    fetch('/api/perfil/preferencias').then(response => response.ok ? response.json() : null).then(data => {
      if (!data) return;
      sonidoHabilitado = data.sonidoNotificaciones === true;
      const preference = data.tema || localStorage.getItem('ventas.theme') || 'system';
      const theme = preference === 'system' ? (matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light') : preference;
      document.documentElement.dataset.bsTheme = theme;
    }).catch(() => {});

    bell.addEventListener('click', async () => {
      const opening = panel.hidden;
      panel.hidden = !opening;
      bell.setAttribute('aria-expanded', String(opening));
      if (opening) await refreshNotifications();
    });
    markAll.addEventListener('click', async () => {
      try { await fetch('/api/notificaciones/leidas', { method: 'PUT' }); await refreshNotifications(); }
      catch { /* se mantiene visible el estado que devuelve el servidor */ }
    });
    document.addEventListener('click', event => {
      if (!notifications.contains(event.target)) { panel.hidden = true; bell.setAttribute('aria-expanded', 'false'); }
    });
    refreshNotifications();
    window.setInterval(refreshNotifications, 45000);
  });
})();
