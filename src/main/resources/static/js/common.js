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
function showFormError(el, msg) {
  el.innerHTML = `<div class="form-error">${msg}</div>`;
}

function clearFormError(el) {
  el.innerHTML = "";
}
