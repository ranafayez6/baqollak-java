(function () {
    const MAX = 280;

    function applyTheme() {
        let pref = 'auto';
        try { pref = localStorage.getItem('bk_theme') || 'auto'; } catch (e) { }
        const dark = pref === 'dark' || (pref === 'auto' && matchMedia('(prefers-color-scheme: dark)').matches);
        document.documentElement.dataset.theme = dark ? 'dark' : 'light';
        document.querySelectorAll('[data-theme-set]').forEach(b => b.classList.toggle('on', b.dataset.themeSet === pref));
    }

    function toast(message) {
        const root = document.getElementById('toast-root') || document.body;
        const t = document.createElement('div');
        t.className = 'toast';
        t.textContent = message;
        root.appendChild(t);
        hideLater(t);
    }

    function hideLater(el) {
        setTimeout(() => el.classList.add('out'), 2800);
        setTimeout(() => el.remove(), 3300);
    }

    function absolute(path) {
        return new URL(path, location.origin).href;
    }

    async function copy(text) {
        try {
            await navigator.clipboard.writeText(text);
            toast('Link copied 🔗');
        } catch (e) {
            prompt('Copy this link:', text);
        }
    }

    function setupComposer(form) {
        const text = form.querySelector('textarea');
        const left = form.querySelector('[data-left]');
        const submit = form.querySelector('[data-submit]');
        const fileInput = form.querySelector('[data-image]');
        const preview = form.querySelector('[data-preview]');
        const poll = form.querySelector('[data-poll]');
        const pollFlag = form.querySelector('[data-poll-flag]');
        const pollButton = form.querySelector('[data-toggle-poll]');
        const isQuote = !!form.querySelector('input[name=quoteOf]');

        function refresh() {
            const length = Array.from(text.value).length;
            const remaining = MAX - length;
            left.textContent = remaining <= 20 ? remaining : '';
            left.classList.toggle('over', remaining < 0);
            const pollOn = poll && !poll.hidden;
            const filled = pollOn ? Array.from(poll.querySelectorAll('input')).filter(i => i.value.trim()).length : 0;
            const hasContent = text.value.trim() || (fileInput && fileInput.files.length) || isQuote || pollOn;
            submit.disabled = !hasContent || remaining < 0 || (pollOn && filled < 2);
            text.style.height = 'auto';
            text.style.height = Math.min(text.scrollHeight, 320) + 'px';
        }

        text.addEventListener('input', refresh);
        if (poll) poll.addEventListener('input', refresh);

        if (fileInput) {
            fileInput.addEventListener('change', () => {
                const file = fileInput.files[0];
                if (!file) return;
                if (file.size > 5 * 1024 * 1024) {
                    toast('That image is too big (max 5 MB)');
                    fileInput.value = '';
                    return;
                }
                preview.querySelector('img').src = URL.createObjectURL(file);
                preview.hidden = false;
                if (poll) {
                    poll.hidden = true;
                    pollFlag.value = 'false';
                    pollButton && pollButton.classList.remove('on');
                }
                refresh();
            });
            preview.querySelector('[data-remove-image]').addEventListener('click', () => {
                fileInput.value = '';
                preview.hidden = true;
                refresh();
            });
        }

        if (pollButton) {
            pollButton.addEventListener('click', () => {
                poll.hidden = !poll.hidden;
                pollFlag.value = poll.hidden ? 'false' : 'true';
                pollButton.classList.toggle('on', !poll.hidden);
                if (!poll.hidden) {
                    fileInput.value = '';
                    preview.hidden = true;
                    poll.querySelector('input').focus();
                }
                refresh();
            });
        }

        text.addEventListener('keydown', e => {
            if ((e.ctrlKey || e.metaKey) && e.key === 'Enter' && !submit.disabled) form.requestSubmit();
        });
        form.addEventListener('submit', () => setTimeout(() => (submit.disabled = true), 0));
        refresh();
    }

    document.addEventListener('click', e => {
        const target = e.target;

        document.querySelectorAll('details.menu[open]').forEach(d => {
            if (!d.contains(target)) d.removeAttribute('open');
        });

        const share = target.closest('[data-share]');
        if (share) {
            const url = absolute(share.dataset.share);
            if (navigator.share) navigator.share({ title: 'بقولك ايه', url }).catch(() => { });
            else copy(url);
            return;
        }

        const copyBtn = target.closest('[data-copy]');
        if (copyBtn) {
            copy(absolute(copyBtn.dataset.copy));
            copyBtn.closest('details') && copyBtn.closest('details').removeAttribute('open');
            return;
        }

        const back = target.closest('[data-back]');
        if (back && history.length > 1 && document.referrer.startsWith(location.origin)) {
            e.preventDefault();
            history.back();
            return;
        }

        const themeBtn = target.closest('[data-theme-set]');
        if (themeBtn) {
            try { localStorage.setItem('bk_theme', themeBtn.dataset.themeSet); } catch (err) { }
            applyTheme();
            return;
        }

        const card = target.closest('[data-href]');
        if (card && !target.closest('a, button, input, textarea, select, label, form, details, summary')) {
            if (window.getSelection && String(window.getSelection())) return;
            location.href = card.dataset.href;
        }
    });

    document.addEventListener('submit', e => {
        const form = e.target;
        if (form.dataset.confirm && !confirm(form.dataset.confirm)) {
            e.preventDefault();
        }
    });

    document.addEventListener('change', e => {
        if (e.target.matches('[data-autosubmit]') && e.target.files.length) {
            e.target.form.submit();
        }
    });

    document.querySelectorAll('form[data-composer]').forEach(setupComposer);
    document.querySelectorAll('#toast-root .toast').forEach(hideLater);
    matchMedia('(prefers-color-scheme: dark)').addEventListener('change', applyTheme);
    applyTheme();
})();
