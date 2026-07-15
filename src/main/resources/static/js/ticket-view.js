/* ================= SAFE BUTTON LOCK (ADD ONLY) ================= */
function withButtonLock(button, action) {
  if (!button) return;

  if (button.disabled) return; // already clicked

  const originalText = button.innerText;

  button.disabled = true;
  button.innerText = "Please wait...";

  Promise.resolve(action())
    .catch(() => {})
    .finally(() => {
      button.disabled = false;
      button.innerText = originalText;
    });
}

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
const userId = Number(user?.userId);

// ADMIN → show clone button
if (role === "ADMIN") {
  const cloneBtn = document.getElementById("cloneTicketBtn");
  if (cloneBtn) cloneBtn.style.display = "inline-block";
}

/* ================= URL PARAM ================= */
const params = new URLSearchParams(window.location.search);
const ticketId = params.get("id");

if (!ticketId) {
  alert("Ticket ID missing");
  window.location.href = "tickets.html";
}

/* ================= LOAD TICKET ================= */
fetch(`http://localhost:8080/api/tickets/${ticketId}`, {
  headers: { Authorization: "Bearer " + token },
})
  .then((res) => {
    if (!res.ok) throw new Error("Access denied");
    return res.json();
  })
  .then((ticket) => {

    /* ---------- BASIC INFO ---------- */
    document.getElementById("ticketTitle").innerText =
      `#${ticket.id} - ${ticket.title || "-"}`;

    document.getElementById("ticketStatus").innerHTML =
      statusBadge(ticket.status);

    document.getElementById("ticketPriority").innerText =
      ticket.priority?.name || "-";

    document.getElementById("ticketCategory").innerText =
      ticket.category?.name || "-";

    document.getElementById("ticketCreated").innerText =
      ticket.createdAt ? new Date(ticket.createdAt).toLocaleString() : "-";

    document.getElementById("ticketSla").innerText =
      ticket.slaDeadline ? new Date(ticket.slaDeadline).toLocaleString() : "-";

    document.getElementById("ticketDescription").innerText =
      ticket.description || "-";

      // EDIT SUPPORT
      renderEditButton(ticket);
      bindEditButton(ticket);



    /* ---------- ASSIGNMENT BADGE ---------- */
    renderAssignmentBadge(ticket);

    /* ---------- STATUS + ASSIGN ---------- */
    renderStatusButtons(ticket);     // 🔴 FIX #3 applied here
    renderAssignAgent(ticket);

    /* ---------- LOCK AGENT INPUTS ---------- */
    lockAgentInputsIfNeeded(ticket);
    /* ================= CLONE INFO ================= */
    const cloneInfo = document.getElementById("cloneInfo");

    if (ticket.history && ticket.history.length > 0) {
      const cloneHistory = ticket.history.find(
        h => h.changeType === "CLONED_FROM_TICKET"
      );

      if (cloneHistory && cloneHistory.oldValue) {

        // Extract ticket ID from text (e.g. "Original Ticket ID: 12")
        const match = cloneHistory.oldValue.match(/\d+/);

        if (match) {
          const originalId = match[0];

          cloneInfo.innerHTML = `
            🔁 Cloned from
            <a href="ticket-view.html?id=${originalId}">
              Ticket #${originalId}
            </a>
          `;
          cloneInfo.style.display = "block";
        }
      }
    }

    loadComments();
    loadAttachments();
    loadRating(ticket);
  })
  .catch(() => {
    alert("Unable to load ticket");
    window.location.href = "tickets.html";
  });

/* ================= STATUS BADGE ================= */
function statusBadge(status) {
  let color = "#6B778C";
  if (status === "OPEN") color = "#0052CC";
  if (status === "IN_PROGRESS") color = "#FFAB00";
  if (status === "RESOLVED") color = "#36B37E";
  if (status === "CLOSED") color = "#DE350B";

  return `<span style="padding:4px 8px;color:white;border-radius:4px;background:${color}">
    ${status}
  </span>`;
}

/* ================= ASSIGNMENT BADGE ================= */
function renderAssignmentBadge(ticket) {
  const box = document.getElementById("assignmentBadge");
  if (!box) return;

  if (!ticket.agent) {
    box.innerHTML = `<span style="color:#FF5630;font-weight:bold">
       Waiting for admin assignment
    </span>`;
  } else {
    box.innerHTML = `
      <span class="assignment-assigned">
        Assigned to ${ticket.agent.fullName}
      </span>
    `;

  }
}
/* ================= EDIT VISIBILITY ================= */
function renderEditButton(ticket) {
if (ticket.status === "CLOSED") return;
  const btn = document.getElementById("editTicketBtn");
  if (!btn) return;

  btn.style.display = "none";

  // CUSTOMER → only OPEN
  if (role === "CUSTOMER" && ticket.status === "OPEN") {
    btn.style.display = "inline-block";
  }

  // AGENT → only assigned
  if (
    role === "AGENT" &&
    ticket.agent &&
    ticket.agent.id === userId
  ) {
    btn.style.display = "inline-block";
  }

  // ADMIN → always
  if (role === "ADMIN") {
    btn.style.display = "inline-block";
  }
}
/* ================= EDIT OPEN ================= */
function bindEditButton(ticket) {
  const btn = document.getElementById("editTicketBtn");
  const card = document.getElementById("editTicketCard");

  if (!btn || !card) return;

  btn.onclick = () => {
    btn.style.display = "none";
    card.style.display = "block";

    const titleInput = document.getElementById("editTitle");
    const descInput = document.getElementById("editDescription");
    const prioritySelect = document.getElementById("editPriority");
    const categorySelect = document.getElementById("editCategory");

    titleInput.value = ticket.title || "";
    descInput.value = ticket.description || "";

    loadPriorities(ticket.priority?.id);
    loadCategories(ticket.category?.id);

    // 🔐 AGENT → description ONLY
    if (role === "AGENT") {
      titleInput.disabled = true;
      prioritySelect.disabled = true;
      categorySelect.disabled = true;
      descInput.disabled = false;
    } else {
      titleInput.disabled = false;
      prioritySelect.disabled = false;
      categorySelect.disabled = false;
      descInput.disabled = false;
    }
  };
}

function loadPriorities(selectedId) {
  fetch("http://localhost:8080/api/priorities", {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(list => {
      const select = document.getElementById("editPriority");
      select.innerHTML = "";

      list.forEach(p => {
        const opt = document.createElement("option");
        opt.value = p.id;
        opt.innerText = p.name;
        if (p.id === selectedId) opt.selected = true;
        select.appendChild(opt);
      });
    });
}

function loadCategories(selectedId) {
  fetch("http://localhost:8080/api/categories", {
    headers: { Authorization: "Bearer " + token }
  })
    .then(res => res.json())
    .then(list => {
      const select = document.getElementById("editCategory");
      select.innerHTML = "";

      list.forEach(c => {
        const opt = document.createElement("option");
        opt.value = c.id;
        opt.innerText = c.name;
        if (c.id === selectedId) opt.selected = true;
        select.appendChild(opt);
      });
    });
}
function updateTicket() {
  const btn = document.getElementById("saveEditBtn"); // ✅ ADD

  withButtonLock(btn, () => { // ✅ ADD
    const payload = {
      title: document.getElementById("editTitle").value,
      description: document.getElementById("editDescription").value,
      priorityId: document.getElementById("editPriority").value,
      categoryId: document.getElementById("editCategory").value
    };

    return fetch(`http://localhost:8080/api/tickets/${ticketId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify(payload)
    })
      .then(res => {
        if (!res.ok) throw new Error();
        return res.json();
      })
      .then(() => {
        alert("Ticket updated");
        location.reload();
      });
  });
}

function cancelEdit() {
  document.getElementById("editTicketCard").style.display = "none";

  const btn = document.getElementById("editTicketBtn"); // ✅ ADD
  if (btn) btn.style.display = "inline-block";          // ✅ ADD
}


/* ================= STATUS WORKFLOW (FIX #3) ================= */
function renderStatusButtons(ticket) {
  const box = document.getElementById("statusButtons");
  box.innerHTML = "";

  const isAssignedAgent =
    role === "AGENT" &&
    ticket.agent &&
    ticket.agent.id === userId;

  /* CUSTOMER */
  if (role === "CUSTOMER" && ticket.status === "RESOLVED") {
    addStatusButton("Close Ticket", "CLOSED");
    return;
  }

  /* AGENT → ONLY IF ASSIGNED (IMPORTANT FIX) */
  if (isAssignedAgent) {
    if (ticket.status === "OPEN") {
      addStatusButton("Start Work", "IN_PROGRESS");
    }
    if (ticket.status === "IN_PROGRESS") {
      addStatusButton("Resolve Ticket", "RESOLVED");
    }
    if (ticket.status === "RESOLVED") {
      addStatusButton("Close Ticket", "CLOSED");
    }
  }

  /* ADMIN */
  if (role === "ADMIN" && ticket.status === "CLOSED") {
    addStatusButton("Reopen Ticket", "OPEN");
  }
}

function addStatusButton(label, status) {
  const btn = document.createElement("button");
  btn.className = "btn";
  btn.style.marginRight = "10px";
  btn.innerText = label;
  btn.onclick = () => withButtonLock(btn, () => updateStatus(status));
  document.getElementById("statusButtons").appendChild(btn);
}

function updateStatus(status) {
  fetch(`http://localhost:8080/api/tickets/${ticketId}/status`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: "Bearer " + token,
    },
    body: JSON.stringify({ status }),
  })
    .then((res) => {
      if (!res.ok) throw new Error();
      return res.json();
    })
    .then(() => {
      alert("Status updated successfully");
      location.reload();
    })
    .catch(() => alert("Action not allowed"));
}

/* ================= ASSIGN AGENT (ADMIN) ================= */
function renderAssignAgent(ticket) {
  const card = document.getElementById("assignAgentCard");

  if (role !== "ADMIN" || ticket.status !== "OPEN") {
    card.style.display = "none";
    return;
  }

  card.style.display = "block";

  fetch("http://localhost:8080/api/admin/user-queries/agents", {
    headers: { Authorization: "Bearer " + token },
  })
    .then((res) => res.json())
    .then((agents) => {
      const select = document.getElementById("agentSelect");
      select.innerHTML = `<option value="">-- Select Agent --</option>`;

      agents.forEach((a) => {
        const opt = document.createElement("option");
        opt.value = a.id;
        opt.innerText = `${a.fullName} (${a.email})`;
        select.appendChild(opt);
      });
    });
}

function assignAgent(event) {
  const btn = event.target; // ✅ ADD
  const agentId = document.getElementById("agentSelect").value;
  if (!agentId) return alert("Select an agent");

  withButtonLock(btn, () => // ✅ ADD
    fetch(`http://localhost:8080/api/admin/tickets/${ticketId}/assign`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token,
      },
      body: JSON.stringify({ agentId }),
    })
      .then(() => {
        alert("Agent assigned successfully");
        location.reload();
      })
      .catch(() => alert("Assignment failed"))
  );
}

/* ================= LOCK AGENT INPUTS ================= */
function lockAgentInputsIfNeeded(ticket) {
  if (role !== "AGENT") return;

  const isAssigned =
    ticket.agent && ticket.agent.id === userId;

  const commentBox = document.getElementById("commentText");
  const commentBtn = document.getElementById("commentBtn");

  if (!isAssigned) {
    if (commentBox) {
      commentBox.disabled = true;
      commentBox.placeholder = "Waiting for admin assignment";
    }
    if (commentBtn) commentBtn.disabled = true;
  }
}

/* ================= COMMENTS ================= */
function loadComments() {
  fetch(`http://localhost:8080/api/tickets/${ticketId}/comments`, {
    headers: { Authorization: "Bearer " + token },
  })
    .then((res) => res.json())
    .then((comments) => {
      const list = document.getElementById("commentList");
      list.innerHTML = "";

      comments.forEach((c) => {
        const li = document.createElement("li");
        li.innerText = `${c.commentedByName}: ${c.commentText}`;
        list.appendChild(li);
      });
    });
}

function addComment() {
  const btn = document.getElementById("commentBtn"); // ✅ ADD
  const text = document.getElementById("commentText").value.trim();
  if (!text) return;

  withButtonLock(btn, () => // ✅ ADD
    fetch(`http://localhost:8080/api/tickets/${ticketId}/comments`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token,
      },
      body: JSON.stringify({ commentText: text }),
    }).then(() => {
      document.getElementById("commentText").value = "";
      loadComments();
    })
  );
}


/* ================= ATTACHMENTS ================= */
function loadAttachments() {
  fetch(`http://localhost:8080/api/tickets/${ticketId}/attachments`, {
    headers: { Authorization: "Bearer " + token },
  })
    .then((res) => res.json())
    .then((files) => {
      const list = document.getElementById("attachmentList");
      list.innerHTML = "";

      files.forEach((f) => {
        const li = document.createElement("li");
        li.innerHTML = `<a href="${f.fileUrl}" target="_blank">${f.fileName}</a>`;
        list.appendChild(li);
      });
    });
}

function uploadFile(event) {
  const btn = event.target; // ✅ ADD
  const file = document.getElementById("fileInput").files[0];
  if (!file) return alert("Select a file");

  withButtonLock(btn, () => { // ✅ ADD
    const formData = new FormData();
    formData.append("file", file);

    return fetch(`http://localhost:8080/api/tickets/${ticketId}/attachments`, {
      method: "POST",
      headers: { Authorization: "Bearer " + token },
      body: formData,
    }).then(() => loadAttachments());
  });
}
function cloneTicket() {
  if (!confirm("Are you sure you want to clone this ticket?")) return;

  fetch(`http://localhost:8080/api/admin/tickets/${ticketId}/clone`, {
    method: "POST",
    headers: {
      Authorization: "Bearer " + token
    }
  })
    .then(res => {
      if (!res.ok) throw new Error("Clone failed");
      return res.json();
    })
    .then(newTicket => {
      alert("Ticket cloned successfully");

      // 🔁 Redirect to new ticket
      window.location.href = `ticket-view.html?id=${newTicket.id}`;
    })
    .catch(err => {
      console.error(err);
      alert("Unable to clone ticket");
    });
}

/* ================= LOGOUT ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}
