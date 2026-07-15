const token = localStorage.getItem("token");

if (!token) {
  window.location.href = "index.html";
}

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

/* ================= USER INFO (UNCHANGED) ================= */
if (user) {
  document.getElementById("userInfo").innerText =
    `Logged in as: ${user.role} | ${user.sub}`;
}

/* ================= NAVIGATION (UNCHANGED) ================= */
function goTickets() {
  window.location.href = "tickets.html";
}

/* ================= LOGOUT (UNCHANGED) ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}

/* =========================================================
   🟢 DASHBOARD METRICS (ROLE-AWARE & BACKEND-CORRECT)
   ========================================================= */
function loadDashboardMetrics() {
  fetch("http://localhost:8080/api/dashboard/summary", {
    headers: {
      Authorization: "Bearer " + token
    }
  })
    .then(res => {
      if (!res.ok) throw new Error("Unauthorized");
      return res.json();
    })
    .then(data => renderMetrics(data))
    .catch(err => {
      console.error("Dashboard load failed", err);
      document.getElementById("dashboardMetrics").innerHTML =
        `<p>Unable to load dashboard data</p>`;
    });
}

function renderMetrics(data) {
  const box = document.getElementById("dashboardMetrics");
  box.innerHTML = "";

  /* ================= ADMIN DASHBOARD ================= */
  if (role === "ADMIN") {
    box.innerHTML = `
      <div class="kpi-box">
        <label>Total Tickets</label>
        <div>${data.totalTickets}</div>
      </div>

      <div class="kpi-box">
        <label>Open</label>
        <div>${data.openTickets}</div>
      </div>

      <div class="kpi-box">
        <label>In Progress</label>
        <div>${data.inProgressTickets}</div>
      </div>

      <div class="kpi-box">
        <label>Resolved</label>
        <div>${data.resolvedTickets}</div>
      </div>

      <div class="kpi-box">
        <label>Closed</label>
        <div>${data.closedTickets}</div>
      </div>

      <div class="kpi-box">
        <label>Unassigned</label>
        <div>${data.unassignedTickets}</div>
      </div>
    `;
  }

  /* ================= AGENT DASHBOARD ================= */
 if (role === "AGENT") {
   box.innerHTML = `
     <div class="kpi-box">
       <label>Assigned to Me</label>
       <div>${data.myAssignedTickets}</div>
     </div>

     <div class="kpi-box">
       <label>Open</label>
       <div>${data.openTickets}</div>
     </div>

     <div class="kpi-box">
       <label>In Progress</label>
       <div>${data.inProgressTickets}</div>
     </div>

     <div class="kpi-box">
       <label>Resolved</label>
       <div>${data.resolvedTickets}</div>
     </div>
   `;
 }

  /* ================= CUSTOMER DASHBOARD ================= */
if (role === "CUSTOMER") {
  box.innerHTML = `
    <div class="kpi-box">
      <label>My Tickets</label>
      <div>${data.myCreatedTickets}</div>
    </div>

    <div class="kpi-box">
      <label>Open</label>
      <div>${data.openTickets}</div>
    </div>

    <div class="kpi-box">
      <label>Resolved</label>
      <div>${data.resolvedTickets}</div>
    </div>

    <div class="kpi-box">
      <label>Closed</label>
      <div>${data.closedTickets}</div>
    </div>
  `;
}
}
/* ================= EXPORT CSV (ADMIN) ================= */
document.addEventListener("DOMContentLoaded", () => {
  loadDashboardMetrics();

  if (role === "ADMIN") {
    const btn = document.getElementById("exportBtn");
    if (btn) btn.style.display = "inline-block";
  }
});

function exportTickets() {
  fetch("http://localhost:8080/api/admin/reports/tickets", {
    headers: {
      Authorization: "Bearer " + token
    }
  })
    .then(res => {
      if (!res.ok) throw new Error("Unauthorized");
      return res.blob();
    })
    .then(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "tickets-report.csv";
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    })
    .catch(() => alert("Export failed"));
}
