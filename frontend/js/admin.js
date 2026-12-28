/* ==========================================================
   CyberGyan — Admin Panel Client Script (Vanilla JS)
   Manages Contacts and Events via server-managed HttpOnly
   session cookies + CSRF header. Never stores secrets locally.
   ========================================================== */

const API_ORIGIN = "http://127.0.0.1:8080";
const API_BASE_URL = `${API_ORIGIN}/api`;

const MAX_POSTER_BYTES = 5 * 1024 * 1024;

const ALLOWED_POSTER_TYPES = [
    "image/jpeg",
    "image/jpg",
    "image/pjpeg",
    "image/png",
    "image/x-png",
    "image/webp"
];

const ALLOWED_POSTER_EXTS = [
    ".jpg",
    ".jpeg",
    ".png",
    ".webp"
];
const state = {
    csrfToken: null,
    csrfHeaderName: "X-CSRF-TOKEN",
    currentView: "overview",
    adminUsername: "admin",
    contacts: [],
    events: [],
    eventFilter: "ALL",
    editingEventId: null,
    currentPosterPath: "",
    removePosterRequested: false,
    previewObjectUrl: null,
    eventFormSubmitting: false,
    pendingDeleteEventId: null,
    toastTimer: null
};

document.addEventListener("DOMContentLoaded", () => {
    const page = document.body.dataset.page;
    if (page === "login") {
        initLoginPage();
    } else if (page === "dashboard") {
        initDashboardPage();
    }
});

/* ==========================================================
   API & CSRF HELPERS
   ========================================================== */

async function fetchCsrfToken() {
    const res = await fetch(`${API_BASE_URL}/admin/csrf`, {
        method: "GET",
        credentials: "include"
    });
    if (!res.ok) {
        throw new Error("Unable to initialize CSRF protection.");
    }
    const data = await res.json();
    state.csrfToken = data.token;
    state.csrfHeaderName = data.headerName || "X-CSRF-TOKEN";
    return state.csrfToken;
}

async function apiRequest(path, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const isFormData = options.body instanceof FormData;
    const headers = new Headers(options.headers || {});
    headers.set("Accept", "application/json");

    if (options.body !== undefined && !isFormData && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    if (["POST", "PUT", "PATCH", "DELETE"].includes(method)) {
        if (!state.csrfToken) {
            await fetchCsrfToken();
        }
        headers.set(state.csrfHeaderName, state.csrfToken);
    }

    const requestBody = options.body === undefined
        ? undefined
        : isFormData
            ? options.body
            : JSON.stringify(options.body);

    return fetch(`${API_BASE_URL}${path}`, {
        method,
        headers,
        credentials: "include",
        body: requestBody
    });
}

async function apiMutateWithCsrfRetry(path, method, body) {
    let res = await apiRequest(path, { method, body });
    if (res.status === 403) {
        await fetchCsrfToken();
        res = await apiRequest(path, { method, body });
    }
    return res;
}

async function safeJson(res) {
    try {
        return await res.json();
    } catch {
        return null;
    }
}

/* ==========================================================
   LOGIN PAGE
   ========================================================== */

async function initLoginPage() {
    const form = document.getElementById("loginForm");
    const usernameInput = document.getElementById("username");
    const passwordInput = document.getElementById("password");
    const toggleBtn = document.getElementById("togglePasswordBtn");
    const submitBtn = document.getElementById("loginSubmitBtn");
    const alertBox = document.getElementById("loginAlert");

    const params = new URLSearchParams(window.location.search);
    if (params.get("loggedOut") === "1") {
        showAlert(alertBox, "success", "You have been logged out securely.");
    } else if (params.get("expired") === "1") {
        showAlert(alertBox, "info", "Your session expired. Please sign in again.");
    }

    try {
        const meRes = await apiRequest("/admin/me");
        if (meRes.ok) {
            window.location.replace("admin.html");
            return;
        }
    } catch {
        // Backend unreachable — surface error on submit.
    }

    if (toggleBtn && passwordInput) {
        toggleBtn.addEventListener("click", () => {
            const isPassword = passwordInput.type === "password";
            passwordInput.type = isPassword ? "text" : "password";
            toggleBtn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
            toggleBtn.setAttribute("aria-pressed", String(isPassword));
            toggleBtn.innerHTML = isPassword
                ? `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path><line x1="1" y1="1" x2="23" y2="23"></line></svg>`
                : `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path><circle cx="12" cy="12" r="3"></circle></svg>`;
        });
    }

    if (!form) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        clearAlert(alertBox);
        clearFieldErrors(form);

        const username = usernameInput.value.trim();
        const password = passwordInput.value;

        let valid = true;
        if (!username) {
            setFieldError("error-username", "Username is required.");
            valid = false;
        }
        if (!password) {
            setFieldError("error-password", "Password is required.");
            valid = false;
        }
        if (!valid) {
            showAlert(alertBox, "error", "Please enter both username and password.");
            return;
        }

        setLoading(submitBtn, true, "Signing In...");

        try {
            await fetchCsrfToken();

            const res = await apiRequest("/admin/login", {
                method: "POST",
                body: { username, password }
            });
            const data = await safeJson(res);

            if (!res.ok) {
                showAlert(alertBox, "error", (data && data.error) || "Invalid username or password.");
                passwordInput.value = "";
                passwordInput.focus();
                return;
            }

            state.csrfToken = null;
            window.location.replace("admin.html");
        } catch (err) {
            console.error("Login error:", err);
           showAlert(
    alertBox,
    "error",
    `Cannot reach the Spring Boot backend at ${API_ORIGIN}.`
);
        } finally {
            setLoading(submitBtn, false, "Sign In to Dashboard");
        }
    });
}

/* ==========================================================
   DASHBOARD PAGE
   ========================================================== */

async function initDashboardPage() {
    const authGate = document.getElementById("authGate");
    const shell = document.getElementById("dashboardShell");

    try {
        const meRes = await apiRequest("/admin/me");
        if (meRes.status === 401 || meRes.status === 403) {
            window.location.replace("login.html?expired=1");
            return;
        }
        if (!meRes.ok) {
            throw new Error("Unexpected auth check failure");
        }
        const meData = await safeJson(meRes);
        if (meData && meData.username) {
            state.adminUsername = meData.username;
        }
    } catch (err) {
        console.error("Auth check error:", err);
        window.location.replace("login.html");
        return;
    }

    try {
        await fetchCsrfToken();
    } catch (err) {
        console.error("CSRF initialization error:", err);
    }

    const nameLabel = document.getElementById("adminUsernameLabel");
    const avatar = document.getElementById("adminAvatar");
    if (nameLabel) nameLabel.textContent = state.adminUsername;
    if (avatar) avatar.textContent = state.adminUsername.charAt(0).toUpperCase();

    authGate.hidden = true;
    shell.hidden = false;

    bindNavigation();
    bindToolbarControls();
    bindModalControls();
    bindEventForm();
    bindDeleteModal();
    bindLogout();

    await loadAllData();
}

function bindNavigation() {
    const sidebar = document.getElementById("sidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    const menuBtn = document.getElementById("menuToggleBtn");
    const closeBtn = document.getElementById("sidebarCloseBtn");

    const closeSidebar = () => {
        sidebar.classList.remove("open");
        backdrop.classList.remove("open");
    };

    if (menuBtn) {
        menuBtn.addEventListener("click", () => {
            sidebar.classList.add("open");
            backdrop.classList.add("open");
        });
    }
    if (closeBtn) closeBtn.addEventListener("click", closeSidebar);
    if (backdrop) backdrop.addEventListener("click", closeSidebar);

    document.querySelectorAll("button[data-view]").forEach((btn) => {
        btn.addEventListener("click", () => {
            switchView(btn.dataset.view);
            closeSidebar();
        });
    });

    document.querySelectorAll("[data-goto]").forEach((btn) => {
        btn.addEventListener("click", () => switchView(btn.dataset.goto));
    });
}

function switchView(viewName) {
    state.currentView = viewName;

    const meta = {
        overview: { title: "Overview", subtitle: "Live submission and event metrics from MySQL" },
        contacts: { title: "Contacts", subtitle: "View and manage Contact form submissions" },
        events: { title: "Events", subtitle: "Create, edit, publish, and manage CyberGyan events" }
    };

    document.querySelectorAll(".nav-item[data-view]").forEach((el) => {
        el.classList.toggle("active", el.dataset.view === viewName);
    });

    document.querySelectorAll(".view-section").forEach((section) => {
        section.hidden = section.id !== `view-${viewName}`;
    });

    const info = meta[viewName] || meta.overview;
    document.getElementById("pageTitle").textContent = info.title;
    document.getElementById("pageSubtitle").textContent = info.subtitle;
}

function bindToolbarControls() {
    const globalRefreshBtn = document.getElementById("globalRefreshBtn");
    if (globalRefreshBtn) {
        globalRefreshBtn.addEventListener("click", async () => {
            setLoading(globalRefreshBtn, true, "Refreshing...");
            await loadAllData();
            setLoading(globalRefreshBtn, false, "Refresh");
            showToast("Records refreshed.");
        });
    }

    const refreshContactsBtn = document.getElementById("refreshContactsBtn");
    if (refreshContactsBtn) {
        refreshContactsBtn.addEventListener("click", async () => {
            await loadContacts();
            showToast("Contacts refreshed.");
        });
    }

    const refreshEventsBtn = document.getElementById("refreshEventsBtn");
    if (refreshEventsBtn) {
        refreshEventsBtn.addEventListener("click", async () => {
            await loadEvents();
            showToast("Events refreshed.");
        });
    }

    const addEventBtn = document.getElementById("addEventBtn");
    if (addEventBtn) {
        addEventBtn.addEventListener("click", () => openEventFormModal(null));
    }

    const contactSearch = document.getElementById("contactSearch");
    if (contactSearch) {
        contactSearch.addEventListener("input", () => renderContactsTable());
    }

    const eventSearch = document.getElementById("eventSearch");
    if (eventSearch) {
        eventSearch.addEventListener("input", () => renderEventsTable());
    }

    document.querySelectorAll("[data-event-filter]").forEach((btn) => {
        btn.addEventListener("click", () => {
            state.eventFilter = btn.dataset.eventFilter;
            document.querySelectorAll("[data-event-filter]").forEach((b) => {
                b.classList.toggle("active", b === btn);
            });
            renderEventsTable();
        });
    });
}

function bindLogout() {
    const logoutBtn = document.getElementById("logoutBtn");
    if (!logoutBtn) return;

    logoutBtn.addEventListener("click", async () => {
        logoutBtn.disabled = true;
        try {
            await apiMutateWithCsrfRetry("/admin/logout", "POST");
        } catch (err) {
            console.error("Logout error:", err);
        } finally {
            state.csrfToken = null;
            window.location.replace("login.html?loggedOut=1");
        }
    });
}

/* ==========================================================
   DATA FETCHING
   ========================================================== */

async function loadAllData() {
    clearAlert(document.getElementById("dashboardAlert"));
    await Promise.all([loadDashboard(), loadContacts(), loadEvents()]);
}

function handleUnauthorizedIfNeeded(res) {
    if (res.status === 401) {
        window.location.replace("login.html?expired=1");
        return true;
    }
    return false;
}

async function loadDashboard() {
    const container = document.getElementById("recentTableContainer");
    renderLoading(container, "Loading recent submissions...");

    try {
        const res = await apiRequest("/admin/dashboard");
        if (handleUnauthorizedIfNeeded(res)) return;

        const data = await safeJson(res);
        if (!res.ok || !data) {
            renderError(container, "Could not load dashboard metrics.");
            return;
        }

        document.getElementById("statTotalContacts").textContent = String(data.totalContacts ?? 0);
        document.getElementById("statContactsToday").textContent = String(data.contactsToday ?? 0);
        document.getElementById("statContactsWeek").textContent = String(data.contactsLast7Days ?? 0);
        document.getElementById("statLatestHint").textContent = data.latestSubmissionAt
            ? `Latest: ${formatDateTime(data.latestSubmissionAt)}`
            : "Latest: None yet";

        const totalEvents = data.totalEvents ?? 0;
        const publishedEvents = data.publishedEvents ?? 0;
        const draftEvents = data.draftEvents ?? 0;
        const archivedEvents = data.archivedEvents ?? 0;
        document.getElementById("statTotalEvents").textContent = String(totalEvents);
        document.getElementById("statEventsBreakdown").textContent =
            `Published: ${publishedEvents} • Draft: ${draftEvents} • Archived: ${archivedEvents}`
            + (data.featuredEventTitle ? ` • Featured: ${data.featuredEventTitle}` : "");

        document.getElementById("navContactsBadge").textContent = String(data.totalContacts ?? 0);
        document.getElementById("navEventsBadge").textContent = String(totalEvents);
        renderRecentTable(data.recentSubmissions || []);
    } catch (err) {
        console.error("Dashboard load error:", err);
        renderError(container, "Cannot reach the Spring Boot backend.");
        showAlert(document.getElementById("dashboardAlert"), "error", `Cannot reach backend at http://${API_HOST}:8080.`);
    }
}

async function loadContacts() {
    const container = document.getElementById("contactsTableContainer");
    const countLabel = document.getElementById("contactsCountLabel");
    renderLoading(container, "Loading contact submissions...");

    try {
        const res = await apiRequest("/admin/contacts");
        if (handleUnauthorizedIfNeeded(res)) return;

        const data = await safeJson(res);
        if (!res.ok || !Array.isArray(data)) {
            renderError(container, "Could not load contact submissions.");
            if (countLabel) countLabel.textContent = "Error loading records";
            return;
        }

        state.contacts = data;
        document.getElementById("navContactsBadge").textContent = String(data.length);
        renderContactsTable();
    } catch (err) {
        console.error("Contacts load error:", err);
        renderError(container, "Cannot reach the Spring Boot backend.");
        if (countLabel) countLabel.textContent = "Backend unreachable";
    }
}

async function loadEvents() {
    const container = document.getElementById("eventsTableContainer");
    const countLabel = document.getElementById("eventsCountLabel");
    renderLoading(container, "Loading events...");

    try {
        const res = await apiRequest("/admin/events");
        if (handleUnauthorizedIfNeeded(res)) return;

        const data = await safeJson(res);
        if (!res.ok || !Array.isArray(data)) {
            renderError(container, "Could not load events.");
            if (countLabel) countLabel.textContent = "Error loading events";
            return;
        }

        state.events = data;
        document.getElementById("navEventsBadge").textContent = String(data.length);
        renderEventsTable();
    } catch (err) {
        console.error("Events load error:", err);
        renderError(container, "Cannot reach the Spring Boot backend.");
        if (countLabel) countLabel.textContent = "Backend unreachable";
    }
}

/* ==========================================================
   TABLE RENDERING
   ========================================================== */

function renderRecentTable(items) {
    const container = document.getElementById("recentTableContainer");
    if (!items.length) {
        container.innerHTML = `
            <div class="table-state">
                <strong>No contact submissions yet</strong>
                Messages submitted through the public Contact form will appear here.
            </div>`;
        return;
    }

    const rows = items.map((c) => {
        const submitted = c.createdAt || c.createdAT;
        return `
            <tr>
                <td class="cell-id">#${Number(c.id)}</td>
                <td>
                    <span class="cell-primary">${escapeHtml(c.name || "")}</span>
                    <span class="cell-sub">${escapeHtml(c.email || "")}</span>
                </td>
                <td class="cell-truncate" title="${escapeHtml(c.subject || "")}">${escapeHtml(c.subject || "")}</td>
                <td class="cell-date">${formatDateTime(submitted)}</td>
                <td>
                    <button type="button" class="btn btn-secondary btn-sm" data-view-contact="${Number(c.id)}">
                        View
                    </button>
                </td>
            </tr>`;
    }).join("");

    container.innerHTML = `
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Sender</th>
                        <th>Subject</th>
                        <th>Submitted</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;

    container.querySelectorAll("[data-view-contact]").forEach((btn) => {
        btn.addEventListener("click", () => openContactModal(Number(btn.dataset.viewContact)));
    });
}

function renderContactsTable() {
    const container = document.getElementById("contactsTableContainer");
    const countLabel = document.getElementById("contactsCountLabel");
    const query = (document.getElementById("contactSearch")?.value || "").trim().toLowerCase();

    const filtered = state.contacts.filter((c) => {
        if (!query) return true;
        return [c.name, c.email, c.subject, c.message]
            .some((val) => String(val || "").toLowerCase().includes(query));
    });

    if (countLabel) {
        countLabel.textContent = `${filtered.length} of ${state.contacts.length} contact submissions`;
    }

    if (!filtered.length) {
        container.innerHTML = `
            <div class="table-state">
                <strong>${state.contacts.length ? "No matching contacts" : "No contact submissions yet"}</strong>
                ${state.contacts.length ? "Try clearing or changing your search query." : "Messages submitted from the public Contact form will appear here."}
            </div>`;
        return;
    }

    const rows = filtered.map((c) => {
        const submitted = c.createdAt || c.createdAT;
        return `
            <tr>
                <td class="cell-id">#${Number(c.id)}</td>
                <td><span class="cell-primary">${escapeHtml(c.name || "")}</span></td>
                <td>${escapeHtml(c.email || "")}</td>
                <td class="cell-truncate" title="${escapeHtml(c.subject || "")}">${escapeHtml(c.subject || "")}</td>
                <td class="cell-truncate" title="${escapeHtml(c.message || "")}">${escapeHtml(c.message || "")}</td>
                <td class="cell-date">${formatDateTime(submitted)}</td>
                <td>
                    <button type="button" class="btn btn-secondary btn-sm" data-view-contact="${Number(c.id)}">
                        View
                    </button>
                </td>
            </tr>`;
    }).join("");

    container.innerHTML = `
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Subject</th>
                        <th>Message</th>
                        <th>Submitted</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;

    container.querySelectorAll("[data-view-contact]").forEach((btn) => {
        btn.addEventListener("click", () => openContactModal(Number(btn.dataset.viewContact)));
    });
}

function renderEventsTable() {
    const container = document.getElementById("eventsTableContainer");
    const countLabel = document.getElementById("eventsCountLabel");
    const query = (document.getElementById("eventSearch")?.value || "").trim().toLowerCase();

    const filtered = state.events.filter((ev) => {
        if (state.eventFilter === "PUBLISHED" && (!ev.published || ev.archived)) return false;
        if (state.eventFilter === "DRAFT" && (ev.published || ev.archived)) return false;
        if (state.eventFilter === "ARCHIVED" && !ev.archived) return false;
        if (!query) return true;
        return [ev.title, ev.location, ev.description, ev.eventTime]
            .some((val) => String(val || "").toLowerCase().includes(query));
    });

    if (countLabel) {
        countLabel.textContent = `${filtered.length} of ${state.events.length} events`;
    }

    if (!filtered.length) {
        container.innerHTML = `
            <div class="table-state">
                <strong>${state.events.length ? "No matching events" : "No events created yet"}</strong>
                ${state.events.length ? "Adjust your status filter or search query." : "Click \"+ Add Event\" to create your first CyberGyan event."}
            </div>`;
        return;
    }

    const rows = filtered.map((ev) => {
        const statusBadge = ev.archived
            ? `<span class="status-badge status-archived">ARCHIVED</span>`
            : ev.published
                ? `<span class="status-badge status-approved">PUBLISHED</span>`
                : `<span class="status-badge status-pending">DRAFT</span>`;
        const featuredChip = ev.featured
            ? `<span class="featured-chip">FEATURED</span>`
            : "";
        const regStatus = String(ev.registrationStatus || "HIDDEN").toUpperCase();
        const regBadge = regStatus === "OPEN"
            ? `<span class="status-badge status-approved">OPEN</span>`
            : regStatus === "CLOSED"
                ? `<span class="status-badge status-pending">CLOSED</span>`
                : `<span class="cell-sub">Hidden</span>`;

        const featureBtn = !ev.archived && ev.published
            ? `<button type="button" class="btn btn-secondary btn-sm" data-feature-event="${Number(ev.id)}" data-next-feat="${!ev.featured}">${ev.featured ? "Unfeature" : "Set Featured"}</button>`
            : "";
        const publishBtn = !ev.archived
            ? `<button type="button" class="btn btn-secondary btn-sm" data-toggle-event="${Number(ev.id)}" data-next-pub="${!ev.published}">${ev.published ? "Unpublish" : "Publish"}</button>`
            : "";
        const archiveBtn = `<button type="button" class="btn btn-secondary btn-sm" data-archive-event="${Number(ev.id)}" data-next-arch="${!ev.archived}">${ev.archived ? "Restore" : "Archive"}</button>`;

        return `
            <tr>
                <td>
                    <span class="cell-primary">${escapeHtml(ev.title || "")}${featuredChip}</span>
                    <span class="cell-sub">${isPastDate(ev.eventDate) ? "Completed" : "Upcoming"} &bull; #${Number(ev.id)}</span>
                </td>
                <td class="cell-date">
                    ${formatDateOnly(ev.eventDate)}
                    ${ev.eventTime ? `<span class="cell-sub">${escapeHtml(ev.eventTime)}</span>` : ""}
                </td>
                <td>${escapeHtml(ev.location || "—")}</td>
                <td>${statusBadge}</td>
                <td>${regBadge}</td>
                <td>
                    <div class="action-group">
                        <button type="button" class="btn btn-secondary btn-sm" data-view-event="${Number(ev.id)}">View</button>
                        <button type="button" class="btn btn-secondary btn-sm" data-edit-event="${Number(ev.id)}">Edit</button>
                        ${featureBtn}
                        ${publishBtn}
                        ${archiveBtn}
                        <button type="button" class="btn btn-danger-ghost btn-sm" data-delete-event="${Number(ev.id)}" data-delete-title="${escapeHtml(ev.title || "")}">Delete</button>
                    </div>
                </td>
            </tr>`;
    }).join("");

    container.innerHTML = `
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Event Title</th>
                        <th>Date / Time</th>
                        <th>Venue</th>
                        <th>Status</th>
                        <th>Reg.</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;

    container.querySelectorAll("[data-view-event]").forEach((btn) => {
        btn.addEventListener("click", () => openEventViewModal(Number(btn.dataset.viewEvent)));
    });
    container.querySelectorAll("[data-edit-event]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const ev = state.events.find((e) => Number(e.id) === Number(btn.dataset.editEvent));
            if (ev) openEventFormModal(ev);
        });
    });
    container.querySelectorAll("[data-feature-event]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            await toggleEventFeatured(Number(btn.dataset.featureEvent), btn.dataset.nextFeat === "true", btn);
        });
    });
    container.querySelectorAll("[data-toggle-event]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            await toggleEventPublish(Number(btn.dataset.toggleEvent), btn.dataset.nextPub === "true", btn);
        });
    });
    container.querySelectorAll("[data-archive-event]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            await toggleEventArchived(Number(btn.dataset.archiveEvent), btn.dataset.nextArch === "true", btn);
        });
    });
    container.querySelectorAll("[data-delete-event]").forEach((btn) => {
        btn.addEventListener("click", () => {
            openDeleteModal(Number(btn.dataset.deleteEvent), btn.dataset.deleteTitle || "this event");
        });
    });
}

/* ==========================================================
   MODALS: CONTACT DETAIL & EVENT VIEW
   ========================================================== */

function bindModalControls() {
    const backdrop = document.getElementById("detailModal");
    const closeBtn = document.getElementById("modalCloseBtn");
    const dismissBtn = document.getElementById("modalDismissBtn");

    const closeModal = () => { backdrop.hidden = true; };
    closeBtn.addEventListener("click", closeModal);
    dismissBtn.addEventListener("click", closeModal);
    backdrop.addEventListener("click", (e) => {
        if (e.target === backdrop) closeModal();
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") {
            backdrop.hidden = true;
            document.getElementById("eventFormModal").hidden = true;
            document.getElementById("confirmDeleteModal").hidden = true;
        }
    });
}

async function openContactModal(id) {
    const modal = document.getElementById("detailModal");
    const tag = document.getElementById("modalTag");
    const title = document.getElementById("modalTitle");
    const body = document.getElementById("modalBody");

    tag.textContent = `CONTACT #${id}`;
    title.textContent = "Contact Submission";
    body.innerHTML = `<div class="table-state"><div class="inline-spinner"></div>Loading details...</div>`;
    modal.hidden = false;

    try {
        const res = await apiRequest(`/admin/contacts/${id}`);
        if (handleUnauthorizedIfNeeded(res)) return;

        const c = await safeJson(res);
        if (!res.ok || !c) {
            body.innerHTML = `<div class="alert alert-error">${escapeHtml((c && c.error) || "Could not load contact details.")}</div>`;
            return;
        }

        const submitted = c.createdAt || c.createdAT;
        body.innerHTML = `
            <div class="detail-grid">
                <div class="detail-item">
                    <span class="detail-label">Name</span>
                    <span class="detail-value">${escapeHtml(c.name || "")}</span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Email</span>
                    <span class="detail-value"><a href="mailto:${escapeHtml(c.email || "")}">${escapeHtml(c.email || "")}</a></span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Submission ID</span>
                    <span class="detail-value cell-id">#${Number(c.id)}</span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Submitted At</span>
                    <span class="detail-value">${formatDateTime(submitted)}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Subject</span>
                    <span class="detail-value">${escapeHtml(c.subject || "")}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Full Message</span>
                    <div class="detail-message">${escapeHtml(c.message || "")}</div>
                </div>
            </div>`;
    } catch {
        body.innerHTML = `<div class="alert alert-error">Cannot reach the Spring Boot backend.</div>`;
    }
}

async function openEventViewModal(id) {
    const modal = document.getElementById("detailModal");
    const tag = document.getElementById("modalTag");
    const title = document.getElementById("modalTitle");
    const body = document.getElementById("modalBody");

    tag.textContent = `EVENT #${id}`;
    title.textContent = "Event Details";
    body.innerHTML = `<div class="table-state"><div class="inline-spinner"></div>Loading event...</div>`;
    modal.hidden = false;

    try {
        const res = await apiRequest(`/admin/events/${id}`);
        if (handleUnauthorizedIfNeeded(res)) return;

        const ev = await safeJson(res);
        if (!res.ok || !ev) {
            body.innerHTML = `<div class="alert alert-error">${escapeHtml((ev && ev.error) || "Could not load event details.")}</div>`;
            return;
        }

        const safePoster = resolvePosterDisplayUrl(ev.posterUrl);
        const safeReg = isSafeHttpUrl(ev.registrationUrl) ? ev.registrationUrl : "";
        const safeAgenda = isSafeLinkUrl(ev.agendaUrl) ? ev.agendaUrl : "";
        const safeBrochure = isSafeLinkUrl(ev.brochureUrl) ? ev.brochureUrl : "";
        const posterHtml = safePoster
            ? `<img src="${escapeHtml(safePoster)}" alt="${escapeHtml(ev.title || "")}" class="modal-poster-preview">`
            : "";
        const statusBadge = ev.archived
            ? `<span class="status-badge status-archived">ARCHIVED</span>`
            : ev.published
                ? `<span class="status-badge status-approved">PUBLISHED</span>`
                : `<span class="status-badge status-pending">DRAFT</span>`;
        const featuredChip = ev.featured ? ` <span class="featured-chip">FEATURED</span>` : "";
        const regHtml = safeReg
            ? `<a href="${escapeHtml(safeReg)}" target="_blank" rel="noopener noreferrer">${escapeHtml(safeReg)}</a>`
            : "None";
        const agendaHtml = safeAgenda
            ? `<a href="${escapeHtml(safeAgenda)}" target="_blank" rel="noopener noreferrer">${escapeHtml(safeAgenda)}</a>`
            : "None";
        const brochureHtml = safeBrochure
            ? `<a href="${escapeHtml(safeBrochure)}" target="_blank" rel="noopener noreferrer">${escapeHtml(safeBrochure)}</a>`
            : "None";

        body.innerHTML = `
            ${posterHtml}
            <div class="detail-grid">
                <div class="detail-item full">
                    <span class="detail-label">Event Title</span>
                    <span class="detail-value"><strong>${escapeHtml(ev.title || "")}</strong>${featuredChip}</span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Date &amp; Time</span>
                    <span class="detail-value">${formatDateOnly(ev.eventDate)}${ev.eventTime ? ` &bull; ${escapeHtml(ev.eventTime)}` : ""} (${isPastDate(ev.eventDate) ? "Completed" : "Upcoming"})</span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Status / Registration</span>
                    <span class="detail-value">${statusBadge} &bull; ${escapeHtml(ev.registrationStatus || "HIDDEN")}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Venue / Location</span>
                    <span class="detail-value">${escapeHtml(ev.location || "Not specified")}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Agenda Link</span>
                    <span class="detail-value">${agendaHtml}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Brochure Link</span>
                    <span class="detail-value">${brochureHtml}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Registration Link</span>
                    <span class="detail-value">${regHtml}</span>
                </div>
                <div class="detail-item full">
                    <span class="detail-label">Description</span>
                    <div class="detail-message">${escapeHtml(ev.description || "")}</div>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Created At</span>
                    <span class="detail-value">${formatDateTime(ev.createdAt)}</span>
                </div>
                <div class="detail-item">
                    <span class="detail-label">Last Updated</span>
                    <span class="detail-value">${formatDateTime(ev.updatedAt)}</span>
                </div>
            </div>`;
    } catch {
        body.innerHTML = `<div class="alert alert-error">Cannot reach the Spring Boot backend.</div>`;
    }
}

/* ==========================================================
   EVENT CREATE / EDIT / PUBLISH / DELETE
   ========================================================== */

function bindEventForm() {
    const modal = document.getElementById("eventFormModal");
    const form = document.getElementById("eventForm");
    const closeBtn = document.getElementById("eventFormCloseBtn");
    const cancelBtn = document.getElementById("eventFormCancelBtn");
    const submitBtn = document.getElementById("eventFormSubmitBtn");
    const alertBox = document.getElementById("eventFormAlert");
    const fileInput = document.getElementById("eventPosterFile");
    const clearBtn = document.getElementById("posterClearBtn");

    const closeModal = () => {
        revokePreviewObjectUrl();
        modal.hidden = true;
    };

    closeBtn.addEventListener("click", closeModal);
    cancelBtn.addEventListener("click", closeModal);
    modal.addEventListener("click", (e) => {
        if (e.target === modal) closeModal();
    });

    fileInput.addEventListener("change", () => {
        setFieldError("error-event-poster", "");
        fileInput.closest(".form-group")?.classList.remove("has-error");

        const file = fileInput.files && fileInput.files[0];
        if (!file) {
            restoreExistingOrEmptyPreview();
            return;
        }

        const fileErr = validatePosterFile(file);
        if (fileErr) {
            fileInput.value = "";
            setFieldError("error-event-poster", fileErr);
            restoreExistingOrEmptyPreview();
            return;
        }

        state.removePosterRequested = false;
        revokePreviewObjectUrl();
        state.previewObjectUrl = URL.createObjectURL(file);
        showPosterPreview(state.previewObjectUrl, `New file: ${file.name} (${formatFileSize(file.size)})`, "Clear");
    });

    clearBtn.addEventListener("click", () => {
        const hasNewFile = fileInput.files && fileInput.files.length > 0;
        if (hasNewFile) {
            // Undo selected replacement file first and show existing poster again if one exists.
            fileInput.value = "";
            revokePreviewObjectUrl();
            setFieldError("error-event-poster", "");
            restoreExistingOrEmptyPreview();
        } else if (state.currentPosterPath) {
            // Mark the existing poster for removal on save.
            state.removePosterRequested = true;
            hidePosterPreview("Current poster will be removed when you save.");
        }
    });

    const publishedSelect = document.getElementById("eventStatus");
    const featuredCheckbox = document.getElementById("eventFeatured");
    const syncFeaturedCheckbox = () => {
        const canFeature = publishedSelect.value === "true";
        featuredCheckbox.disabled = !canFeature;
        if (!canFeature) featuredCheckbox.checked = false;
    };
    publishedSelect.addEventListener("change", syncFeaturedCheckbox);

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        if (state.eventFormSubmitting) return;

        clearAlert(alertBox);
        clearFieldErrors(form);

        const title = form.title.value.trim();
        const description = form.description.value.trim();
        const eventDate = form.eventDate.value.trim();
        const eventTime = form.eventTime.value.trim();
        const location = form.location.value.trim();
        const agendaUrl = form.agendaUrl.value.trim();
        const brochureUrl = form.brochureUrl.value.trim();
        const registrationUrl = form.registrationUrl.value.trim();
        const registrationStatus = form.registrationStatus.value;
        const published = form.published.value === "true";
        const featured = published && form.featured.checked;
        const file = fileInput.files && fileInput.files[0] ? fileInput.files[0] : null;

        const errors = validateEventPayload({ title, description, eventDate, registrationUrl, agendaUrl, brochureUrl });
        if (file) {
            const fileErr = validatePosterFile(file);
            if (fileErr) errors.poster = fileErr;
        }

        if (Object.keys(errors).length > 0) {
            Object.entries(errors).forEach(([field, msg]) => setFieldError(`error-event-${field}`, msg));
            showAlert(alertBox, "error", "Please fix the highlighted fields before saving.");
            return;
        }

        const formData = new FormData();
        formData.append("title", title);
        formData.append("description", description);
        formData.append("eventDate", eventDate);
        formData.append("eventTime", eventTime);
        formData.append("location", location);
        formData.append("agendaUrl", agendaUrl);
        formData.append("brochureUrl", brochureUrl);
        formData.append("registrationUrl", registrationUrl);
        formData.append("registrationStatus", registrationStatus);
        formData.append("published", String(published));
        formData.append("featured", String(featured));
        formData.append("removePoster", String(state.removePosterRequested));
        if (file) {
            formData.append("poster", file);
        }

        const isEdit = state.editingEventId !== null;
        const path = isEdit ? `/admin/events/${state.editingEventId}` : "/admin/events";
        const method = isEdit ? "PUT" : "POST";

        state.eventFormSubmitting = true;
        setLoading(submitBtn, true, isEdit ? "Uploading & Updating..." : "Uploading & Saving...");
        try {
            const res = await apiMutateWithCsrfRetry(path, method, formData);
            if (handleUnauthorizedIfNeeded(res)) return;

            const result = await safeJson(res);
            if (!res.ok) {
                if (result && result.details) {
                    Object.entries(result.details).forEach(([field, msg]) => setFieldError(`error-event-${field}`, msg));
                }
                const backendMsg = (result && (result.error || result.message))
                    || `Could not save the event (HTTP ${res.status}).`;
                showAlert(alertBox, "error", backendMsg);
                return;
            }

            closeModal();
            showToast((result && result.message) || (isEdit ? "Event updated." : "Event created."));
            await Promise.all([loadDashboard(), loadEvents()]);
        } catch {
            showAlert(alertBox, "error", "Cannot reach the Spring Boot backend.");
        } finally {
            state.eventFormSubmitting = false;
            setLoading(submitBtn, false, isEdit ? "Update Event" : "Save Event");
        }
    });
}

function openEventFormModal(ev) {
    const modal = document.getElementById("eventFormModal");
    const form = document.getElementById("eventForm");
    const tag = document.getElementById("eventFormTag");
    const title = document.getElementById("eventFormTitle");
    const submitLabel = document.querySelector("#eventFormSubmitBtn .btn-label");
    const alertBox = document.getElementById("eventFormAlert");
    const fileInput = document.getElementById("eventPosterFile");

    clearAlert(alertBox);
    clearFieldErrors(form);
    revokePreviewObjectUrl();
    fileInput.value = "";
    state.removePosterRequested = false;

    if (ev) {
        state.editingEventId = Number(ev.id);
        state.currentPosterPath = ev.posterUrl || "";
        tag.textContent = `EDIT EVENT #${ev.id}`;
        title.textContent = "Edit Event";
        submitLabel.textContent = "Update Event";
        form.title.value = ev.title || "";
        form.description.value = ev.description || "";
        form.eventDate.value = ev.eventDate || "";
        form.eventTime.value = ev.eventTime || "";
        form.location.value = ev.location || "";
        form.agendaUrl.value = ev.agendaUrl || "";
        form.brochureUrl.value = ev.brochureUrl || "";
        form.registrationUrl.value = ev.registrationUrl || "";
        form.registrationStatus.value = ev.registrationStatus || "HIDDEN";
        form.published.value = ev.published ? "true" : "false";
        form.featured.checked = Boolean(ev.featured && ev.published && !ev.archived);
        form.featured.disabled = !(ev.published && !ev.archived);
        restoreExistingOrEmptyPreview();
    } else {
        state.editingEventId = null;
        state.currentPosterPath = "";
        tag.textContent = "NEW EVENT";
        title.textContent = "Create Event";
        submitLabel.textContent = "Save Event";
        form.reset();
        form.published.value = "false";
        form.registrationStatus.value = "HIDDEN";
        form.featured.checked = false;
        form.featured.disabled = true;
        hidePosterPreview("No poster selected. Leave blank to display the fallback CyberGyan image on the website.");
    }

    modal.hidden = false;
    form.title.focus();
}

function restoreExistingOrEmptyPreview() {
    if (state.currentPosterPath && !state.removePosterRequested) {
        const displayUrl = resolvePosterDisplayUrl(state.currentPosterPath);
        if (displayUrl) {
            showPosterPreview(displayUrl, "Current poster (select a new file to replace)", "Remove");
            return;
        }
    }
    hidePosterPreview("No poster selected. Leave blank to display the fallback CyberGyan image on the website.");
}

function showPosterPreview(src, labelText, clearText) {
    const box = document.getElementById("posterPreviewBox");
    const img = document.getElementById("posterPreviewImg");
    const label = document.getElementById("posterPreviewLabel");
    const clearBtn = document.getElementById("posterClearBtn");
    const helper = document.getElementById("posterHelperText");

    img.src = src;
    label.textContent = labelText;
    clearBtn.textContent = clearText;
    box.hidden = false;
    helper.textContent = "Accepted formats: JPG, PNG, WebP (up to 5 MB).";
}

function hidePosterPreview(helperText) {
    const box = document.getElementById("posterPreviewBox");
    const img = document.getElementById("posterPreviewImg");
    const helper = document.getElementById("posterHelperText");
    img.removeAttribute("src");
    box.hidden = true;
    helper.textContent = helperText;
}

function revokePreviewObjectUrl() {
    if (state.previewObjectUrl) {
        URL.revokeObjectURL(state.previewObjectUrl);
        state.previewObjectUrl = null;
    }
}

function validatePosterFile(file) {
    const normalizedType = String(file.type || "").trim().toLowerCase();
    const lowerName = String(file.name || "").trim().toLowerCase();
    const hasAllowedExt = ALLOWED_POSTER_EXTS.some((ext) => lowerName.endsWith(ext));
    const hasAllowedMime = normalizedType !== "" && ALLOWED_POSTER_TYPES.includes(normalizedType);

    // Accept valid MIME aliases (image/jpg, image/pjpeg, image/x-png) or known image extensions
    // when the browser reports an empty MIME type; the backend always verifies actual magic bytes.
    if (!hasAllowedMime && !(normalizedType === "" && hasAllowedExt) && !hasAllowedExt) {
        return "Only JPG, JPEG, PNG, and WebP images are allowed.";
    }
    if (file.size === 0) {
        return "Selected image file is empty.";
    }
    if (file.size > MAX_POSTER_BYTES) {
        return "Poster image must not exceed 5 MB.";
    }
    return null;
}

function validateEventPayload(p) {
    const errors = {};
    if (!p.title || p.title.length < 3) errors.title = "Title must be at least 3 characters.";
    if (!p.description || p.description.length < 10) errors.description = "Description must be at least 10 characters.";
    if (!p.eventDate) errors.eventDate = "Event date is required.";
    if (p.registrationUrl && !isSafeHttpUrl(p.registrationUrl)) {
        errors.registrationUrl = "Registration URL must start with http:// or https://.";
    }
    if (p.agendaUrl && !isSafeLinkUrl(p.agendaUrl)) {
        errors.agendaUrl = "Agenda link must start with http://, https://, or images/.";
    }
    if (p.brochureUrl && !isSafeLinkUrl(p.brochureUrl)) {
        errors.brochureUrl = "Brochure link must start with http://, https://, or images/.";
    }
    return errors;
}

async function toggleEventFeatured(id, featured, btn) {
    btn.disabled = true;
    try {
        const res = await apiMutateWithCsrfRetry(`/admin/events/${id}/featured`, "PATCH", { featured });
        if (handleUnauthorizedIfNeeded(res)) return;

        const result = await safeJson(res);
        if (!res.ok) {
            showToast((result && result.error) || "Could not update featured status.", true);
            return;
        }

        showToast(featured ? "Set as featured conference." : "Removed from featured conference.");
        await Promise.all([loadDashboard(), loadEvents()]);
    } catch {
        showToast("Cannot reach the Spring Boot backend.", true);
    } finally {
        btn.disabled = false;
    }
}

async function toggleEventArchived(id, archived, btn) {
    btn.disabled = true;
    try {
        const res = await apiMutateWithCsrfRetry(`/admin/events/${id}/archive`, "PATCH", { archived });
        if (handleUnauthorizedIfNeeded(res)) return;

        const result = await safeJson(res);
        if (!res.ok) {
            showToast((result && result.error) || "Could not update archive status.", true);
            return;
        }

        showToast(archived ? "Event archived." : "Event restored as draft.");
        await Promise.all([loadDashboard(), loadEvents()]);
    } catch {
        showToast("Cannot reach the Spring Boot backend.", true);
    } finally {
        btn.disabled = false;
    }
}

async function toggleEventPublish(id, published, btn) {
    btn.disabled = true;
    try {
        const res = await apiMutateWithCsrfRetry(`/admin/events/${id}/publish`, "PATCH", { published });
        if (handleUnauthorizedIfNeeded(res)) return;

        const result = await safeJson(res);
        if (!res.ok) {
            showToast((result && result.error) || "Could not update publication status.", true);
            return;
        }

        showToast(published ? "Event published." : "Event moved to draft.");
        await Promise.all([loadDashboard(), loadEvents()]);
    } catch {
        showToast("Cannot reach the Spring Boot backend.", true);
    } finally {
        btn.disabled = false;
    }
}

function bindDeleteModal() {
    const modal = document.getElementById("confirmDeleteModal");
    const closeBtn = document.getElementById("deleteCloseBtn");
    const cancelBtn = document.getElementById("deleteCancelBtn");
    const confirmBtn = document.getElementById("deleteConfirmBtn");

    const closeModal = () => {
        modal.hidden = true;
        state.pendingDeleteEventId = null;
    };

    closeBtn.addEventListener("click", closeModal);
    cancelBtn.addEventListener("click", closeModal);
    modal.addEventListener("click", (e) => {
        if (e.target === modal) closeModal();
    });

    confirmBtn.addEventListener("click", async () => {
        const id = state.pendingDeleteEventId;
        if (!id) return;

        setLoading(confirmBtn, true, "Deleting...");
        try {
            const res = await apiMutateWithCsrfRetry(`/admin/events/${id}`, "DELETE");
            if (handleUnauthorizedIfNeeded(res)) return;

            const result = await safeJson(res);
            if (!res.ok) {
                showToast((result && result.error) || "Could not delete event.", true);
                return;
            }

            closeModal();
            showToast("Event deleted.");
            await Promise.all([loadDashboard(), loadEvents()]);
        } catch {
            showToast("Cannot reach the Spring Boot backend.", true);
        } finally {
            setLoading(confirmBtn, false, "Delete Event");
        }
    });
}

function openDeleteModal(id, title) {
    state.pendingDeleteEventId = id;
    document.getElementById("deleteModalMessage").textContent =
        `Are you sure you want to permanently delete "${title}" (#${id})? This cannot be undone.`;
    document.getElementById("confirmDeleteModal").hidden = false;
}

/* ==========================================================
   UI & SAFETY UTILITIES
   ========================================================== */

function isSafeHttpUrl(url) {
    if (!url) return false;
    return /^https?:\/\/[^\s]+$/i.test(url.trim());
}

function isSafeLinkUrl(url) {
    if (!url) return false;
    const trimmed = url.trim();
    return /^https?:\/\/[^\s]+$/i.test(trimmed) || /^images\/[A-Za-z0-9._/%-]+$/.test(trimmed);
}

function isSafePosterUrl(url) {
    if (!url) return false;
    const trimmed = url.trim();
    return /^https?:\/\/[^\s]+$/i.test(trimmed)
        || /^images\/[A-Za-z0-9._/%-]+$/.test(trimmed)
        || /^\/uploads\/events\/[a-f0-9-]{36}\.(jpg|jpeg|png|webp)$/.test(trimmed);
}

function resolvePosterDisplayUrl(url) {
    if (!isSafePosterUrl(url)) return "";
    const trimmed = url.trim();
    return trimmed.startsWith("/uploads/events/") ? `${API_ORIGIN}${trimmed}` : trimmed;
}

function formatFileSize(bytes) {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

function isPastDate(dateStr) {
    if (!dateStr) return false;
    const today = new Date();
    const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
    return String(dateStr) < todayKey;
}

function renderLoading(container, text) {
    if (!container) return;
    container.innerHTML = `
        <div class="table-state">
            <div class="inline-spinner"></div>
            ${escapeHtml(text)}
        </div>`;
}

function renderError(container, text) {
    if (!container) return;
    container.innerHTML = `
        <div class="table-state error">
            <strong>Unable to load data</strong>
            ${escapeHtml(text)}
        </div>`;
}

function showAlert(el, type, msg) {
    if (!el) return;
    el.textContent = msg;
    el.className = `alert alert-${type}`;
    el.hidden = false;
}

function clearAlert(el) {
    if (!el) return;
    el.hidden = true;
    el.textContent = "";
    el.className = "alert";
}

function setFieldError(elementId, msg) {
    const el = document.getElementById(elementId);
    if (el) {
        el.textContent = msg;
        el.closest(".form-group")?.classList.add("has-error");
    }
}

function clearFieldErrors(form) {
    form.querySelectorAll(".field-error").forEach((el) => { el.textContent = ""; });
    form.querySelectorAll(".form-group.has-error").forEach((g) => g.classList.remove("has-error"));
}

function setLoading(btn, loading, text) {
    if (!btn) return;
    btn.disabled = loading;
    btn.classList.toggle("is-loading", loading);
    const label = btn.querySelector(".btn-label");
    if (label && text) label.textContent = text;
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");
    if (!toast) return;
    toast.textContent = message;
    toast.className = isError ? "toast error" : "toast";
    toast.hidden = false;
    clearTimeout(state.toastTimer);
    state.toastTimer = setTimeout(() => { toast.hidden = true; }, 2600);
}

function formatDateOnly(value) {
    if (!value) return "—";
    const [y, m, d] = String(value).split("-").map(Number);
    if (!y || !m || !d) return escapeHtml(String(value));
    const date = new Date(y, m - 1, d);
    return date.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

function formatDateTime(value) {
    if (!value) return "—";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return escapeHtml(String(value));
    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

function escapeHtml(str) {
    const div = document.createElement("div");
    div.textContent = String(str);
    return div.innerHTML;
}
