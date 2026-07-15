const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

let categoriesCache = [];

/* ================= LOAD ================= */
document.addEventListener("DOMContentLoaded", loadCategories);

function loadCategories() {
  fetch("http://localhost:8080/api/admin/categories", {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(data => {
      categoriesCache = data;
      renderCategories(data);
    })
    .catch(() => alert("Failed to load categories"));
}

/* ================= RENDER ================= */
function renderCategories(categories) {
  const table = document.getElementById("categoryTable");
  table.innerHTML = "";

  if (!categories.length) {
    table.innerHTML = `<tr><td colspan="3">No categories found</td></tr>`;
    return;
  }

  categories.forEach(c => {
    table.innerHTML += `
      <tr>
        <td>${c.name}</td>
        <td>
          <span class="status-badge ${c.active ? 'status-RESOLVED' : 'status-CLOSED'}">
            ${c.active ? "ACTIVE" : "INACTIVE"}
          </span>
        </td>

<td>
  <div style="display:flex; gap:10px;">
    <button class="btn" onclick="toggleCategory(${c.id}, this)">
      ${c.active ? "Deactivate" : "Activate"}
    </button>

    <button class="btn" onclick="deleteCategory(${c.id}, this)">
      Delete
    </button>
  </div>
</td>

      </tr>
    `;
  });
}

/* ================= CREATE ================= */
function createCategory() {
  const name = catName.value.trim();
  const description = catDesc.value.trim();

  if (name.length < 2 || name.length > 50) {
    alert("Category name must be 2–50 characters");
    return;
  }

  withButtonLock(
    document.querySelector(".card .btn"),
    () =>
      fetch("http://localhost:8080/api/admin/categories/create", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + token
        },
        body: JSON.stringify({ name, description })
      })
        .then(res => {
          if (!res.ok) return res.json().then(e => { throw e; });
          catName.value = "";
          catDesc.value = "";
          loadCategories();
        })
        .catch(err => alert(err.message || "Create failed"))
  );
}


/* ================= TOGGLE ACTIVE ================= */
function toggleCategory(id, btn) {
  const c = categoriesCache.find(x => x.id === id);
  if (!c) return;

  withButtonLock(btn, () =>
    fetch(`http://localhost:8080/api/admin/categories/${id}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        name: c.name,
        description: c.description,
        active: !c.active
      })
    }).then(loadCategories)
  );
}

/* ================= DELETE ================= */
function deleteCategory(id, btn) {
  if (!confirm("Delete this category?")) return;

  withButtonLock(btn, () =>
    fetch(`http://localhost:8080/api/admin/categories/${id}`, {
      method: "DELETE",
      headers: { Authorization: "Bearer " + token }
    }).then(loadCategories)
  );
}

/* ================= LOGOUT ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}