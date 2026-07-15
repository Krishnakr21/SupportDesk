const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

/* ================= LOAD CATEGORIES ================= */
fetch("http://localhost:8080/api/categories", {
  headers: { "Authorization": "Bearer " + token }
})
.then(res => res.json())
.then(data => {
  const select = document.getElementById("categorySelect");
  select.innerHTML = `<option value="">-- Select Category --</option>`;

  data.forEach(c => {
    const opt = document.createElement("option");
    opt.value = c.id;
    opt.innerText = c.name;
    select.appendChild(opt);
  });
});

/* ================= LOAD PRIORITIES ================= */
fetch("http://localhost:8080/api/priorities", {
  headers: { "Authorization": "Bearer " + token }
})
.then(res => res.json())
.then(data => {
  const select = document.getElementById("prioritySelect");
  select.innerHTML = `<option value="">-- Select Priority --</option>`;

  data.forEach(p => {
    const opt = document.createElement("option");
    opt.value = p.id;
    opt.innerText = `${p.name} (SLA ${p.slaHours}h)`;
    select.appendChild(opt);
  });
});

/* ================= CREATE TICKET ================= */
function createTicket() {

  const title = document.getElementById("title").value.trim();
  const description = document.getElementById("description").value.trim();
  const categoryId = document.getElementById("categorySelect").value;
  const priorityId = document.getElementById("prioritySelect").value;

  if (!title || !description || !categoryId || !priorityId) {
    document.getElementById("error").innerText = "All fields are required";
    return;
  }

  fetch("http://localhost:8080/api/tickets", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + token
    },
    body: JSON.stringify({
      title,
      description,
      categoryId,
      priorityId
    })
  })
  .then(res => {
    if (!res.ok) throw new Error();
    return res.json();
  })
  .then(ticket => {
    alert("Ticket created successfully");
    window.location.href = `ticket-view.html?id=${ticket.id}`;
  })
  .catch(() => {
    document.getElementById("error").innerText = "Failed to create ticket";
  });
}

/* ================= LOGOUT ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}
