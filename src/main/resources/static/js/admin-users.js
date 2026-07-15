/* ================= AUTH ================= */
const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

/* ================= PAGINATION STATE ================= */
let isLoading = false;
let currentPage = 0;
const pageSize = 10;

let totalPages = 0;
let isFirstPage = true;
let hasNextPage = false;

/* ================= SORT ================= */
let currentSort = "createdAt,desc";

/* ================= INIT ================= */
document.addEventListener("DOMContentLoaded", () => {
    loadUsers(0);
});

/* ================= LOAD USERS ================= */
function loadUsers(page = 0) {
    if (isLoading) return;
    isLoading = true;

    currentPage = page;

    const keyword = encodeURIComponent(
        document.getElementById("search").value.trim()
    );

    fetch(
        `http://localhost:8080/api/admin/users/search?keyword=${keyword}&page=${currentPage}&size=${pageSize}&sort=${currentSort}`,
        {
            headers: { Authorization: "Bearer " + token }
        }
    )
        .then(res => res.json())
        .then(pageData => {
            totalPages = pageData.totalPages;
            isFirstPage = pageData.first;

            // 🔥 FINAL AUTHORITY
            hasNextPage =
                pageData.content && pageData.content.length === pageSize;

            renderUsers(pageData.content);
            updatePaginationUI();
        })
        .finally(() => (isLoading = false));
}

/* ================= RENDER TABLE ================= */
function renderUsers(users) {
    const body = document.getElementById("usersBody");
    body.innerHTML = "";

    if (!users || users.length === 0) {
        body.innerHTML = `
            <tr>
                <td colspan="5" style="text-align:center; color:#64748b;">
                    No users found
                </td>
            </tr>`;
        return;
    }

    users.forEach(u => {
        body.innerHTML += `
        <tr>
            <td>${u.fullName}</td>
            <td>${u.email}</td>
            <td><span class="status-badge">${u.role}</span></td>
            <td>
              <span class="status-badge ${
                  u.status === "ACTIVE"
                      ? "status-RESOLVED"
                      : "status-CLOSED"
              }">
                ${u.status}
              </span>
            </td>
            <td>
              <button class="btn"
                onclick="toggleStatus(${u.id}, '${u.status}', this)">
                ${u.status === "ACTIVE" ? "Deactivate" : "Activate"}
              </button>
            </td>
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

/* ================= PAGINATION ACTIONS ================= */
function nextPage() {
    if (isLoading || !hasNextPage) return;
    loadUsers(currentPage + 1);
}

function prevPage() {
    if (isLoading || currentPage === 0) return;
    loadUsers(currentPage - 1);
}

/* ================= TOGGLE USER STATUS ================= */
function toggleStatus(userId, status, btn) {
    withButtonLock(btn, () =>
        fetch(
            `http://localhost:8080/api/admin/users/${userId}/${
                status === "ACTIVE" ? "deactivate" : "activate"
            }`,
            {
                method: "PATCH",
                headers: {
                    Authorization: "Bearer " + token
                }
            }
        ).then(() => loadUsers(currentPage))
    );
}

/* ================= SORT ================= */
function sort(field) {
    const [currentField, dir] = currentSort.split(",");
    currentSort =
        currentField === field && dir === "asc"
            ? `${field},desc`
            : `${field},asc`;

    loadUsers(0);
}

/* ================= LOGOUT ================= */
function logout() {
    localStorage.removeItem("token");
    window.location.href = "index.html";
}
