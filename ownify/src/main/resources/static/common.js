/*
 * Ownify — shared behaviour for every page.
 * - keeps the "logged in" state in sync with the server session
 * - shows Log In / Sign Up or My Account / Log Out in the header
 * - makes the header search open the shop with the query
 */
(function () {
    'use strict';

    window.ownifyEscape = function (value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    };

    function go(url) { window.location.href = url; }

    function setHeaderButtons(loggedIn) {
        document.querySelectorAll('.login-btn').forEach(function (btn) {
            btn.removeAttribute('onclick');
            btn.textContent = loggedIn ? 'My Account' : 'Log In';
            btn.onclick = function (e) { e.preventDefault(); go(loggedIn ? '/dashboard' : 'signin.html'); };
        });
        document.querySelectorAll('.signup-btn').forEach(function (btn) {
            btn.removeAttribute('onclick');
            btn.textContent = loggedIn ? 'Log Out' : 'Sign Up';
            btn.onclick = function (e) { e.preventDefault(); loggedIn ? window.ownifyLogout() : go('signup.html'); };
        });
        document.querySelectorAll('.header-icons .fa-heart').forEach(function (icon) {
            if (!icon.closest('a')) {
                icon.removeAttribute('onclick');
                icon.onclick = function () { go('wishlist.html'); };
            }
        });
    }

    window.ownifyLogout = function () {
        localStorage.removeItem('isLoggedIn');
        go('/logout');
    };

    // The server session is the source of truth; localStorage is only a hint for older page scripts
    window.ownifyUser = fetch('/getUserInfo', { credentials: 'include', headers: { 'X-Requested-With': 'XMLHttpRequest' } })
        .then(function (r) { return r.ok ? r.json() : null; })
        .catch(function () { return null; })
        .then(function (user) {
            if (user) {
                localStorage.setItem('isLoggedIn', 'true');
            } else {
                localStorage.removeItem('isLoggedIn');
            }
            setHeaderButtons(!!user);
            document.dispatchEvent(new CustomEvent('ownify:user', { detail: user }));
            return user;
        });

    function runSearch(input) {
        var q = (input.value || '').trim();
        if (!q) { return; }
        if (/shopPage\.html$/.test(window.location.pathname) && typeof window.ownifyApplySearch === 'function') {
            window.ownifyApplySearch(q);
        } else {
            go('shopPage.html?search=' + encodeURIComponent(q));
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        setHeaderButtons(localStorage.getItem('isLoggedIn') === 'true');

        document.querySelectorAll('.search-input').forEach(function (input) {
            // capture phase so the old per-page "search" alerts never run
            input.addEventListener('keypress', function (e) {
                if (e.key === 'Enter') { e.preventDefault(); e.stopImmediatePropagation(); runSearch(input); }
            }, true);
            var btn = input.parentElement && input.parentElement.querySelector('.search-btn');
            if (btn) {
                btn.addEventListener('click', function (e) { e.preventDefault(); e.stopImmediatePropagation(); runSearch(input); }, true);
            }
        });
    });
})();
