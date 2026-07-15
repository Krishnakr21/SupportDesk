const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

let prioritiesCache = [];

/* ================= LOAD ================= */
document.addEventListener("DOMContentLoaded", loadPriorities);

function loadPriorities() {
  fetch("http://localhost:8080/api/admin/priorities", {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(data => {
      prioritiesCache = data;
      renderPriorities(data);
    })
    .catch(() => alert("Failed to load priorities"));
}

/* ================= RENDER ================= */
function renderPriorities(list) {
  const table = document.getElementById("priorityTable");
  table.innerHTML = "";

  if (!list.length) {
    table.innerHTML = `<tr><td colspan="4">No priorities found</td></tr>`;
    return;
  }

  list.forEach(p => {
    table.innerHTML += `
      <tr>
        <td>${p.name}</td>
        <td>${p.slaHours}</td>
        <td>
          <span class="status-badge ${p.active ? 'status-RESOLVED' : 'status-CLOSED'}">
            ${p.active ? "ACTIVE" : "INACTIVE"}
          </span>
        </td>
        <td>
          <div style="display:flex; gap:10px;">
            <button class="btn" onclick="togglePriority(${p.id}, this)">
              ${p.active ? "Deactivate" : "Activate"}
            </button>

            <button class="btn" onclick="deletePriority(${p.id}, this)">
              Delete
            </button>
          </div>
        </td>
      </tr>
    `;
  });
}

/* ================= CREATE ================= */

   function createPriority() {
     const nameInput = pName.value.trim();
     const slaHours = Number(pSla.value);

     if (nameInput.length < 2) {
       alert("Priority name must be at least 2 characters");
       return;
     }

     if (!slaHours || slaHours < 1) {
       alert("SLA hours must be greater than 0");
       return;
     }

     // 🔒 Normalize name (case-insensitive handling)
     const normalizedName = nameInput.toUpperCase();

     // ❌ DUPLICATE CHECK (LOW vs low vs LOW)
     const exists = prioritiesCache.some(
       p => p.name.toUpperCase() === normalizedName
     );

     if (exists) {
       alert(`Priority "${normalizedName}" already exists`);
       return;
     }

     // ✅ Safe to create
     withButtonLock(
       document.querySelector(".card .btn"),
       () =>
         fetch("http://localhost:8080/api/admin/priorities/create", {
           method: "POST",
           headers: {
             "Content-Type": "application/json",
             Authorization: "Bearer " + token
           },
           body: JSON.stringify({
             name: normalizedName,
             slaHours
           })
         })
           .then(res => {
             if (!res.ok) throw new Error("Create failed");
             pName.value = "";
             pSla.value = "";
             loadPriorities();
           })
           .catch(() => alert("Create failed"))
     );
   }

/* ================= TOGGLE ACTIVE ================= */
function togglePriority(id, btn) {
  const p = prioritiesCache.find(x => x.id === id);
  if (!p) return;

  withButtonLock(btn, () =>
    fetch(`http://localhost:8080/api/admin/priorities/${id}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        name: p.name,
        slaHours: p.slaHours,
        active: !p.active
      })
    }).then(loadPriorities)
  );
}

/* ================= DELETE ================= */
function deletePriority(id, btn) {
  if (!confirm("Delete this priority?")) return;

  withButtonLock(btn, () =>
    fetch(`http://localhost:8080/api/admin/priorities/${id}`, {
      method: "DELETE",
      headers: { Authorization: "Bearer " + token }
    }).then(loadPriorities)
  );
}

/* ================= LOGOUT ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}
