/* ================= SAFE LOAD LOCK ================= */
let isLoading = false;

/* ================= PAGINATION STATE ================= */
let currentPage = 0;
const pageSize = 10;
let totalPages = 0;
let hasNextPage = false;
let isFirstPage = true;

/* ================= AUTH ================= */
const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

/* ================= JWT ================= */
function parseJwt(token) {
  try {
    return JSON.parse(atob(token.split(".")[1]));
  } catch {
    return null;
  }
}

const user = parseJwt(token);
const role = user?.role;

/* ================= INIT ================= */
document.addEventListener("DOMContentLoaded", () => {
  setupRoleFilters();
  loadTickets();
});

/* ================= ROLE FILTER ================= */
function setupRoleFilters() {
  if (role === "ADMIN") {
    document.getElementById("adminAgentFilter").style.display = "block";
    loadAgentsForFilter();
  }
}

/* ================= LOAD AGENTS ================= */
function loadAgentsForFilter() {
  fetch("http://localhost:8080/api/admin/user-queries/agents", {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(agents => {
      const select = document.getElementById("agentFilter");
      select.innerHTML = `
        <option value="">All</option>
        <option value="UNASSIGNED">Unassigned</option>
      `;
      agents.forEach(a => {
        const opt = document.createElement("option");
        opt.value = a.id;
        opt.innerText = a.fullName;
        select.appendChild(opt);
      });
    });
}

/* ================= LOAD TICKETS ================= */
function loadTickets() {
  if (isLoading) return;
  isLoading = true;

  const params = new URLSearchParams();
  params.append("page", currentPage);
  params.append("size", pageSize);

  const status = document.getElementById("statusFilter")?.value;
  const keyword = document.getElementById("keywordFilter")?.value;
  const sort = document.getElementById("sortFilter")?.value;
  const startDate = document.getElementById("startDateFilter")?.value;
  const endDate = document.getElementById("endDateFilter")?.value;
  const agentValue = document.getElementById("agentFilter")?.value;

  if (status) params.append("status", status);
  if (keyword) params.append("keyword", keyword);
  if (startDate) params.append("startDate", startDate);
  if (endDate) params.append("endDate", endDate);
  if (sort) params.append("sort", sort);

  if (role === "CUSTOMER") params.append("myTickets", "true");
  if (role === "AGENT") params.append("assignedToMe", "true");

  if (role === "ADMIN") {
    if (agentValue === "UNASSIGNED") params.append("unassigned", "true");
    else if (agentValue) params.append("agentId", agentValue);
  }

  fetch(`http://localhost:8080/api/tickets/search?${params}`, {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(page => {
      totalPages = page.totalPages;
      isFirstPage = page.first;

      /* 🔥 FINAL AUTHORITY */
      hasNextPage = page.content && page.content.length === pageSize;

      renderTickets(page.content);
      updatePaginationUI();
    })
    .finally(() => isLoading = false);
}

/* ================= RENDER TABLE ================= */
function renderTickets(tickets) {
  const body = document.getElementById("ticketTable");
  body.innerHTML = "";

  if (!tickets || tickets.length === 0) {
    body.innerHTML = `<tr><td colspan="5">No tickets found</td></tr>`;
    return;
  }

  tickets.forEach(t => {
    body.innerHTML += `
      <tr class="clickable-row" onclick="openTicket(${t.id})">
        <td>${t.id}</td>
        <td>${t.title}</td>
        <td><span class="status-badge status-${t.status}">${t.status}</span></td>
        <td>${t.priorityName || "-"}</td>
        <td>${new Date(t.createdAt).toLocaleString()}</td>
      </tr>`;
  });
}

/* ================= PAGINATION UI ================= */
function updatePaginationUI() {
  const info = document.getElementById("pageInfo");
  const prevBtn = document.getElementById("prevBtn");
  const nextBtn = document.getElementById("nextBtn");

  info.innerText = `Page ${currentPage + 1} of ${totalPages || 1}`;

  prevBtn.disabled = isFirstPage;
  nextBtn.disabled = !hasNextPage;
}

/* ================= NAVIGATION ================= */
function nextPage() {
  if (isLoading || !hasNextPage) return;
  currentPage++;
  loadTickets();
}

function prevPage() {
  if (isLoading || currentPage === 0) return;
  currentPage--;
  loadTickets();
}

/* ================= HELPERS ================= */
function resetFilters() {
  document.getElementById("statusFilter").value = "";
  document.getElementById("keywordFilter").value = "";
  document.getElementById("startDateFilter").value = "";
  document.getElementById("endDateFilter").value = "";
  document.getElementById("sortFilter").value = "createdAt,desc";

  const agent = document.getElementById("agentFilter");
  if (agent) agent.value = "";

  currentPage = 0;
  loadTickets();
}

function openTicket(id) {
  window.location.href = `ticket-view.html?id=${id}`;
}

function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}
