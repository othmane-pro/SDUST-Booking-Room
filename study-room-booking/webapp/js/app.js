/*
 * app.js - plain JavaScript (no jQuery) used on every page.
 * Shows: DOM selection, events, classList, creating and changing elements,
 * and client-side form validation with the HTML5 Constraint Validation API.
 */
document.addEventListener("DOMContentLoaded", function () {
  // ---------- 1. Mobile menu: show / hide the links ----------
  var toggle = document.querySelector(".nav-toggle");
  var links = document.getElementById("nav-links");
  if (toggle && links) {
    toggle.addEventListener("click", function () {
      var open = links.classList.toggle("open");
      toggle.setAttribute("aria-expanded", String(open));
    });
  }

  // ---------- 2. Register form validation ----------
  var reg = document.getElementById("register-form");
  if (reg) {
    var pw = document.getElementById("r-password");
    var confirmPw = document.getElementById("r-confirm");
    var meter = document.getElementById("pw-meter");
    var meterText = document.getElementById("pw-text");

    var messages = {
      "r-username": "The student ID must have exactly 12 digits.",
      "r-name": "Enter your full name (2-40 characters).",
      "r-email": "Enter a valid e-mail address.",
      "r-password": "Use at least 6 characters.",
      "r-confirm": "The two passwords are not the same.",
    };

    // Shows the message in the <small class="field-error"> after the field.
    function showError(input) {
      var box = input.nextElementSibling;   // the <small class="field-error"> right after the field
      var ok = input.checkValidity();
      input.classList.toggle("invalid", !ok);
      if (box && box.classList.contains("field-error")) {
        box.textContent = ok ? "" : messages[input.id] || input.validationMessage;
      }
      return ok;
    }

    function checkMatch() {
      // setCustomValidity makes the browser treat the field as invalid.
      confirmPw.setCustomValidity(confirmPw.value && confirmPw.value !== pw.value ? "mismatch" : "");
    }

    function strength(value) {
      var score = 0;
      if (value.length >= 6) score++;
      if (value.length >= 10) score++;
      if (/[A-Z]/.test(value) && /[a-z]/.test(value)) score++;
      if (/\d/.test(value) && /[^A-Za-z0-9]/.test(value)) score++;
      return score;
    }

    pw.addEventListener("input", function () {
      var s = strength(pw.value);
      meter.value = s;
      meterText.textContent = "Password strength: " + ["very weak", "weak", "fair", "good", "strong"][s];
      checkMatch();
    });
    confirmPw.addEventListener("input", checkMatch);

    // Check a field when the user leaves it.
    reg.querySelectorAll("input").forEach(function (input) {
      input.addEventListener("blur", function () { showError(input); });
    });

    reg.addEventListener("submit", function (event) {
      checkMatch();
      var allOk = true;
      reg.querySelectorAll("input").forEach(function (input) {
        if (!showError(input)) allOk = false;
      });
      if (!allOk) {
        event.preventDefault();                 // do not send the form
        reg.querySelector(".invalid").focus();
      }
    });
  }

  // ---------- 3. Ask before cancelling a booking ----------
  document.querySelectorAll(".cancel-form").forEach(function (form) {
    form.addEventListener("submit", function (event) {
      var id = form.querySelector("input[name=id]").value;
      if (!window.confirm("Cancel booking " + id + "?")) {
        event.preventDefault();
      }
    });
  });

  // ---------- 4. Filter the booking history table without reloading ----------
  var historyFilter = document.getElementById("history-filter");
  if (historyFilter) {
    historyFilter.addEventListener("change", function () {
      var want = historyFilter.value;
      document.querySelectorAll("#history tbody tr").forEach(function (row) {
        row.hidden = want !== "all" && row.dataset.status !== want;
      });
    });
  }

  // ---------- 5. Rooms page: sort as soon as another order is chosen ----------
  var sortSelect = document.getElementById("sort");
  var filterForm = document.getElementById("filter-form");
  if (sortSelect && filterForm) {
    sortSelect.addEventListener("change", function () {
      filterForm.submit();                    // GET /rooms?...&sort=price
    });
  }

  // ---------- 6. Admin: preview the chosen photo ----------
  var imageSelect = document.getElementById("a-image");
  var preview = document.getElementById("image-preview");
  if (imageSelect && preview) {
    imageSelect.addEventListener("change", function () {
      preview.src = document.body.dataset.ctx + "/images/" + imageSelect.value;
    });
  }
});
