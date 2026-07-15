const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

const ticketId = new URLSearchParams(window.location.search).get("id");
if (!ticketId) window.location.href = "ticket-history.html";

fetch(`http://localhost:8080/api/tickets/${ticketId}`, {
  headers: { Authorization: "Bearer " + token }
})
  .then(res => res.json())
  .then(ticket => {
    document.getElementById("ticketTitle").innerText =
      `Ticket #${ticket.id} – History`;

    renderHistory(ticket.history);
  });

function renderHistory(history) {
  const body = document.getElementById("historyTable");
  body.innerHTML = "";

  if (!history || !history.length) {
    body.innerHTML = `<tr><td colspan="6">No history available</td></tr>`;
    return;
  }

  history.forEach(h => {
    body.innerHTML += `
      <tr>
        <td>${new Date(h.createdAt).toLocaleString()}</td>
        <td><span class="status-badge">${h.changeType}</span></td>
        <td>${h.oldValue || "-"}</td>
        <td>${h.newValue || "-"}</td>
        <td>${h.performedByName || "System"}</td>
        <td>${h.comment || "-"}</td>
      </tr>
    `;
  });
}
