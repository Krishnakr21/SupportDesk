/* ================= SAFE BUTTON LOCK ================= */
function withButtonLock(button, action) {
  if (!button || button.disabled) return;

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
/* ================= PASSWORD TOGGLE ================= */
function togglePasswordText(el, inputId) {
  const input = document.getElementById(inputId);

  if (input.type === "password") {
    input.type = "text";
    el.innerText = "Hide";
  } else {
    input.type = "password";
    el.innerText = "Show";
  }
}

function checkLoginForm() {
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  const btn = document.querySelector("button.btn");

  btn.disabled = !(email && password);
}

/* ================= LOGIN ================= */
function login(event) {
document.getElementById("error").innerText = "";
  const btn = event.target; // 🔒 capture button

  withButtonLock(btn, () =>
    fetch("http://localhost:8080/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
       email: document.getElementById("email").value.trim(),
       password: document.getElementById("password").value
      })
    })
      .then(res => {
        if (!res.ok) {
          return res.json().then(err => {
            throw new Error(err.message || "Login failed");
          });
        }
        return res.json();
      })

      .then(data => {
        if (data.token) {
          localStorage.setItem("token", data.token);
          window.location.href = "dashboard.html";
        } else {
          document.getElementById("error").innerText = "Invalid login";
        }
      })
     .catch(err => {
       document.getElementById("error").innerText = err.message;
     })

  );
}
