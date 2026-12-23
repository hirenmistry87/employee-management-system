(() => {
    const MAIN_SELECTOR = '#ajax-main';
    const SCRIPTS_SELECTOR = '#ajax-scripts';

    function getCsrfHeaders() {
        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;
        return (token && header) ? { [header]: token } : {};
    }

    function showToast(message, isError = false) {
        const container = document.getElementById('emsToastContainer');
        if (!container || !message) return;

        const toastEl = document.createElement('div');
        toastEl.className = `toast align-items-center border-0 shadow ${isError ? 'text-bg-danger' : 'text-bg-success'}`;
        toastEl.setAttribute('role', 'alert');
        toastEl.setAttribute('aria-live', 'assertive');
        toastEl.setAttribute('aria-atomic', 'true');

        const iconClass = isError ? 'bi-exclamation-triangle-fill' : 'bi-check-circle-fill';
        toastEl.innerHTML = `
            <div class="d-flex">
                <div class="toast-body d-flex align-items-center gap-2">
                    <i class="bi ${iconClass}"></i>
                    <span></span>
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        `;
        toastEl.querySelector('span').textContent = message;
        container.appendChild(toastEl);

        const toast = bootstrap.Toast.getOrCreateInstance(toastEl, { delay: 3500 });
        toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
        toast.show();
    }

    function extractAndShowFlashToasts(rootEl) {
        rootEl.querySelectorAll('.alert-success, .alert-danger').forEach(alertEl => {
            const text = alertEl.querySelector('span')?.textContent?.trim() || alertEl.textContent.trim();
            const isError = alertEl.classList.contains('alert-danger');
            if (text) {
                showToast(text, isError);
            }
            // Hide inline alert so message appears strictly as a toast
            alertEl.remove();
        });
    }

    function closeAllModals() {
        document.querySelectorAll('.modal.show').forEach(modalEl => {
            bootstrap.Modal.getInstance(modalEl)?.hide();
        });
        document.querySelectorAll('.modal-backdrop').forEach(el => el.remove());
        document.body.classList.remove('modal-open');
        document.body.style.removeProperty('overflow');
        document.body.style.removeProperty('padding-right');
    }

    function updateActiveSidebar(urlPath) {
        document.querySelectorAll('.sidebar-menu a.nav-link').forEach(link => {
            const href = new URL(link.href, window.location.origin).pathname;
            link.classList.toggle('active', href === urlPath);
        });
    }

    function swapContentFromHtml(html, targetUrl, pushState = true) {
        const doc = new DOMParser().parseFromString(html, 'text/html');
        const newMain = doc.querySelector(MAIN_SELECTOR);
        const currentMain = document.querySelector(MAIN_SELECTOR);

        if (!newMain || !currentMain) {
            window.location.href = targetUrl;
            return;
        }

        if (doc.title) document.title = doc.title;
        const newToken = doc.querySelector('meta[name="_csrf"]')?.content;
        if (newToken) document.querySelector('meta[name="_csrf"]')?.setAttribute('content', newToken);

        const newHeaderTitle = doc.querySelector('.app-header .navbar-text');
        const curHeaderTitle = document.querySelector('.app-header .navbar-text');
        if (newHeaderTitle && curHeaderTitle) curHeaderTitle.textContent = newHeaderTitle.textContent;

        currentMain.innerHTML = newMain.innerHTML;

        // Convert flash alerts from Employees, Departments, or Users into toasts
        extractAndShowFlashToasts(currentMain);

        // Re-run page-specific modal scripts
        const newScripts = doc.querySelector(SCRIPTS_SELECTOR);
        const curScripts = document.querySelector(SCRIPTS_SELECTOR);
        if (newScripts && curScripts) {
            curScripts.innerHTML = '';
            newScripts.querySelectorAll('script').forEach(oldScript => {
                const s = document.createElement('script');
                if (oldScript.src) s.src = oldScript.src;
                else s.textContent = oldScript.textContent;
                curScripts.appendChild(s);
            });
        }

        const parsedUrl = new URL(targetUrl, window.location.origin);
        updateActiveSidebar(parsedUrl.pathname);

        if (pushState) {
            window.history.pushState({ url: parsedUrl.href }, '', parsedUrl.href);
        }
    }

    async function ajaxNavigate(url, pushState = true) {
        try {
            const res = await fetch(url, {
                headers: { 'X-Requested-With': 'XMLHttpRequest' }
            });
            if (res.redirected && new URL(res.url).pathname === '/login') {
                window.location.href = res.url;
                return;
            }
            const html = await res.text();
            swapContentFromHtml(html, res.url || url, pushState);
        } catch (err) {
            console.error('AJAX navigation failed:', err);
            showToast('Network error. Please try again.', true);
        }
    }

    // Intercept sidebar & internal links
    document.addEventListener('click', e => {
        const link = e.target.closest('a[href]');
        if (!link) return;
        const href = link.getAttribute('href');
        if (!href || href.startsWith('#') || href.startsWith('javascript:')) return;
        if (link.hasAttribute('data-lte-toggle') || link.hasAttribute('data-bs-toggle')) return;
        if (link.target === '_blank' || link.hasAttribute('download')) return;

        const url = new URL(link.href, window.location.origin);
        if (url.origin !== window.location.origin) return;
        if (url.pathname.endsWith('/export') || url.pathname === '/login') return;

        e.preventDefault();
        ajaxNavigate(url.href, true);
    });

    // Intercept GET filter forms & POST Add/Edit/Delete forms
    document.addEventListener('submit', async e => {
        const form = e.target;
        if (!(form instanceof HTMLFormElement)) return;

        const actionUrl = new URL(form.action || window.location.href, window.location.origin);
        if (actionUrl.pathname === '/logout' || actionUrl.pathname === '/login') return;

        e.preventDefault();
        const method = (form.method || 'GET').toUpperCase();

        try {
            let res;
            if (method === 'GET') {
                const params = new URLSearchParams(new FormData(form));
                actionUrl.search = params.toString();
                res = await fetch(actionUrl.href, {
                    headers: { 'X-Requested-With': 'XMLHttpRequest' }
                });
            } else {
                const formData = new FormData(form);
                res = await fetch(actionUrl.href, {
                    method: 'POST',
                    headers: {
                        'X-Requested-With': 'XMLHttpRequest',
                        ...getCsrfHeaders()
                    },
                    body: formData
                });
            }

            if (res.redirected && new URL(res.url).pathname === '/login') {
                window.location.href = res.url;
                return;
            }

            closeAllModals();
            const html = await res.text();
            swapContentFromHtml(html, res.url || actionUrl.href, method === 'GET');
        } catch (err) {
            console.error('AJAX form submit failed:', err);
            showToast('Action failed. Please try again.', true);
        }
    });

    // Handle any flash messages present on initial page load
    document.addEventListener('DOMContentLoaded', () => {
        const currentMain = document.querySelector(MAIN_SELECTOR);
        if (currentMain) {
            extractAndShowFlashToasts(currentMain);
        }
    });

    // Support browser Back / Forward buttons
    window.addEventListener('popstate', e => {
        ajaxNavigate(e.state?.url || window.location.href, false);
    });
})();