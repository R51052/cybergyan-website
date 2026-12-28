

const API_BASE_URL = "http://localhost:8080/api";
const LEARNING_AREAS = [
    {
        num: "01",
        title: "Network Security",
        tag: "Protecting Networks",
        layout: "bento-wide",
        image: "images/events/domain-network.webp",
        description: "Focuses on safeguarding your network from unauthorized access, misuse, or disruption."
    },
    {
        num: "02",
        title: "Cloud Security",
        tag: "Securing the Cloud",
        layout: "",
        image: "images/events/domain-cloud.jpg",
        description: "Protecting data, apps, and infrastructure in the cloud from breaches and leaks."
    },
    {
        num: "03",
        title: "Endpoint Security",
        tag: "Device Defense",
        layout: "",
        image: "images/events/domain-endpoint.jpg",
        description: "Shields laptops, phones, and desktops from threats and intrusion."
    },
    {
        num: "04",
        title: "Data Security",
        tag: "Safeguarding Info",
        layout: "",
        image: "images/events/domain-data.jpg",
        description: "Ensures privacy of sensitive data through encryption and access control."
    },
    {
        num: "05",
        title: "Mobile Security",
        tag: "Secure Smartphones",
        layout: "",
        image: "images/events/domain-mobile.jpg",
        description: "Protects mobile devices from malware, theft, and data loss."
    },
    {
        num: "06",
        title: "IoT Security",
        tag: "Connected Safety",
        layout: "bento-full",
        image: "images/events/domain-iot.jpg",
        description: "Protects smart devices, homes, and sensors from cyber vulnerabilities."
    }
];

// 8 Original Community Perks
const PERKS_DATA = [
    { title: "Expert Sessions", image: "images/general/perk-expert-session.jpg", description: "Live sessions conducted by experienced cybersecurity professionals with insights on real-world threats and defense strategies." },
    { title: "CTF Challenges", image: "images/general/perk-ctf.png", description: "Capture The Flag competitions to solve puzzles, crack codes, and strengthen hacking skills legally." },
    { title: "Exclusive Tools & Resources", image: "images/general/perk-tools.jpg", description: "Access curated tools, labs, and resources to prepare for global cybersecurity certifications and careers." },
    { title: "Awareness Campaigns", image: "images/general/perk-awareness.jpg", description: "Workshops and outreach drives educating communities about cyber threats, digital hygiene, and online safety." },
    { title: "Interactive Workshops", image: "images/general/perk-workshop.jpeg", description: "Intensive training on cybersecurity topics via group activities, labs, and real-time demos for all levels." },
    { title: "Learning & Certification", image: "images/general/perk-training.jpg", description: "Practice tools and scripts to prepare for industry-recognized certifications and validate your skills." },
    { title: "Hands-On Learning", image: "images/events/domain-iot.jpg", description: "Work with real tools in simulated environments to build confidence with real-time security scenarios." },
    { title: "Career Opportunities", image: "images/general/perk-career.jpg", description: "Explore cybersecurity roles with job alerts, internship updates, and industry mentorship." }
];

// Original Events — Past conference clearly closed; placeholder for next event
const EVENTS_DATA = [
    {
        id: "cybergyan-conf-2025",
        title: "Cyber Gyan Conference 2025",
        status: "past",
        statusLabel: "PAST EVENT • CLOSED",
        date: "13 September 2025",
        location: "Online Meet",
        image: "images/events/conference-agenda.jpg",
        description:
            "Original flagship online meetup covering (1) The Art of Red Teaming, and (2) How to Think Like an Attacker: Understanding the Mindset for Better Defense. This event has concluded and registration is closed.",
        ctaLabel: "View Agenda",
        downloadName: "CyberGyan_Conference_2025_Agenda.jpg"
    },
    {
        id: "upcoming-placeholder",
        title: "Next Community Event (To Be Announced)",
        status: "upcoming",
        statusLabel: "UPCOMING PLACEHOLDER",
        date: "Date TBA",
        location: "Location TBA",
        image: "images/events/cyber-brochure.jpg",
        description:
            "No new upcoming event date is currently published on cybergyan.co.in. Update this entry in js/script.js when CyberGyan announces its next workshop, CTF, or meetup. View the official community brochure in the meantime.",
        ctaLabel: "View Brochure",
        downloadName: "CyberGyan_Brochure.jpg"
    }
];

// 2 Original Mentors
const MENTORS_DATA = [
    {
        name: "Mrs. Mrunal Dahale",
        role: "MENTOR",
        image: "images/team/mentor-mrunal-dahale.jpg",
        bio: "Visionary leader with passion for cybersecurity awareness and training.",
        linkedin: "https://www.linkedin.com/in/mrunal-shahane-dahale-53740318",
        instagram: "https://www.instagram.com/mrunal_shahane_dahale_/",
        x: ""
    },
    {
        name: "Mr. Chinmay Joshi",
        role: "MENTOR",
        image: "images/team/mentor-chinmay-joshi.png",
        bio: "Mentoring youth in cybersecurity practices with strong domain expertise.",
        linkedin: "https://www.linkedin.com/in/chinamay-joshi-466592178",
        instagram: "https://www.instagram.com/chinamayjoshi",
        x: "https://x.com/TornadoSec"
    }
];

// 11 Original Team Members
const TEAM_DATA = [
    { name: "Prathamesh Dhokare", image: "images/team/team-prathamesh.jpg", linkedin: "https://www.linkedin.com/in/prathamesh-dhokare-b52068288" },
    { name: "Raj Mahajan", image: "images/team/team-raj.jpg", linkedin: "https://www.linkedin.com/in/raj-mahajan-75a90a289" },
    { name: "Rahul Ekadi", image: "images/team/team-rahul.jpg", linkedin: "https://www.linkedin.com/in/rahul-ekadi-066605273" },
    { name: "Chaitanya Dahale", image: "images/team/team-chaitanya-dahale.jpg", linkedin: "https://www.linkedin.com/in/chaitanya-dahale-719306243" },
    { name: "Mayur Thakur", image: "images/team/team-mayur.jpg", linkedin: "https://www.linkedin.com/in/mayur-thakur-0a2071254" },
    { name: "Sakshi Thorat", image: "images/team/team-sakshi.jpg", linkedin: "https://www.linkedin.com/in/sakshi-thorat-118b95297" },
    { name: "Rohan Udagatti", image: "images/team/team-rohan.jpg", linkedin: "https://www.linkedin.com/in/rohan-udagatti-2847ba228" },
    { name: "Chaitany Joshi", image: "images/team/team-chaitany-joshi.jpg", linkedin: "https://www.linkedin.com/in/chaitany-joshi-324678299" },
    { name: "Ankita Pawar", image: "images/team/team-ankita.jpg", linkedin: "https://www.linkedin.com/in/ankita-pawar-04a33b2a9" },
    { name: "Dnyanda Nagare", image: "images/team/team-dnyanda.jpeg", linkedin: "https://www.linkedin.com/in/dnyanda-nagare-32560922a" },
    { name: "Priyanka Baste", image: "images/team/team-priyanka.jpg", linkedin: "https://www.linkedin.com/in/priyanka-baste" }
];

// 3 Original OSCP+ Certified Members
const OSCP_DATA = [
    { name: "Piyush Katkar", image: "images/team/oscp-piyush.jpg", certificate: "https://cybergyan.co.in/images/piyush%20OSCP+.pdf" },
    { name: "Yash Malve", image: "images/team/oscp-yash.jpg", certificate: "https://cybergyan.co.in/images/Yash%20OSCP+.jpg" },
    { name: "Omkar Gholap", image: "images/team/oscp-omkar.png", certificate: "https://cybergyan.co.in/images/Omkar%20OSCP+%20.pdf" }
];

const CYBER_TIPS = [
    "Enable multi-factor authentication (MFA) on every email, GitHub, and banking account.",
    "Use a password manager with unique 14+ character passphrases for every service.",
    "Keep operating systems, browsers, and dependencies updated to patch known CVEs.",
    "Verify sender domains and never rush to click urgent links in emails or DMs."
];

const ICON_LINKEDIN = `<svg width="15" height="15" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M4.98 3.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5zM3 9h4v12H3zM9 9h3.8v1.64h.05c.53-1 1.82-2.06 3.75-2.06 4.01 0 4.75 2.64 4.75 6.07V21h-4v-5.6c0-1.34-.02-3.06-1.86-3.06-1.87 0-2.15 1.46-2.15 2.96V21H9z"/></svg>`;
const ICON_INSTAGRAM = `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="2" y="2" width="20" height="20" rx="5" ry="5"></rect><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"></path><line x1="17.5" y1="6.5" x2="17.51" y2="6.5"></line></svg>`;
const ICON_X = `<svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M18.9 2H22l-6.77 7.74L23.2 22h-6.25l-4.89-7.17L5.76 22H2.64l7.24-8.28L2.2 2h6.4l4.42 6.53L18.9 2zm-1.1 18h1.73L7.68 3.9H5.82L17.8 20z"/></svg>`;

let membershipSubmitting = false;
let contactSubmitting = false;
let toastTimer = null;

document.addEventListener("DOMContentLoaded", () => {
    const yearEl = document.getElementById("currentYear");
    if (yearEl) yearEl.textContent = String(new Date().getFullYear());

    initPreloader();
    initNavigation();
    initHeroParticles();
    initStatCounters();
    initCyberTips();
    renderDomains();
    renderPerks();
    initEvents();
    renderPeopleAndAchievements();
    initModal();
    initCardSpotlights();
    initTiltCards();
    initCopyButtons();
    initBackToTop();
    initScrollReveal();
    initContactForm();
});

// Branded preloader (fades out cleanly in ~550ms)
function initPreloader() {
    const loader = document.getElementById("preloader");
    if (!loader) return;
    setTimeout(() => loader.classList.add("done"), 550);
}

// Navigation + scroll progress + accurate scroll-spy
function initNavigation() {
    const navbar = document.getElementById("navbar");
    const navToggle = document.getElementById("navToggle");
    const navLinksWrap = document.getElementById("navLinks");
    const navLinks = document.querySelectorAll(".nav-link");
    const sections = document.querySelectorAll("main section[id]");

    if (navToggle && navLinksWrap) {
        navToggle.addEventListener("click", () => {
            const isOpen = navLinksWrap.classList.toggle("open");
            navToggle.classList.toggle("active", isOpen);
            navToggle.setAttribute("aria-expanded", String(isOpen));
        });

        navLinksWrap.querySelectorAll("a").forEach((link) => {
            link.addEventListener("click", () => {
                navLinksWrap.classList.remove("open");
                navToggle.classList.remove("active");
                navToggle.setAttribute("aria-expanded", "false");
            });
        });
    }

    const onScroll = () => {
        if (navbar) navbar.classList.toggle("scrolled", window.scrollY > 24);

        const bar = document.getElementById("scrollProgress");
        if (bar) {
            const max = document.documentElement.scrollHeight - window.innerHeight;
            bar.style.width = `${max > 0 ? Math.min(100, (window.scrollY / max) * 100) : 0}%`;
        }

        const pos = window.scrollY + 150;
        let activeId = "home";
        sections.forEach((sec) => {
            if (pos >= sec.getBoundingClientRect().top + window.scrollY) {
                activeId = sec.id;
            }
        });

        navLinks.forEach((link) => {
            link.classList.toggle("active", link.getAttribute("href") === `#${activeId}`);
        });
    };

    window.addEventListener("scroll", onScroll, { passive: true });
    onScroll();
}

// Subtle interactive emerald constellation particles in Hero
function initHeroParticles() {
    const canvas = document.getElementById("heroCanvas");
    if (!canvas || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    const ctx = canvas.getContext("2d");
    const count = 38;
    let width = 0;
    let height = 0;
    let mouse = { x: -999, y: -999 };
    const dots = [];

    const resize = () => {
        width = canvas.width = canvas.offsetWidth;
        height = canvas.height = canvas.offsetHeight;
    };
    resize();
    window.addEventListener("resize", resize);

    for (let i = 0; i < count; i++) {
        dots.push({
            x: Math.random() * width,
            y: Math.random() * height,
            vx: (Math.random() - 0.5) * 0.35,
            vy: (Math.random() - 0.5) * 0.35,
            r: Math.random() * 1.6 + 1
        });
    }

    canvas.parentElement.addEventListener("mousemove", (e) => {
        const rect = canvas.getBoundingClientRect();
        mouse.x = e.clientX - rect.left;
        mouse.y = e.clientY - rect.top;
    }, { passive: true });

    const draw = () => {
        ctx.clearRect(0, 0, width, height);

        for (let i = 0; i < dots.length; i++) {
            const d = dots[i];
            d.x += d.vx;
            d.y += d.vy;
            if (d.x < 0 || d.x > width) d.vx *= -1;
            if (d.y < 0 || d.y > height) d.vy *= -1;

            ctx.beginPath();
            ctx.arc(d.x, d.y, d.r, 0, Math.PI * 2);
            ctx.fillStyle = "rgba(0, 230, 118, 0.55)";
            ctx.fill();

            // Faint links between nearby nodes
            for (let j = i + 1; j < dots.length; j++) {
                const o = dots[j];
                const dist = Math.hypot(d.x - o.x, d.y - o.y);
                if (dist < 120) {
                    ctx.beginPath();
                    ctx.moveTo(d.x, d.y);
                    ctx.lineTo(o.x, o.y);
                    ctx.strokeStyle = `rgba(0, 230, 118, ${(1 - dist / 120) * 0.14})`;
                    ctx.stroke();
                }
            }

            // Gentle link toward cursor
            const mDist = Math.hypot(d.x - mouse.x, d.y - mouse.y);
            if (mDist < 140) {
                ctx.beginPath();
                ctx.moveTo(d.x, d.y);
                ctx.lineTo(mouse.x, mouse.y);
                ctx.strokeStyle = `rgba(105, 255, 176, ${(1 - mDist / 140) * 0.25})`;
                ctx.stroke();
            }
        }
        requestAnimationFrame(draw);
    };

    requestAnimationFrame(draw);
}

// Animated counters (re-used for Hero & Achievements)
function initStatCounters() {
    const els = document.querySelectorAll("[data-count]");
    if (!els.length) return;

    const animate = (el) => {
        const target = parseInt(el.dataset.count, 10);
        const suffix = el.dataset.suffix || "";
        if (Number.isNaN(target)) return;

        if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
            el.textContent = `${target}${suffix}`;
            return;
        }

        const start = performance.now();
        const duration = 950;
        const step = (now) => {
            const p = Math.min(1, (now - start) / duration);
            el.textContent = `${Math.round(target * (1 - Math.pow(1 - p, 3)))}${suffix}`;
            if (p < 1) requestAnimationFrame(step);
        };
        requestAnimationFrame(step);
    };

    if (!("IntersectionObserver" in window)) {
        els.forEach(animate);
        return;
    }

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (entry.isIntersecting) {
                animate(entry.target);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.2 });

    els.forEach((el) => observer.observe(el));
}

function initCyberTips() {
    const textEl = document.getElementById("cyberTipText");
    const btn = document.getElementById("nextTipBtn");
    if (!textEl || !btn) return;
    let idx = 0;
    btn.addEventListener("click", () => {
        idx = (idx + 1) % CYBER_TIPS.length;
        textEl.textContent = CYBER_TIPS[idx];
    });
}

// Render Asymmetric Bento Domains Grid
function renderDomains() {
    const grid = document.getElementById("domainsGrid");
    if (!grid) return;

    grid.innerHTML = LEARNING_AREAS.map((area) => `
        <article class="bento-card ${area.layout}">
            <img src="${escapeHtml(area.image)}" alt="${escapeHtml(area.title)}" loading="lazy">
            <div class="bento-overlay" aria-hidden="true"></div>
            <div class="bento-content">
                <div class="bento-top">
                    <span class="bento-num">${escapeHtml(area.num)}</span>
                    <span class="domain-tag">${escapeHtml(area.tag)}</span>
                </div>
                <h3>${escapeHtml(area.title)}</h3>
                <p>${escapeHtml(area.description)}</p>
            </div>
        </article>
    `).join("");
}

// Render Community Perks
function renderPerks() {
    const grid = document.getElementById("perksGrid");
    if (!grid) return;

    grid.innerHTML = PERKS_DATA.map((perk) => `
        <article class="perk-card glass-card">
            <div class="perk-img-wrap">
                <img src="${escapeHtml(perk.image)}" alt="${escapeHtml(perk.title)}" loading="lazy">
            </div>
            <div class="perk-body">
                <h3>${escapeHtml(perk.title)}</h3>
                <p>${escapeHtml(perk.description)}</p>
            </div>
        </article>
    `).join("");
}

// Render Events Vertical Timeline (integrates live published events from GET /api/events
// while preserving original Cyber Gyan Conference 2025 inside #conference-details)
async function initEvents() {
    const grid = document.getElementById("eventsGrid");
    const filters = document.querySelectorAll(".filter-btn");
    if (!grid) return;

    let currentFilter = "all";
    let combinedEvents = [];

    const API_ORIGIN = API_BASE_URL.replace(/\/api\/?$/, "");
    const FALLBACK_POSTER = "images/logo/cybergyan-logo.png";

    const isSafeHttp = (url) => typeof url === "string" && /^https?:\/\/[^\s]+$/i.test(url.trim());
    const resolvePosterUrl = (url) => {
        if (typeof url !== "string") return "";
        const t = url.trim();
        if (/^\/uploads\/events\/[a-f0-9-]{36}\.(jpg|jpeg|png|webp)$/.test(t)) {
            return `${API_ORIGIN}${t}`;
        }
        if (/^https?:\/\/[^\s]+$/i.test(t) || /^images\/[A-Za-z0-9._/%-]+$/.test(t)) {
            return t;
        }
        return "";
    };

    const getTodayKey = () => {
        const now = new Date();
        return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
    };

    const formatEventDate = (isoDate) => {
        const [y, m, d] = String(isoDate || "").split("-").map(Number);
        if (!y || !m || !d) return "Date TBA";
        return new Date(y, m - 1, d).toLocaleDateString("en-IN", {
            day: "numeric",
            month: "long",
            year: "numeric"
        });
    };

    const normalizeApiEvent = (ev) => {
        const todayKey = getTodayKey();
        const isPast = Boolean(ev.eventDate && String(ev.eventDate) < todayKey);
        const regStatus = String(ev.registrationStatus || "HIDDEN").toUpperCase();
        const safeReg = isSafeHttp(ev.registrationUrl) ? ev.registrationUrl.trim() : "";
        return {
            id: `api-${ev.id}`,
            source: "api",
            title: ev.title || "Untitled Event",
            status: isPast ? "past" : "upcoming",
            statusLabel: isPast ? "COMPLETED EVENT" : "UPCOMING EVENT",
            date: formatEventDate(ev.eventDate) + (ev.eventTime ? ` • ${ev.eventTime}` : ""),
            sortDate: ev.eventDate || "",
            location: ev.location || "",
            image: resolvePosterUrl(ev.posterUrl),
            description: ev.description || "",
            registrationUrl: regStatus === "OPEN" && safeReg ? safeReg : "",
            registrationStatus: regStatus,
            ctaLabel: "View Details"
        };
    };

    const sortEvents = (list) => {
        const upcoming = list
            .filter((e) => e.status === "upcoming" && !e.isPlaceholder)
            .sort((a, b) => (a.sortDate || "9999-99-99").localeCompare(b.sortDate || "9999-99-99"));
        const past = list
            .filter((e) => e.status === "past")
            .sort((a, b) => (b.sortDate || "2025-09-13").localeCompare(a.sortDate || "2025-09-13"));
        const placeholders = list.filter((e) => e.isPlaceholder);
        return [...upcoming, ...past, ...placeholders];
    };

    const buildEventsList = (apiEvents) => {
        const hiddenInTimeline = new Set(["upcoming-placeholder", "cybergyan-conf-2025"]);
        const preservedStatic = EVENTS_DATA
            .filter((e) => !hiddenInTimeline.has(e.id))
            .map((e) => ({ ...e, source: "static", sortDate: "" }));

        const confTitle = "cyber gyan conference 2025";
        const staticTitles = new Set([...preservedStatic.map((e) => e.title.trim().toLowerCase()), confTitle]);
        const uniqueApiEvents = apiEvents
            .filter((ev) => !staticTitles.has(String(ev.title || "").trim().toLowerCase()))
            .map(normalizeApiEvent);

        const hasUpcomingApi = uniqueApiEvents.some((e) => e.status === "upcoming");
        const placeholder = EVENTS_DATA.find((e) => e.id === "upcoming-placeholder");
        const extras = !hasUpcomingApi && placeholder
            ? [{ ...placeholder, source: "static", isPlaceholder: true }]
            : [];

        return sortEvents([...uniqueApiEvents, ...preservedStatic, ...extras]);
    };

    const render = (filter = "all") => {
        currentFilter = filter;
        const list = filter === "all"
            ? combinedEvents
            : combinedEvents.filter((e) => e.status === filter);
        grid.innerHTML = "";

        if (!list.length) {
            const empty = document.createElement("div");
            empty.className = "glass-card";
            empty.style.padding = "2rem";
            empty.style.textAlign = "center";
            empty.innerHTML = `<p style="color: var(--text-muted); margin: 0;">No ${escapeHtml(filter)} events are currently published. Check back soon!</p>`;
            grid.appendChild(empty);
            return;
        }

        list.forEach((ev) => {
            const wrap = document.createElement("div");
            wrap.className = "timeline-item";
            const statusClass = ev.status === "past" ? "status-past" : "status-upcoming";
            const dotClass = ev.status === "past" ? "timeline-dot timeline-dot-past" : "timeline-dot";
            const footerNote = ev.registrationStatus === "CLOSED"
                ? "Registration Closed"
                : ev.status === "past"
                    ? (ev.source === "static" ? "Registration Closed" : "Event Completed")
                    : (ev.isPlaceholder ? "Awaiting Official Date" : "Published Event");
            const metaText = ev.location ? `${ev.date} • ${ev.location}` : ev.date;

            const hasCustomPoster = Boolean(ev.image);
            const displayImage = hasCustomPoster ? ev.image : FALLBACK_POSTER;
            const mediaStyle = hasCustomPoster ? "" : ' style="object-fit:contain;padding:2.25rem;background:radial-gradient(circle at 50% 45%, rgba(0, 230, 118, 0.14), #090D0B 78%);"';
            const mediaHtml = `<div class="event-media"><img src="${escapeHtml(displayImage)}" alt="${escapeHtml(ev.title)}" loading="lazy"${mediaStyle}></div>`;

            const registerBtnHtml = ev.registrationUrl
                ? `<a href="${escapeHtml(ev.registrationUrl)}" target="_blank" rel="noopener noreferrer" class="btn btn-primary btn-sm">Register</a>`
                : "";

            wrap.innerHTML = `
                <span class="${dotClass}" aria-hidden="true"></span>
                <article class="event-row-card glass-card ${ev.isPlaceholder ? "event-row-placeholder" : ""}">
                    ${mediaHtml}
                    <div class="event-body">
                        <div class="event-top-row">
                            <span class="status-pill ${statusClass}">${escapeHtml(ev.statusLabel)}</span>
                            <span class="event-meta">${escapeHtml(metaText)}</span>
                        </div>
                        <h3>${escapeHtml(ev.title)}</h3>
                        <p>${escapeHtml(ev.description)}</p>
                        <div class="event-footer">
                            <span class="mono-tag">${escapeHtml(footerNote)}</span>
                            <div style="display:flex;gap:0.6rem;flex-wrap:wrap;">
                                ${registerBtnHtml}
                                <button type="button" class="btn btn-secondary btn-sm">${escapeHtml(ev.ctaLabel)}</button>
                            </div>
                        </div>
                    </div>
                </article>
            `;

            const posterImg = wrap.querySelector(".event-media img");
            if (posterImg) {
                posterImg.addEventListener("error", () => {
                    if (posterImg.dataset.fallbackApplied === "1") return;
                    posterImg.dataset.fallbackApplied = "1";
                    posterImg.src = FALLBACK_POSTER;
                    posterImg.style.objectFit = "contain";
                    posterImg.style.padding = "2.25rem";
                    posterImg.style.background = "radial-gradient(circle at 50% 45%, rgba(0, 230, 118, 0.14), #090D0B 78%)";
                });
            }

            wrap.querySelector("button").addEventListener("click", () => {
                openInfoModal({
                    image: displayImage,
                    badge: ev.statusLabel,
                    badgeClass: statusClass,
                    title: ev.title,
                    description: ev.description,
                    downloadUrl: ev.source === "static" ? ev.image : "",
                    downloadName: ev.downloadName || ""
                });
            });

            grid.appendChild(wrap);
        });
    };

    filters.forEach((btn) => {
        btn.addEventListener("click", () => {
            filters.forEach((b) => b.classList.remove("active"));
            btn.classList.add("active");
            render(btn.dataset.filter || "all");
        });
    });

    // Render preserved brochure placeholder immediately while live API loads.
    combinedEvents = buildEventsList([]);
    render(currentFilter);

    try {
        const res = await fetch(`${API_BASE_URL}/events`, { headers: { Accept: "application/json" } });
        if (!res.ok) return;
        const apiEvents = await safeJson(res);
        if (Array.isArray(apiEvents)) {
            combinedEvents = buildEventsList(apiEvents);
            render(currentFilter);
        }
    } catch {
        // Backend unreachable — preserved brochure placeholder remains displayed.
    }
}

// Render Mentors (alternating executive spotlights), Team (tall portraits), OSCP+ (trophy stage)
function renderPeopleAndAchievements() {
    const mentorsGrid = document.getElementById("mentorsGrid");
    const teamGrid = document.getElementById("teamGrid");
    const oscpGrid = document.getElementById("oscpGrid");

    if (mentorsGrid) {
        mentorsGrid.innerHTML = MENTORS_DATA.map((m, i) => `
            <article class="mentor-feature glass-card ${i % 2 === 1 ? "reverse" : ""}">
                <div class="mentor-photo">
                    <img src="${escapeHtml(m.image)}" alt="${escapeHtml(m.name)}" loading="lazy">
                </div>
                <div class="mentor-info">
                    <span class="mentor-watermark" aria-hidden="true">0${i + 1}</span>
                    <span class="mentor-role">${escapeHtml(m.role)}</span>
                    <h3>${escapeHtml(m.name)}</h3>
                    <p>${escapeHtml(m.bio)}</p>
                    <div class="person-socials">
                        <a href="${escapeHtml(m.linkedin)}" target="_blank" rel="noopener noreferrer" class="person-social-pill">${ICON_LINKEDIN} LinkedIn</a>
                        <a href="${escapeHtml(m.instagram)}" target="_blank" rel="noopener noreferrer" class="person-social-pill">${ICON_INSTAGRAM} Instagram</a>
                        ${m.x ? `<a href="${escapeHtml(m.x)}" target="_blank" rel="noopener noreferrer" class="person-social-pill">${ICON_X} X</a>` : ""}
                    </div>
                </div>
            </article>
        `).join("");
    }

    if (teamGrid) {
        teamGrid.innerHTML = TEAM_DATA.map((t) => `
            <article class="team-portrait-card">
                <img src="${escapeHtml(t.image)}" alt="${escapeHtml(t.name)}" loading="lazy">
                <div class="team-portrait-overlay">
                    <h4>${escapeHtml(t.name)}</h4>
                    <a href="${escapeHtml(t.linkedin)}" target="_blank" rel="noopener noreferrer" class="icon-circle-link" aria-label="${escapeHtml(t.name)} LinkedIn">${ICON_LINKEDIN}</a>
                </div>
            </article>
        `).join("");
    }

    if (oscpGrid) {
        oscpGrid.innerHTML = OSCP_DATA.map((o) => `
            <article class="oscp-card glass-card">
                <div class="oscp-photo">
                    <img src="${escapeHtml(o.image)}" alt="${escapeHtml(o.name)}" loading="lazy">
                    <span class="oscp-badge">OSCP+</span>
                </div>
                <h4>${escapeHtml(o.name)}</h4>
                <p>OSCP+ Certified Member</p>
                <a href="${escapeHtml(o.certificate)}" target="_blank" rel="noopener noreferrer" class="btn btn-secondary btn-sm">View Certificate</a>
            </article>
        `).join("");
    }
}

// Modal
function initModal() {
    const modal = document.getElementById("infoModal");
    const closeBtn = document.getElementById("modalCloseBtn");
    const dismissBtn = document.getElementById("modalDismissBtn");
    const brochureBtn = document.getElementById("openBrochureBtn");
    const agendaBtn = document.getElementById("openAgendaBtn");
    const enlargeConfPosterBtn = document.getElementById("enlargeConfPosterBtn");
    const confAgendaBtn = document.getElementById("confAgendaBtn");
    const confBrochureBtn = document.getElementById("confBrochureBtn");
    const featuredConfImg = document.getElementById("featuredConfImg");
    if (featuredConfImg) {
        featuredConfImg.addEventListener("error", () => {
            featuredConfImg.style.display = "none";
        });
    }
    if (!modal) return;

    const close = () => { modal.hidden = true; document.body.style.overflow = ""; };
    if (closeBtn) closeBtn.addEventListener("click", close);
    if (dismissBtn) dismissBtn.addEventListener("click", close);
    modal.addEventListener("click", (e) => { if (e.target === modal) close(); });
    document.addEventListener("keydown", (e) => { if (e.key === "Escape" && !modal.hidden) close(); });

    const openBrochureModal = () => openInfoModal({
        image: "images/events/cyber-brochure.jpg",
        badge: "OFFICIAL BROCHURE",
        badgeClass: "status-upcoming",
        title: "Cyber Gyan Brochure",
        description: "Official brochure preserved from cybergyan.co.in (broucher.html).",
        downloadUrl: "images/events/cyber-brochure.jpg",
        downloadName: "CyberGyan_Brochure.jpg"
    });

    const openAgendaModal = () => openInfoModal({
        image: "images/events/conference-agenda.jpg",
        badge: "PAST EVENT • 13 SEP 2025",
        badgeClass: "status-past",
        title: "Cyber Gyan Conference 2025 Agenda",
        description: "Official online meet agenda preserved from cybergyan.co.in (broucher2.html). Registration for this past session is closed.",
        downloadUrl: "images/events/conference-agenda.jpg",
        downloadName: "CyberGyan_Conference_2025_Agenda.jpg"
    });

    if (brochureBtn) brochureBtn.addEventListener("click", openBrochureModal);
    if (confBrochureBtn) confBrochureBtn.addEventListener("click", openBrochureModal);
    if (agendaBtn) agendaBtn.addEventListener("click", openAgendaModal);
    if (confAgendaBtn) confAgendaBtn.addEventListener("click", openAgendaModal);
    if (enlargeConfPosterBtn) enlargeConfPosterBtn.addEventListener("click", openAgendaModal);
}

function openInfoModal({ image, badge, badgeClass, title, description, downloadUrl, downloadName }) {
    const modal = document.getElementById("infoModal");
    if (!modal) return;
    const dlBtn = document.getElementById("modalDownloadBtn");
    const fullBtn = document.getElementById("modalFullSizeBtn");

    document.getElementById("modalImage").src = image;
    document.getElementById("modalImage").alt = title;
    document.getElementById("modalBadges").innerHTML = `<span class="status-pill ${badgeClass}">${escapeHtml(badge)}</span>`;
    document.getElementById("modalTitle").textContent = title;
    document.getElementById("modalDescription").textContent = description;

    if (downloadUrl) {
        dlBtn.href = downloadUrl;
        dlBtn.download = downloadName || "";
        dlBtn.hidden = false;
        if (fullBtn) { fullBtn.href = downloadUrl; fullBtn.hidden = false; }
    } else {
        dlBtn.hidden = true;
        if (fullBtn) fullBtn.hidden = true;
    }

    modal.hidden = false;
    document.body.style.overflow = "hidden";
}

// Mouse spotlight & subtle 3D card tilt
function initCardSpotlights() {
    document.addEventListener("mousemove", (e) => {
        const card = e.target.closest(".glass-card");
        if (!card) return;
        const rect = card.getBoundingClientRect();
        card.style.setProperty("--mx", `${e.clientX - rect.left}px`);
        card.style.setProperty("--my", `${e.clientY - rect.top}px`);
    }, { passive: true });
}

function initTiltCards() {
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    document.addEventListener("mousemove", (e) => {
        const card = e.target.closest(".bento-card, .oscp-card");
        if (!card) return;
        const rect = card.getBoundingClientRect();
        const x = (e.clientX - rect.left) / rect.width - 0.5;
        const y = (e.clientY - rect.top) / rect.height - 0.5;
        card.style.transform = `perspective(900px) rotateX(${(-y * 4.5).toFixed(2)}deg) rotateY(${(x * 4.5).toFixed(2)}deg) translateY(-4px)`;
    }, { passive: true });

    document.addEventListener("mouseout", (e) => {
        const card = e.target.closest(".bento-card, .oscp-card");
        if (card && !card.contains(e.relatedTarget)) card.style.transform = "";
    });
}

// Scroll Reveal with safety fallback
function initScrollReveal() {
    const items = document.querySelectorAll(".reveal");
    if (!("IntersectionObserver" in window)) {
        items.forEach((el) => el.classList.add("visible"));
        return;
    }

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (entry.isIntersecting) {
                entry.target.classList.add("visible");
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.01, rootMargin: "0px 0px 80px 0px" });

    items.forEach((el) => observer.observe(el));
    setTimeout(() => items.forEach((el) => el.classList.add("visible")), 1200);
}

// Copy-to-clipboard + Toast + Back-to-Top
function showToast(msg) {
    const t = document.getElementById("toast");
    if (!t) return;
    t.textContent = msg;
    t.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { t.hidden = true; }, 2200);
}

function initCopyButtons() {
    document.querySelectorAll(".copy-btn").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const val = btn.dataset.copy;
            if (!val) return;
            try {
                await navigator.clipboard.writeText(val);
                showToast(`Copied: ${val}`);
            } catch {
                showToast("Copy unavailable in this browser.");
            }
        });
    });
}

function initBackToTop() {
    const btn = document.getElementById("backToTop");
    if (!btn) return;
    window.addEventListener("scroll", () => btn.classList.toggle("visible", window.scrollY > 420), { passive: true });
    btn.addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));
}

// Live MySQL Membership Count (GET /api/membership/count)
async function loadLiveMemberCount() {
    const box = document.getElementById("liveMemberCounter");
    const numEl = document.getElementById("liveMemberCountNum");
    if (!box || !numEl) return;
    try {
        const res = await fetch(`${API_BASE_URL}/membership/count`);
        if (!res.ok) return;
        const data = await safeJson(res);
        if (data && typeof data.count === "number") {
            numEl.textContent = String(data.count);
            box.hidden = false;
        }
    } catch {
        // Stay hidden if backend is stopped
    }
}

// ==========================================================
// Membership Form -> POST /api/membership
// ==========================================================
function initMembershipForm() {
    const form = document.getElementById("membershipForm");
    const submitBtn = document.getElementById("membershipSubmitBtn");
    const alertBox = document.getElementById("membershipAlert");
    const reasonInput = document.getElementById("memberReason");
    const counter = document.getElementById("reasonCounter");
    if (!form || !submitBtn || !alertBox) return;

    if (reasonInput && counter) {
        reasonInput.addEventListener("input", () => { counter.textContent = `${reasonInput.value.length} / 1500`; });
    }

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        if (membershipSubmitting) return;
        clearAlert(alertBox);
        clearFormErrors(form);

        const payload = {
            fullName: form.fullName.value.trim(),
            email: form.email.value.trim(),
            phoneNumber: form.phoneNumber.value.trim(),
            collegeName: form.collegeName.value.trim(),
            department: form.department.value.trim(),
            yearOfStudy: form.yearOfStudy.value.trim(),
            reasonToJoin: form.reasonToJoin.value.trim()
        };

        const errors = validateMembership(payload);
        if (Object.keys(errors).length > 0) {
            showFieldErrors(errors, "error-");
            showAlert(alertBox, "error", "Please fix the highlighted fields before submitting.");
            return;
        }

        membershipSubmitting = true;
        setLoadingState(submitBtn, true, "Submitting Application...");

        try {
            const response = await fetch(`${API_BASE_URL}/membership`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
            const result = await safeJson(response);

            if (!response.ok) {
                if (result && result.details) showFieldErrors(result.details, "error-");
                showAlert(alertBox, "error", (result && result.error) || "Could not submit your membership application.");
                return;
            }

            showAlert(alertBox, "success", (result && result.message) || "Welcome to CyberGyan! Your membership application has been saved.");
            form.reset();
            if (counter) counter.textContent = "0 / 1500";
            loadLiveMemberCount();
        } catch (err) {
            console.error("Membership API error:", err);
            showAlert(alertBox, "error", "Cannot reach the Spring Boot backend at http://localhost:8080.");
        } finally {
            membershipSubmitting = false;
            setLoadingState(submitBtn, false, "Submit Membership Application");
        }
    });
}

function validateMembership(d) {
    const e = {};
    const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const phoneRe = /^[+]?[0-9\s-]{10,15}$/;
    const digits = d.phoneNumber.replace(/\D/g, "");

    if (!d.fullName || d.fullName.length < 2) e.fullName = "Full name is required (at least 2 characters).";
    if (!d.email || !emailRe.test(d.email)) e.email = "Please enter a valid email address.";
    if (!d.phoneNumber || !phoneRe.test(d.phoneNumber) || digits.length < 10 || digits.length > 15) e.phoneNumber = "Please enter a valid phone number (10 to 15 digits).";
    if (!d.collegeName || d.collegeName.length < 2) e.collegeName = "College name is required.";
    if (!d.department || d.department.length < 2) e.department = "Department is required.";
    if (!d.yearOfStudy) e.yearOfStudy = "Please select your year of study.";
    if (!d.reasonToJoin || d.reasonToJoin.length < 15) e.reasonToJoin = "Please write at least 15 characters about why you want to join.";
    return e;
}

// ==========================================================
// Contact Form -> POST /api/contact
// ==========================================================
function initContactForm() {
    const form = document.getElementById("contactForm");
    const submitBtn = document.getElementById("contactSubmitBtn");
    const alertBox = document.getElementById("contactAlert");
    if (!form || !submitBtn || !alertBox) return;

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        if (contactSubmitting) return;
        clearAlert(alertBox);
        clearFormErrors(form);

        const payload = {
            name: form.name.value.trim(),
            email: form.email.value.trim(),
            subject: form.subject.value.trim(),
            message: form.message.value.trim()
        };

        const errors = validateContact(payload);
        if (Object.keys(errors).length > 0) {
            showFieldErrors(errors, "error-contact-");
            showAlert(alertBox, "error", "Please fix the highlighted fields before sending.");
            return;
        }

        contactSubmitting = true;
        setLoadingState(submitBtn, true, "Sending Message...");

        try {
            const response = await fetch(`${API_BASE_URL}/contact`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
            const result = await safeJson(response);

            if (!response.ok) {
                if (result && result.details) showFieldErrors(result.details, "error-contact-");
                showAlert(alertBox, "error", (result && result.error) || "Could not send your message. Please try again.");
                return;
            }

            showAlert(alertBox, "success", (result && result.message) || "Thank you for contacting CyberGyan! Your message has been received.");
            form.reset();
        } catch (err) {
            console.error("Contact API error:", err);
            showAlert(alertBox, "error", "Cannot reach the Spring Boot backend at http://localhost:8080.");
        } finally {
            contactSubmitting = false;
            setLoadingState(submitBtn, false, "Send Message");
        }
    });
}

function validateContact(d) {
    const e = {};
    const emailRe = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!d.name || d.name.length < 2) e.name = "Name is required (at least 2 characters).";
    if (!d.email || !emailRe.test(d.email)) e.email = "Please enter a valid email address.";
    if (!d.subject || d.subject.length < 3) e.subject = "Subject must be at least 3 characters.";
    if (!d.message || d.message.length < 10) e.message = "Message must be at least 10 characters.";
    return e;
}

// Shared helpers
function showFieldErrors(errors, prefix) {
    Object.entries(errors).forEach(([field, msg]) => {
        const el = document.getElementById(`${prefix}${field}`);
        if (el) { el.textContent = msg; const g = el.closest(".form-group"); if (g) g.classList.add("has-error"); }
    });
}

function clearFormErrors(form) {
    form.querySelectorAll(".field-error").forEach((el) => { el.textContent = ""; });
    form.querySelectorAll(".form-group.has-error").forEach((g) => g.classList.remove("has-error"));
}

function showAlert(el, type, msg) { el.textContent = msg; el.className = `form-alert ${type}`; el.hidden = false; }
function clearAlert(el) { el.hidden = true; el.textContent = ""; el.className = "form-alert"; }

function setLoadingState(btn, loading, text) {
    btn.disabled = loading;
    btn.classList.toggle("is-loading", loading);
    const label = btn.querySelector(".btn-label");
    if (label) label.textContent = text;
}

async function safeJson(res) { try { return await res.json(); } catch { return null; } }
function escapeHtml(str) { const d = document.createElement("div"); d.textContent = String(str); return d.innerHTML; }


/* ==========================================
   CYBERGYAN MEMBERSHIP GOOGLE FORM
========================================== */

// Official Google Form URL
const MEMBERSHIP_FORM_URL =
    "https://docs.google.com/forms/d/e/1FAIpQLSfIuIuyTwG3aZsEZgR9PyC0KDtLnTaN3-AOmqDnQ_MophZKAg/viewform";


/* ==========================================
   INITIALIZE MEMBERSHIP LINKS
========================================== */

function initMembershipLinks() {

    // Find all membership Google Form links
    const membershipLinks = document.querySelectorAll(
        "[https://docs.google.com/forms/d/e/1FAIpQLSfIuIuyTwG3aZsEZgR9PyC0KDtLnTaN3-AOmqDnQ_MophZKAg/viewform]"
    );

    membershipLinks.forEach((link) => {

        // Get Google Form URL
        const formUrl = (
            link.dataset.googleFormUrl || ""
        ).trim();

        // Check empty URL
        if (!formUrl) {

            link.removeAttribute("href");

            link.addEventListener("click", (event) => {

                event.preventDefault();

                showMembershipMessage(
                    "Google Form link is not configured yet."
                );

            });

            return;
        }

        try {

            // Validate URL
            const parsedUrl = new URL(formUrl);

            const validGoogleForm =
                parsedUrl.protocol === "https:" &&
                (
                    parsedUrl.hostname === "forms.gle" ||
                    parsedUrl.hostname === "docs.google.com"
                );

            if (!validGoogleForm) {

                link.removeAttribute("href");

                link.setAttribute(
                    "aria-disabled",
                    "true"
                );

                return;
            }

            // Set validated Google Form URL
            link.href = parsedUrl.href;

            // Open in a new tab
            link.target = "_blank";

            // Security settings
            link.rel = "noopener noreferrer";

            // Enable the link
            link.removeAttribute("aria-disabled");

        } catch (error) {

            console.error(
                "Invalid membership Google Form URL:",
                error
            );

            link.removeAttribute("href");

            link.setAttribute(
                "aria-disabled",
                "true"
            );

        }

    });

}


/* ==========================================
   MEMBERSHIP MESSAGE
========================================== */

function showMembershipMessage(message) {

    // Use existing website toast function if available
    if (typeof showToast === "function") {

        showToast(message);

    } else {

        alert(message);

    }

}



document.addEventListener("DOMContentLoaded", () => {

    initMembershipLinks();

});
