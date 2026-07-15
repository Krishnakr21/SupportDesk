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
function checkRegisterForm() {
  const fullName = document.getElementById("fullName").value.trim();
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;

  const btn = document.querySelector("button.btn");
  btn.disabled = !(fullName && email && password);
}

/* ================= REGISTER (CUSTOMER ONLY) ================= */
function register(event) {
  const btn = event.target;

  const fullName = document.getElementById("fullName").value.trim();
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;

  const errorBox = document.getElementById("error");
  const successBox = document.getElementById("success");

  errorBox.innerText = "";
  successBox.innerText = "";

  if (!fullName || !email || !password) {
    errorBox.innerText = "All fields are required";
    return;
  }
withButtonLock(btn, () =>
  fetch("http://localhost:8080/api/auth/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
     fullName: fullName.trim(),
     email: email.trim(),
     password
    })
  })
    .then(res => {
      if (!res.ok) {
        return res.json().then(err => {
          throw new Error(err.message || "Registration failed");
        });
      }
      return res.json();
    })
    .then(() => {
      successBox.innerText = "Registration successful. Please login.";
      errorBox.innerText = "";

      document.getElementById("fullName").value = "";
      document.getElementById("email").value = "";
      document.getElementById("password").value = "";

      setTimeout(() => {
        window.location.href = "index.html";
      }, 1500);
    })
    .catch(err => {
      errorBox.innerText = err.message;
      successBox.innerText = "";
    })
);



