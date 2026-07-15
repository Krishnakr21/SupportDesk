function parseJwt(token) {
  try {
    return JSON.parse(atob(token.split(".")[1]));
  } catch {
    return null;
  }
}

function loadLayout() {
  const token = localStorage.getItem("token");
  if (!token) {
    window.location.href = "index.html";
    return;
  }

  const user = parseJwt(token);
  const role = user?.role;

  /* ---------- HEADER ---------- */
  fetch("/layout/header.html")
    .then(res => res.text())
    .then(html => {
      document.getElementById("header").innerHTML = html;
    });

  /* ---------- SIDEBAR ---------- */
  fetch("/layout/sidebar.html")
    .then(res => res.text())
    .then(html => {
      document.getElementById("sidebar").innerHTML = html;

      // 🔐 ROLE AWARE VISIBILITY
      document.querySelectorAll("[data-role]").forEach(el => {
        const allowedRoles = el.getAttribute("data-role").split(" ");
        if (!allowedRoles.includes("ALL") && !allowedRoles.includes(role)) {
          el.style.display = "none";
        }
      });
    });
}

loadLayout();
