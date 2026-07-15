/* ================= TICKET RATING ================= */

function loadRating(ticket) {

  fetch(`http://localhost:8080/api/tickets/${ticketId}/rating`, {
    headers: {
      Authorization: "Bearer " + token
    }
  })
    .then(res => {
      if (!res.ok) throw new Error("No rating yet");
      return res.json();
    })
    .then(rating => {
      showRatingView(rating);
    })
    .catch(() => {
      // Rating not found → allow customer to rate
      if (
        role === "CUSTOMER" &&
        ticket.status === "CLOSED" &&
       ticket.customer?.id === userId

      ) {
        showRatingForm();
      }
    });
}

/* ===== SHOW EXISTING RATING ===== */
function showRatingView(rating) {
  document.getElementById("ratingCard").style.display = "block";
  document.getElementById("ratingView").style.display = "block";

  document.getElementById("ratingStars").innerText = rating.rating;
  document.getElementById("ratingFeedback").innerText =
    rating.feedbackText || "-";
  document.getElementById("ratingCustomer").innerText =
    rating.customerName;
}

/* ===== SHOW CUSTOMER FORM ===== */
function showRatingForm() {
  document.getElementById("ratingCard").style.display = "block";
  document.getElementById("ratingForm").style.display = "block";
}

/* ===== SUBMIT RATING ===== */
function submitRating() {
  const ratingValue = document.getElementById("ratingValue").value;
  const feedback = document.getElementById("ratingFeedbackText").value;

  if (!ratingValue) {
    alert("Please select a rating");
    return;
  }

  fetch(`http://localhost:8080/api/tickets/${ticketId}/rating`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: "Bearer " + token
    },
    body: JSON.stringify({
      rating: Number(ratingValue),
      feedbackText: feedback
    })
  })
    .then(res => {
      if (!res.ok) throw new Error();
      return res.json();
    })
    .then(rating => {
      alert("Thank you for your feedback!");

      document.getElementById("ratingForm").style.display = "none";
      showRatingView(rating);
    })
    .catch(() => alert("Rating not allowed"));
}
