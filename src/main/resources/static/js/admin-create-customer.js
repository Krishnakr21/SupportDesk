const token = localStorage.getItem("token");
if (!token) window.location.href = "index.html";

/* ================= SAFE BUTTON LOCK ================= */
function withButtonLock(button, action) {
  if (!button || button.disabled) return;

  const originalText = button.innerText;
  button.disabled = true;
  button.innerText = "Creating...";

  Promise.resolve(action())
    .catch(() => {})
    .finally(() => {
      button.disabled = false;
      button.innerText = originalText;
    });
}
/* ================= LOGOUT ================= */
function logout() {
  localStorage.removeItem("token");
  window.location.href = "index.html";
}

/* ================= CREATE CUSTOMER ================= */
function createCustomer(event) {
  const btn = event.target;

  const fullName = document.getElementById("fullName").value.trim();
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value.trim();
  const msg = document.getElementById("message");

  msg.innerText = "";

  if (!fullName || !email || !password) {
    msg.style.color = "red";
    msg.innerText = "All fields are required";
    return;
  }

  withButtonLock(btn, () =>
    fetch("http://localhost:8080/api/admin/users/create-customer", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        fullName,
        email,
        password
      })
    })
      .then(res => {
        if (!res.ok) throw new Error();
        return res.json();
      })
      .then(() => {
        msg.style.color = "green";
        msg.innerText = "Customer created successfully";

        document.getElementById("fullName").value = "";
        document.getElementById("email").value = "";
        document.getElementById("password").value = "";
      })
      .catch(() => {
        msg.style.color = "red";
        msg.innerText = "Failed to create customer (email may already exist)";
      })
  );
}
