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

/* ================= PAGINATION STATE ================= */
let currentPage = 0;
const pageSize = 10;
let hasNextPage = false;

/* ================= INIT ================= */
document.addEventListener("DOMContentLoaded", () => {
  loadTickets();
});

/* ================= LOAD TICKETS ================= */
function loadTickets() {
  const params = new URLSearchParams();
  params.append("page", currentPage);
  params.append("size", pageSize);
  params.append("sort", "createdAt,desc");

  if (role === "CUSTOMER") params.append("myTickets", "true");
  if (role === "AGENT") params.append("assignedToMe", "true");
  // ADMIN → no filter

  fetch(`http://localhost:8080/api/tickets/search?${params}`, {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(page => {
      renderTickets(page.content || []);
      hasNextPage = page.content && page.content.length === pageSize;
      renderPagination();
    })
    .catch(() => {
      document.getElementById("historyTicketTable").innerHTML =
        `<tr><td colspan="4">Failed to load tickets</td></tr>`;
    });
}

/* ================= RENDER TABLE ================= */
function renderTickets(tickets) {
  const body = document.getElementById("historyTicketTable");
  body.innerHTML = "";

  if (!tickets.length) {
    body.innerHTML = `<tr><td colspan="4">No tickets found</td></tr>`;
    return;
  }

  tickets.forEach(t => {
    body.innerHTML += `
      <tr class="clickable-row" onclick="openHistory(${t.id})">
        <td>#${t.id}</td>
        <td>${t.title}</td>
        <td>
          <span class="status-badge status-${t.status}">
            ${t.status}
          </span>
        </td>
        <td>${new Date(t.createdAt).toLocaleString()}</td>
      </tr>
    `;
  });
}

/* ================= PAGINATION (FIXED & SAFE) ================= */
function renderPagination() {
  const box = document.getElementById("historyPagination");
  box.innerHTML = "";

  // PREV
  const prev = document.createElement("button");
  prev.className = "btn";
  prev.innerText = "Prev";
  prev.disabled = currentPage === 0;
  prev.onclick = () => {
    if (currentPage > 0) {
      currentPage--;
      loadTickets();
    }
  };
  box.appendChild(prev);

  // PAGE INFO
  const info = document.createElement("span");
  info.style.margin = "0 12px";
  info.innerText = `Page ${currentPage + 1}`;
  box.appendChild(info);

  // NEXT
  const next = document.createElement("button");
  next.className = "btn";
  next.innerText = "Next";
  next.disabled = !hasNextPage;
  next.onclick = () => {
    if (hasNextPage) {
      currentPage++;
      loadTickets();
    }
  };
  box.appendChild(next);
}

/* ================= OPEN HISTORY ================= */
function openHistory(ticketId) {
  window.location.href = `ticket-history-detail.html?id=${ticketId}`;
}
